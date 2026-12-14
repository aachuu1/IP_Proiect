package ro.unibuc.impactxp.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.dto.*;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.model.*;
import ro.unibuc.impactxp.repository.AttendanceRepository;
import ro.unibuc.impactxp.repository.EnrollmentRepository;
import ro.unibuc.impactxp.repository.QrCodeRepository;
import ro.unibuc.impactxp.security.AuthUser;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AttendanceService {

    // sub 15 minute prezenta e marcata "durata insuficienta"
    private static final int MIN_MINUTES = 15;
    // orele introduse manual pot fi cu o ora inainte de inceput / dupa sfarsit
    private static final int TOLERANCE_MINUTES = 60;

    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QrCodeRepository qrCodeRepository;
    private final ActivityService activityService;
    private final GamificationService gamificationService;
    private final AuditService auditService;

    public AttendanceService(AttendanceRepository attendanceRepository, EnrollmentRepository enrollmentRepository,
                             QrCodeRepository qrCodeRepository, ActivityService activityService,
                             GamificationService gamificationService, AuditService auditService) {
        this.attendanceRepository = attendanceRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.qrCodeRepository = qrCodeRepository;
        this.activityService = activityService;
        this.gamificationService = gamificationService;
        this.auditService = auditService;
    }

    // ---------- voluntar ----------

    @Transactional
    public ScanResultDto checkIn(AuthUser auth, ScanRequest request) {
        QrCode qr = findValidCode(auth, request);
        Enrollment enrollment = getEnrollment(auth, qr.getActivity());

        Attendance existing = attendanceRepository.findByEnrollmentId(enrollment.getId()).orElse(null);
        if (existing != null && existing.getCheckOutTime() == null) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Ai facut deja check-in la aceasta activitate. La plecare alege Plecare si scaneaza din nou.");
        }
        if (existing != null) {
            throw new ApiException(HttpStatus.CONFLICT, "Prezenta ta la aceasta activitate este deja inregistrata.");
        }

        Attendance a = new Attendance();
        a.setEnrollment(enrollment);
        a.setCheckInTime(LocalDateTime.now());
        a.setRegistrationType(isShortCode(request) ? RegistrationType.COD_SCURT : RegistrationType.QR);
        a.setStatus(AttendanceStatus.IN_CURS);
        attendanceRepository.save(a);

        auditService.log(auth.id(), "CHECK_IN", "PREZENTA", a.getId(), a.getRegistrationType().name());
        return toScanResult("CHECK_IN", a, "Check-in confirmat. La plecare scaneaza din nou codul.");
    }

    @Transactional
    public ScanResultDto checkOut(AuthUser auth, ScanRequest request) {
        QrCode qr = findValidCode(auth, request);
        Enrollment enrollment = getEnrollment(auth, qr.getActivity());

        Attendance a = attendanceRepository.findByEnrollmentId(enrollment.getId()).orElse(null);
        if (a == null || a.getCheckOutTime() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "Nu ai un check-in activ la aceasta activitate.");
        }
        a.setCheckOutTime(LocalDateTime.now());
        updateStatusAfterCheckout(a);

        auditService.log(auth.id(), "CHECK_OUT", "PREZENTA", a.getId(), "durata " + a.getDurationHours() + " ore");
        String message = "Check-out confirmat. Orele se adauga dupa confirmarea organizatorului.";
        if (a.getStatus() == AttendanceStatus.DURATA_INSUFICIENTA) {
            message = "Check-out inregistrat. Ai stat mai putin de " + MIN_MINUTES
                    + " minute, asa ca organizatorul va verifica prezenta.";
        }
        return toScanResult("CHECK_OUT", a, message);
    }

    // codul poate veni din QR (token) sau scris de mana (cod scurt)
    private QrCode findValidCode(AuthUser auth, ScanRequest request) {
        if (auth.role() != Role.VOLUNTAR) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Doar voluntarii isi pot inregistra prezenta.");
        }
        LocalDateTime now = LocalDateTime.now();
        QrCode qr = null;

        if (request.token() != null && !request.token().isBlank()) {
            try {
                qr = qrCodeRepository.findByToken(UUID.fromString(request.token().trim())).orElse(null);
            } catch (IllegalArgumentException e) {
                // nu e un cod de-al nostru
            }
        } else if (isShortCode(request)) {
            // daca acelasi cod scurt a mai fost folosit, il luam pe cel valid acum, altfel pe cel mai recent
            List<QrCode> codes = qrCodeRepository.findByShortCodeOrderByGeneratedAtDesc(request.shortCode().trim().toUpperCase());
            for (QrCode c : codes) {
                if (c.isValidAt(now)) {
                    qr = c;
                    break;
                }
            }
            if (qr == null && !codes.isEmpty()) {
                qr = codes.get(0);
            }
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Scaneaza codul QR sau introdu codul scurt.");
        }

        if (qr == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Codul nu este valid.");
        }
        if (!qr.isValidAt(now)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Codul a expirat. Scaneaza codul afisat acum pe ecranul organizatorului.");
        }
        return qr;
    }

    private boolean isShortCode(ScanRequest request) {
        return (request.token() == null || request.token().isBlank())
                && request.shortCode() != null && !request.shortCode().isBlank();
    }

    private Enrollment getEnrollment(AuthUser auth, Activity activity) {
        Enrollment e = enrollmentRepository.findByUserIdAndActivityId(auth.id(), activity.getId()).orElse(null);
        if (e == null || e.getStatus() != EnrollmentStatus.ACTIVA) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Nu esti inscris la activitatea \"" + activity.getTitle() + "\".");
        }
        return e;
    }

    private ScanResultDto toScanResult(String action, Attendance a, String message) {
        Activity activity = a.getEnrollment().getActivity();
        return new ScanResultDto(action, activity.getId(), activity.getTitle(), a.getCheckInTime(), a.getCheckOutTime(),
                a.getDurationHours(), a.getStatus(), message);
    }

    private void updateStatusAfterCheckout(Attendance a) {
        if (a.getDurationMinutes() < MIN_MINUTES) {
            a.setStatus(AttendanceStatus.DURATA_INSUFICIENTA);
        } else {
            a.setStatus(AttendanceStatus.DE_VERIFICAT);
        }
    }

    // ---------- organizator ----------

    // toti voluntarii inscrisi, cu sau fara prezenta
    public List<AttendanceDto> getAttendances(AuthUser auth, Integer activityId) {
        activityService.getOwnActivity(auth, activityId);
        Map<Integer, Attendance> byEnrollment = new HashMap<>();
        for (Attendance a : attendanceRepository.findByEnrollmentActivityId(activityId)) {
            byEnrollment.put(a.getEnrollment().getId(), a);
        }
        List<AttendanceDto> result = new ArrayList<>();
        for (Enrollment e : enrollmentRepository.findByActivityIdAndStatusOrderByEnrolledAtAsc(activityId, EnrollmentStatus.ACTIVA)) {
            result.add(AttendanceDto.from(e, byEnrollment.get(e.getId())));
        }
        result.sort(Comparator.comparing(AttendanceDto::userName, String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    @Transactional
    public ConfirmResultDto confirm(AuthUser auth, Integer attendanceId, BigDecimal hours) {
        Attendance a = getOwnAttendance(auth, attendanceId);
        if (a.getStatus() == AttendanceStatus.CONFIRMATA) {
            throw new ApiException(HttpStatus.CONFLICT, "Prezenta este deja confirmata.");
        }
        if (a.getCheckOutTime() == null) {
            throw new ApiException(HttpStatus.CONFLICT, "Voluntarul nu are check-out. Corecteaza orele inainte de confirmare.");
        }
        BigDecimal confirmedHours = hours != null ? hours : a.getDurationHours();
        if (confirmedHours.compareTo(new BigDecimal("0.25")) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Durata e prea mica. Introdu numarul de ore efectuate (minim 0.25).");
        }

        a.setConfirmed(true);
        a.setConfirmedHours(confirmedHours);
        a.setConfirmedAt(LocalDateTime.now());
        a.setStatus(AttendanceStatus.CONFIRMATA);
        // aici se calculeaza XP-ul, nivelul si insignele
        GamificationResultDto result = gamificationService.onAttendanceConfirmed(a);

        auditService.log(auth.id(), "CONFIRMARE_PREZENTA", "PREZENTA", a.getId(),
                confirmedHours + " ore, " + result.xpAwarded() + " XP");
        return new ConfirmResultDto(AttendanceDto.from(a.getEnrollment(), a), result);
    }

    @Transactional
    public AttendanceDto reject(AuthUser auth, Integer attendanceId) {
        Attendance a = getOwnAttendance(auth, attendanceId);
        if (a.getStatus() == AttendanceStatus.CONFIRMATA) {
            throw new ApiException(HttpStatus.CONFLICT, "O prezenta confirmata nu mai poate fi respinsa.");
        }
        a.setStatus(AttendanceStatus.RESPINSA);
        a.setConfirmed(false);
        auditService.log(auth.id(), "RESPINGERE_PREZENTA", "PREZENTA", a.getId(), null);
        return AttendanceDto.from(a.getEnrollment(), a);
    }

    // corectarea orelor de check-in / check-out
    @Transactional
    public AttendanceDto correct(AuthUser auth, Integer attendanceId, ManualAttendanceRequest request) {
        Attendance a = getOwnAttendance(auth, attendanceId);
        if (a.getStatus() == AttendanceStatus.CONFIRMATA) {
            throw new ApiException(HttpStatus.CONFLICT, "O prezenta confirmata nu mai poate fi modificata.");
        }
        checkTimes(a.getEnrollment().getActivity(), request);
        a.setCheckInTime(request.checkInTime());
        a.setCheckOutTime(request.checkOutTime());
        updateStatusAfterCheckout(a);
        auditService.log(auth.id(), "CORECTARE_PREZENTA", "PREZENTA", a.getId(),
                request.checkInTime() + " - " + request.checkOutTime());
        return AttendanceDto.from(a.getEnrollment(), a);
    }

    // pentru un voluntar inscris care nu a putut scana codul
    @Transactional
    public AttendanceDto addManual(AuthUser auth, Integer activityId, ManualAttendanceRequest request) {
        Activity activity = activityService.getOwnActivity(auth, activityId);
        Enrollment e = request.enrollmentId() == null ? null : enrollmentRepository.findById(request.enrollmentId()).orElse(null);
        if (e == null || !e.getActivity().getId().equals(activityId) || e.getStatus() != EnrollmentStatus.ACTIVA) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Voluntarul nu este inscris la aceasta activitate.");
        }
        if (attendanceRepository.findByEnrollmentId(e.getId()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Voluntarul are deja o prezenta. Foloseste corectarea orelor.");
        }
        checkTimes(activity, request);

        Attendance a = new Attendance();
        a.setEnrollment(e);
        a.setCheckInTime(request.checkInTime());
        a.setCheckOutTime(request.checkOutTime());
        a.setRegistrationType(RegistrationType.MANUAL);
        updateStatusAfterCheckout(a);
        attendanceRepository.save(a);

        auditService.log(auth.id(), "ADAUGARE_MANUALA_PREZENTA", "PREZENTA", a.getId(), "voluntar " + e.getUser().getId());
        return AttendanceDto.from(e, a);
    }

    // "Confirma toate": doar cele de verificat; cele sub 15 minute raman pentru verificare manuala
    @Transactional
    public ConfirmAllResultDto confirmAll(AuthUser auth, Integer activityId) {
        activityService.getOwnActivity(auth, activityId);
        int confirmed = 0;
        int skipped = 0;
        for (Attendance a : attendanceRepository.findByEnrollmentActivityId(activityId)) {
            if (a.getStatus() == AttendanceStatus.DE_VERIFICAT) {
                confirm(auth, a.getId(), null);
                confirmed++;
            } else if (a.getStatus() == AttendanceStatus.DURATA_INSUFICIENTA) {
                skipped++;
            }
        }
        return new ConfirmAllResultDto(confirmed, skipped);
    }

    // activitatea se incheie si codurile QR nu mai merg
    @Transactional
    public void finish(AuthUser auth, Integer activityId) {
        Activity activity = activityService.getOwnActivity(auth, activityId);
        if (activity.getStatus() != ActivityStatus.PUBLICATA) {
            throw new ApiException(HttpStatus.CONFLICT, "Doar o activitate publicata poate fi incheiata.");
        }
        activity.setStatus(ActivityStatus.FINALIZATA);
        for (QrCode qr : qrCodeRepository.findByActivityIdAndActiveTrue(activityId)) {
            qr.setActive(false);
        }
        auditService.log(auth.id(), "INCHEIERE_ACTIVITATE", "ACTIVITATE", activityId, activity.getTitle());
    }

    private Attendance getOwnAttendance(AuthUser auth, Integer attendanceId) {
        Attendance a = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Prezenta nu exista."));
        activityService.getOwnActivity(auth, a.getEnrollment().getActivity().getId());
        return a;
    }

    private void checkTimes(Activity activity, ManualAttendanceRequest request) {
        if (!request.checkOutTime().isAfter(request.checkInTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Check-out-ul trebuie sa fie dupa check-in.");
        }
        LocalDateTime from = activity.getStartAt().minusMinutes(TOLERANCE_MINUTES);
        LocalDateTime to = activity.getEndAt().plusMinutes(TOLERANCE_MINUTES);
        if (request.checkInTime().isBefore(from) || request.checkOutTime().isAfter(to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Orele trebuie sa fie in intervalul activitatii (cu o toleranta de " + TOLERANCE_MINUTES + " de minute).");
        }
        if (request.checkOutTime().isAfter(LocalDateTime.now().plusMinutes(1))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Nu poti inregistra o prezenta in viitor.");
        }
    }
}
