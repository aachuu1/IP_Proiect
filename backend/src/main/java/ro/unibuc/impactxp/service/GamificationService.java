package ro.unibuc.impactxp.service;

import org.springframework.stereotype.Service;
import ro.unibuc.impactxp.dto.GamificationResultDto;
import ro.unibuc.impactxp.model.*;
import ro.unibuc.impactxp.repository.AttendanceRepository;
import ro.unibuc.impactxp.repository.BadgeRepository;
import ro.unibuc.impactxp.repository.GamificationSettingsRepository;
import ro.unibuc.impactxp.repository.VacationRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

// XP, niveluri, streak si insigne; se apeleaza cand organizatorul confirma o prezenta
@Service
public class GamificationService {

    private final AttendanceRepository attendanceRepository;
    private final BadgeRepository badgeRepository;
    private final GamificationSettingsRepository settingsRepository;
    private final VacationRepository vacationRepository;
    private final NotificationService notificationService;

    public GamificationService(AttendanceRepository attendanceRepository, BadgeRepository badgeRepository,
                               GamificationSettingsRepository settingsRepository, VacationRepository vacationRepository,
                               NotificationService notificationService) {
        this.attendanceRepository = attendanceRepository;
        this.badgeRepository = badgeRepository;
        this.settingsRepository = settingsRepository;
        this.vacationRepository = vacationRepository;
        this.notificationService = notificationService;
    }

    public GamificationSettings getSettings() {
        return settingsRepository.findById(1).orElseThrow();
    }

    // prezenta a fost deja marcata CONFIRMATA, cu orele confirmate completate
    public GamificationResultDto onAttendanceConfirmed(Attendance attendance) {
        GamificationSettings settings = getSettings();
        User user = attendance.getEnrollment().getUser();
        Activity activity = attendance.getEnrollment().getActivity();
        Cause cause = activity.getCause();
        BigDecimal hours = attendance.getConfirmedHours();

        // celelalte prezente confirmate ale voluntarului
        List<Attendance> others = new ArrayList<>();
        for (Attendance a : attendanceRepository.findByEnrollmentUserIdAndStatus(user.getId(), AttendanceStatus.CONFIRMATA)) {
            if (!a.getId().equals(attendance.getId())) {
                others.add(a);
            }
        }

        // bonus daca e prima participare confirmata la cauza asta
        boolean firstInCause = true;
        for (Attendance a : others) {
            if (a.getEnrollment().getActivity().getCause().getId().equals(cause.getId())) {
                firstInCause = false;
            }
        }
        int bonus = firstInCause ? settings.getNewCauseBonus() : 0;

        // streak: saptamani consecutive cu participari
        List<LocalDate> dates = new ArrayList<>();
        for (Attendance a : others) {
            dates.add(participationDate(a));
        }
        LocalDate thisDate = participationDate(attendance);
        dates.add(thisDate);
        int streak = streakWeeks(dates, thisDate, vacationRepository.findAll());
        BigDecimal multiplier = settings.multiplierFor(streak);

        int baseXp = hours.multiply(BigDecimal.valueOf(settings.getXpPerHour())).setScale(0, RoundingMode.HALF_UP).intValue();
        int xp = computeXp(hours, settings.getXpPerHour(), bonus, multiplier);
        attendance.setXpAwarded(xp);
        user.setXpTotal(user.getXpTotal() + xp);

        int previousLevel = user.getLevel();
        int newLevel = levelFor(user.getXpTotal());
        user.setLevel(newLevel);

        // orele confirmate pe fiecare cauza (inclusiv prezenta de acum)
        Map<Integer, BigDecimal> hoursByCause = new HashMap<>();
        BigDecimal totalHours = BigDecimal.ZERO;
        List<Attendance> all = new ArrayList<>(others);
        all.add(attendance);
        for (Attendance a : all) {
            Integer causeId = a.getEnrollment().getActivity().getCause().getId();
            hoursByCause.put(causeId, hoursByCause.getOrDefault(causeId, BigDecimal.ZERO).add(a.getConfirmedHours()));
            totalHours = totalHours.add(a.getConfirmedHours());
        }
        List<String> newBadges = awardBadges(user, cause, hoursByCause, settings);

        BigDecimal threshold = settings.getCertificateThresholdHours();
        boolean certificateUnlocked = totalHours.compareTo(threshold) >= 0
                && totalHours.subtract(hours).compareTo(threshold) < 0;

        // notificari pentru voluntar
        String details = "Orele pentru " + activity.getTitle() + " au fost confirmate (" + hours.stripTrailingZeros().toPlainString()
                + " h): " + baseXp + " XP de baza";
        if (bonus > 0) {
            details += ", +" + bonus + " XP bonus cauza noua";
        }
        if (streak >= 2) {
            details += ", streak " + streak + " saptamani x" + multiplier.stripTrailingZeros().toPlainString();
        }
        notificationService.send(user, "XP", "Ai primit +" + xp + " XP", details + ".");
        if (newLevel > previousLevel) {
            notificationService.send(user, "NIVEL", "Nivel nou: " + newLevel,
                    "Ai avansat de la nivelul " + previousLevel + " la nivelul " + newLevel + ".");
        }
        for (String badge : newBadges) {
            notificationService.send(user, "INSIGNA", "Insigna noua: " + badge, "Ai obtinut insigna " + badge + ".");
        }
        if (certificateUnlocked) {
            notificationService.send(user, "CERTIFICAT", "Prag de certificat atins",
                    "Ai strans " + threshold.stripTrailingZeros().toPlainString() + " ore confirmate de voluntariat.");
        }

        return new GamificationResultDto(xp, baseXp, bonus, multiplier, streak, previousLevel, newLevel,
                newBadges, certificateUnlocked);
    }

    private List<String> awardBadges(User user, Cause cause, Map<Integer, BigDecimal> hoursByCause,
                                     GamificationSettings settings) {
        // cate cauze au cel putin numarul minim de ore (pentru Explorer)
        int causesWithHours = 0;
        for (BigDecimal h : hoursByCause.values()) {
            if (h.compareTo(settings.getExplorerMinHours()) >= 0) {
                causesWithHours++;
            }
        }
        BigDecimal causeHours = hoursByCause.getOrDefault(cause.getId(), BigDecimal.ZERO);

        List<String> awarded = new ArrayList<>();
        for (Badge badge : badgeRepository.findAllByOrderByIdAsc()) {
            if (user.getBadges().contains(badge)) {
                continue;
            }
            boolean earned;
            if (badge.getTier() == BadgeTier.SPECIALA) {
                earned = causesWithHours >= settings.getExplorerMinCauses();
            } else {
                earned = badge.getCause().getId().equals(cause.getId())
                        && causeHours.compareTo(badge.getThresholdHours()) >= 0;
            }
            if (earned) {
                user.getBadges().add(badge);
                awarded.add(badge.getName());
            }
        }
        return awarded;
    }

    private static LocalDate participationDate(Attendance a) {
        if (a.getCheckInTime() != null) {
            return a.getCheckInTime().toLocalDate();
        }
        return a.getEnrollment().getActivity().getStartAt().toLocalDate();
    }

    // ---- formulele din raportul de proiectare (statice ca sa le putem testa usor) ----

    // XP = (ore * XP pe ora + bonus) * multiplicator, rotunjit
    public static int computeXp(BigDecimal hours, int xpPerHour, int bonus, BigDecimal multiplier) {
        BigDecimal total = hours.multiply(BigDecimal.valueOf(xpPerHour)).add(BigDecimal.valueOf(bonus)).multiply(multiplier);
        return total.setScale(0, RoundingMode.HALF_UP).intValue();
    }

    // XP necesar pentru un nivel: 50 * n * (n + 1) / 2 (nivel 1: 50, 2: 150, 3: 300 ...)
    public static int xpRequired(int level) {
        return 50 * level * (level + 1) / 2;
    }

    // se poate sari peste mai multe niveluri deodata
    public static int levelFor(int xpTotal) {
        int level = 0;
        while (xpTotal >= xpRequired(level + 1)) {
            level++;
        }
        return level;
    }

    public static LocalDate mondayOf(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    // numaram inapoi saptamanile cu participari incepand cu saptamana lui reference;
    // o saptamana goala opreste numaratoarea, mai putin daca e in vacanta
    public static int streakWeeks(List<LocalDate> dates, LocalDate reference, List<Vacation> vacations) {
        Set<LocalDate> weeks = new HashSet<>();
        LocalDate earliest = null;
        for (LocalDate d : dates) {
            LocalDate monday = mondayOf(d);
            weeks.add(monday);
            if (earliest == null || monday.isBefore(earliest)) {
                earliest = monday;
            }
        }
        if (earliest == null) {
            return 0;
        }
        int streak = 0;
        LocalDate week = mondayOf(reference);
        while (!week.isBefore(earliest)) {
            if (weeks.contains(week)) {
                streak++;
            } else if (!isVacationWeek(week, vacations)) {
                break;
            }
            week = week.minusWeeks(1);
        }
        return streak;
    }

    // streak-ul afisat in profil: daca saptamana asta nu are inca participari, nu il pierdem pana la final
    public static int currentStreak(List<LocalDate> dates, LocalDate today, List<Vacation> vacations) {
        Set<LocalDate> weeks = new HashSet<>();
        for (LocalDate d : dates) {
            weeks.add(mondayOf(d));
        }
        LocalDate week = mondayOf(today);
        if (!weeks.contains(week)) {
            week = week.minusWeeks(1);
            // sarim peste saptamanile de vacanta fara participari
            int steps = 0;
            while (!weeks.contains(week) && isVacationWeek(week, vacations) && steps < 52) {
                week = week.minusWeeks(1);
                steps++;
            }
            if (!weeks.contains(week)) {
                return 0;
            }
        }
        return streakWeeks(dates, week, vacations);
    }

    private static boolean isVacationWeek(LocalDate monday, List<Vacation> vacations) {
        LocalDate sunday = monday.plusDays(6);
        for (Vacation v : vacations) {
            if (!v.getStartDate().isAfter(sunday) && !v.getEndDate().isBefore(monday)) {
                return true;
            }
        }
        return false;
    }
}
