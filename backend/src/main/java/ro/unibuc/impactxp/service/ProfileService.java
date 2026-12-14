package ro.unibuc.impactxp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.dto.*;
import ro.unibuc.impactxp.model.*;
import ro.unibuc.impactxp.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

// datele pentru profilul voluntarului: XP, nivel, streak, insigne, ore pe cauze si istoric
@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final BadgeRepository badgeRepository;
    private final CauseRepository causeRepository;
    private final VacationRepository vacationRepository;
    private final GamificationService gamificationService;

    public ProfileService(UserRepository userRepository, AttendanceRepository attendanceRepository,
                          BadgeRepository badgeRepository, CauseRepository causeRepository,
                          VacationRepository vacationRepository, GamificationService gamificationService) {
        this.userRepository = userRepository;
        this.attendanceRepository = attendanceRepository;
        this.badgeRepository = badgeRepository;
        this.causeRepository = causeRepository;
        this.vacationRepository = vacationRepository;
        this.gamificationService = gamificationService;
    }

    @Transactional(readOnly = true)
    public ProfileDto getProfile(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow();
        GamificationSettings settings = gamificationService.getSettings();

        // orele confirmate, in total si pe fiecare cauza
        List<Attendance> confirmed = attendanceRepository.findByEnrollmentUserIdAndStatus(userId, AttendanceStatus.CONFIRMATA);
        BigDecimal totalHours = BigDecimal.ZERO;
        Map<Integer, BigDecimal> hoursByCauseId = new HashMap<>();
        List<LocalDate> dates = new ArrayList<>();
        for (Attendance a : confirmed) {
            Integer causeId = a.getEnrollment().getActivity().getCause().getId();
            hoursByCauseId.put(causeId, hoursByCauseId.getOrDefault(causeId, BigDecimal.ZERO).add(a.getConfirmedHours()));
            totalHours = totalHours.add(a.getConfirmedHours());
            if (a.getCheckInTime() != null) {
                dates.add(a.getCheckInTime().toLocalDate());
            }
        }
        int streak = GamificationService.currentStreak(dates, LocalDate.now(), vacationRepository.findAll());

        List<CauseHoursDto> hoursByCause = new ArrayList<>();
        for (Cause c : causeRepository.findAll()) {
            hoursByCause.add(new CauseHoursDto(CauseDto.from(c), hoursByCauseId.getOrDefault(c.getId(), BigDecimal.ZERO)));
        }

        // toate insignele, marcate cu owned daca voluntarul le are
        List<BadgeDto> badges = new ArrayList<>();
        for (Badge b : badgeRepository.findAllByOrderByIdAsc()) {
            CauseDto cause = b.getCause() == null ? null : CauseDto.from(b.getCause());
            badges.add(new BadgeDto(b.getId(), b.getName(), b.getDescription(), b.getTier(), b.getThresholdHours(),
                    cause, user.getBadges().contains(b)));
        }

        List<HistoryItemDto> history = new ArrayList<>();
        for (Attendance a : attendanceRepository.findByEnrollmentUserIdOrderByCheckInTimeDesc(userId)) {
            Activity act = a.getEnrollment().getActivity();
            history.add(new HistoryItemDto(a.getId(), act.getId(), act.getTitle(), CauseDto.from(act.getCause()),
                    act.getOrganization().getName(), a.getCheckInTime() != null ? a.getCheckInTime() : act.getStartAt(),
                    a.getStatus(), a.getDurationHours(), a.getConfirmedHours(), a.getXpAwarded()));
        }

        return new ProfileDto(user.getId(), user.getName(), user.getEmail(), user.getXpTotal(), user.getLevel(),
                GamificationService.xpRequired(user.getLevel()), GamificationService.xpRequired(user.getLevel() + 1),
                totalHours, confirmed.size(), streak, settings.multiplierFor(streak),
                settings.getCertificateThresholdHours(), user.getBadges().size(), badges, hoursByCause, history);
    }
}
