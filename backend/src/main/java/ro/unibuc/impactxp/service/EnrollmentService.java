package ro.unibuc.impactxp.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.dto.ActivityDetailsDto;
import ro.unibuc.impactxp.dto.MyEnrollmentDto;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.model.*;
import ro.unibuc.impactxp.repository.ActivityRepository;
import ro.unibuc.impactxp.repository.AttendanceRepository;
import ro.unibuc.impactxp.repository.EnrollmentRepository;
import ro.unibuc.impactxp.repository.UserRepository;
import ro.unibuc.impactxp.security.AuthUser;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final ActivityRepository activityRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final ActivityService activityService;
    private final AuditService auditService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, ActivityRepository activityRepository,
                             AttendanceRepository attendanceRepository, UserRepository userRepository,
                             ActivityService activityService, AuditService auditService) {
        this.enrollmentRepository = enrollmentRepository;
        this.activityRepository = activityRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.activityService = activityService;
        this.auditService = auditService;
    }

    @Transactional
    public ActivityDetailsDto enroll(AuthUser auth, Integer activityId) {
        if (auth.role() == Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Administratorul nu se poate inscrie la activitati.");
        }
        // activitatea ramane blocata pana la finalul tranzactiei, deci numararea locurilor e corecta
        Activity activity = activityRepository.findByIdForUpdate(activityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Activitatea nu exista."));

        if (activity.getStatus() != ActivityStatus.PUBLICATA) {
            throw new ApiException(HttpStatus.CONFLICT, "Activitatea nu este deschisa pentru inscrieri.");
        }
        if (activity.getEndAt().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.CONFLICT, "Activitatea s-a incheiat.");
        }
        if (activity.getOrganization().getUser().getId().equals(auth.id())) {
            throw new ApiException(HttpStatus.CONFLICT, "Nu te poti inscrie la propria activitate.");
        }

        Enrollment enrollment = enrollmentRepository.findByUserIdAndActivityId(auth.id(), activityId).orElse(null);
        if (enrollment != null && enrollment.getStatus() == EnrollmentStatus.ACTIVA) {
            throw new ApiException(HttpStatus.CONFLICT, "Esti deja inscris la aceasta activitate.");
        }
        long taken = enrollmentRepository.countByActivityIdAndStatus(activityId, EnrollmentStatus.ACTIVA);
        if (taken >= activity.getSeats()) {
            throw new ApiException(HttpStatus.CONFLICT, "Nu mai sunt locuri disponibile.");
        }

        // daca s-a mai inscris si a anulat, refolosim inscrierea veche
        if (enrollment == null) {
            enrollment = new Enrollment();
            enrollment.setUser(userRepository.findById(auth.id()).orElseThrow());
            enrollment.setActivity(activity);
        }
        enrollment.setStatus(EnrollmentStatus.ACTIVA);
        enrollment.setEnrolledAt(LocalDateTime.now());
        enrollmentRepository.save(enrollment);

        auditService.log(auth.id(), "INSCRIERE", "INSCRIERE", enrollment.getId(), "activitate " + activityId);
        return activityService.getDetails(auth, activityId);
    }

    @Transactional
    public ActivityDetailsDto cancel(AuthUser auth, Integer activityId) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndActivityId(auth.id(), activityId).orElse(null);
        if (enrollment == null || enrollment.getStatus() != EnrollmentStatus.ACTIVA) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Nu esti inscris la aceasta activitate.");
        }
        // dupa check-in inscrierea nu mai poate fi anulata
        if (attendanceRepository.findByEnrollmentId(enrollment.getId()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Ai facut deja check-in la aceasta activitate, deci inscrierea nu mai poate fi anulata.");
        }
        enrollment.setStatus(EnrollmentStatus.ANULATA);
        auditService.log(auth.id(), "ANULARE_INSCRIERE", "INSCRIERE", enrollment.getId(), "activitate " + activityId);
        return activityService.getDetails(auth, activityId);
    }

    public List<MyEnrollmentDto> getMyEnrollments(AuthUser auth) {
        List<MyEnrollmentDto> result = new ArrayList<>();
        for (Enrollment e : enrollmentRepository.findByUserIdAndStatusOrderByEnrolledAtDesc(auth.id(), EnrollmentStatus.ACTIVA)) {
            result.add(new MyEnrollmentDto(e.getId(), e.getEnrolledAt(), activityService.toDto(e.getActivity())));
        }
        return result;
    }
}
