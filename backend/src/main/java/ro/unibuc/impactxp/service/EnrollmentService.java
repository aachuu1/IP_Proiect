package ro.unibuc.impactxp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.domain.*;
import ro.unibuc.impactxp.dto.ActivityDtos.ActivityDetail;
import ro.unibuc.impactxp.dto.ActivityDtos.MyEnrollmentDto;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.repository.ActivityRepository;
import ro.unibuc.impactxp.repository.EnrollmentRepository;
import ro.unibuc.impactxp.repository.UserRepository;
import ro.unibuc.impactxp.security.AuthUser;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final ActivityService activityService;
    private final AuditService auditService;
    private final Clock clock;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, ActivityRepository activityRepository,
                             UserRepository userRepository, ActivityService activityService,
                             AuditService auditService, Clock clock) {
        this.enrollmentRepository = enrollmentRepository;
        this.activityRepository = activityRepository;
        this.userRepository = userRepository;
        this.activityService = activityService;
        this.auditService = auditService;
        this.clock = clock;
    }

    /**
     * Inscriere cu limita de locuri (SA07). Randul activitatii e blocat (SELECT ... FOR UPDATE),
     * deci verificarea locurilor si inserarea sunt atomice chiar la inscrieri simultane (SP05).
     * Constrangerea UNIQUE (utilizator, activitate) previne dublurile.
     */
    @Transactional
    public ActivityDetail enroll(AuthUser auth, Integer activityId) {
        if (auth.role() == Role.ADMIN) {
            throw ApiException.forbidden("Administratorul nu se poate inscrie la activitati.");
        }
        Activity activity = activityRepository.findByIdForUpdate(activityId)
                .orElseThrow(() -> ApiException.notFound("Activitatea"));
        LocalDateTime now = LocalDateTime.now(clock);
        if (activity.getStatus() != ActivityStatus.PUBLICATA) {
            throw ApiException.conflict("NOT_OPEN", "Activitatea nu este deschisa pentru inscrieri.");
        }
        if (activity.getEndAt().isBefore(now)) {
            throw ApiException.conflict("ACTIVITY_ENDED", "Activitatea s-a incheiat.");
        }
        if (activity.getOrganization().getUser().getId().equals(auth.id())) {
            throw ApiException.conflict("OWN_ACTIVITY", "Nu te poti inscrie la propria activitate.");
        }

        Enrollment enrollment = enrollmentRepository.findByUserIdAndActivityId(auth.id(), activityId).orElse(null);
        if (enrollment != null && enrollment.getStatus() == EnrollmentStatus.ACTIVA) {
            throw ApiException.conflict("ALREADY_ENROLLED", "Esti deja inscris la aceasta activitate.");
        }
        long taken = enrollmentRepository.countByActivityIdAndStatus(activityId, EnrollmentStatus.ACTIVA);
        if (taken >= activity.getSeats()) {
            throw ApiException.conflict("NO_SEATS", "Nu mai sunt locuri disponibile.");
        }

        if (enrollment == null) {
            enrollment = new Enrollment();
            enrollment.setUser(userRepository.getReferenceById(auth.id()));
            enrollment.setActivity(activity);
        }
        enrollment.setStatus(EnrollmentStatus.ACTIVA);
        enrollment.setEnrolledAt(now);
        enrollmentRepository.save(enrollment);
        auditService.log(auth.id(), "INSCRIERE", "INSCRIERE", enrollment.getId(), "activitate " + activityId);
        return activityService.details(auth, activityId);
    }

    /** Anularea inscrierii elibereaza locul (SA08). Nu se poate anula dupa check-in. */
    @Transactional
    public ActivityDetail cancel(AuthUser auth, Integer activityId) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndActivityId(auth.id(), activityId)
                .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVA)
                .orElseThrow(() -> ApiException.notFound("Inscrierea"));
        ensureCancellable(enrollment);
        enrollment.setStatus(EnrollmentStatus.ANULATA);
        auditService.log(auth.id(), "ANULARE_INSCRIERE", "INSCRIERE", enrollment.getId(), "activitate " + activityId);
        return activityService.details(auth, activityId);
    }

    /** Punct de extensie: fluxul de prezenta interzice anularea dupa check-in. */
    protected void ensureCancellable(Enrollment enrollment) {
        // Implementat in Sprint 3 odata cu prezentele.
    }

    @Transactional(readOnly = true)
    public List<MyEnrollmentDto> myEnrollments(AuthUser auth) {
        return enrollmentRepository.findByUserIdAndStatusOrderByEnrolledAtDesc(auth.id(), EnrollmentStatus.ACTIVA)
                .stream()
                .map(e -> new MyEnrollmentDto(e.getId(), e.getEnrolledAt(), activityService.toSummary(e.getActivity())))
                .toList();
    }
}
