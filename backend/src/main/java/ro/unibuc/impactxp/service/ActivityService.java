package ro.unibuc.impactxp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.config.AppProperties;
import ro.unibuc.impactxp.domain.*;
import ro.unibuc.impactxp.dto.ActivityDtos.*;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.repository.ActivityRepository;
import ro.unibuc.impactxp.repository.CauseRepository;
import ro.unibuc.impactxp.repository.EnrollmentRepository;
import ro.unibuc.impactxp.repository.QrCodeRepository;
import ro.unibuc.impactxp.security.AuthUser;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final CauseRepository causeRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QrCodeRepository qrCodeRepository;
    private final OrganizerAccess organizerAccess;
    private final AuditService auditService;
    private final AppProperties props;
    private final Clock clock;

    public ActivityService(ActivityRepository activityRepository, CauseRepository causeRepository,
                           EnrollmentRepository enrollmentRepository, QrCodeRepository qrCodeRepository,
                           OrganizerAccess organizerAccess, AuditService auditService, AppProperties props,
                           Clock clock) {
        this.activityRepository = activityRepository;
        this.causeRepository = causeRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.qrCodeRepository = qrCodeRepository;
        this.organizerAccess = organizerAccess;
        this.auditService = auditService;
        this.props = props;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<CauseDto> causes() {
        return causeRepository.findAll().stream().map(CauseDto::from).toList();
    }

    /** Lista activitatilor disponibile: cautare dupa titlu/organizator, filtre cauza si locuri libere (A5). */
    @Transactional(readOnly = true)
    public List<ActivitySummary> search(String q, Integer causeId, boolean onlyAvailable) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        LocalDateTime now = LocalDateTime.now(clock);
        List<Activity> activities = activityRepository.search(ActivityStatus.PUBLICATA, now, causeId, query);
        List<ActivitySummary> result = toSummaries(activities);
        return onlyAvailable ? result.stream().filter(a -> a.seatsLeft() > 0).toList() : result;
    }

    @Transactional(readOnly = true)
    public ActivityDetail details(AuthUser auth, Integer id) {
        Activity a = activityRepository.findDetailedById(id).orElseThrow(() -> ApiException.notFound("Activitatea"));
        boolean owned = a.getOrganization().getUser().getId().equals(auth.id());
        if (a.getStatus() == ActivityStatus.CIORNA && !owned) {
            throw ApiException.notFound("Activitatea");
        }
        EnrollmentStatus mine = enrollmentRepository.findByUserIdAndActivityId(auth.id(), id)
                .map(Enrollment::getStatus).orElse(null);
        return new ActivityDetail(toSummary(a), a.getDescription(), a.getRequirements(), a.getContact(), owned, mine);
    }

    @Transactional(readOnly = true)
    public List<ActivitySummary> organizerActivities(AuthUser auth) {
        Organization org = organizerAccess.requireApprovedOrganization(auth);
        return toSummaries(activityRepository.findByOrganizationIdOrderByStartAtDesc(org.getId()));
    }

    @Transactional
    public ActivityDetail create(AuthUser auth, ActivityRequest req) {
        Organization org = organizerAccess.requireApprovedOrganization(auth);
        Activity a = new Activity();
        a.setOrganization(org);
        a.setCreatedAt(LocalDateTime.now(clock));
        apply(a, req);
        a.setStatus(req.publish() ? ActivityStatus.PUBLICATA : ActivityStatus.CIORNA);
        activityRepository.save(a);
        auditService.log(auth.id(), req.publish() ? "PUBLICARE_ACTIVITATE" : "CREARE_CIORNA", "ACTIVITATE",
                a.getId(), a.getTitle());
        return details(auth, a.getId());
    }

    @Transactional
    public ActivityDetail update(AuthUser auth, Integer id, ActivityRequest req) {
        Activity a = organizerAccess.requireOwnActivity(auth, id);
        if (a.getStatus() == ActivityStatus.ANULATA || a.getStatus() == ActivityStatus.FINALIZATA) {
            throw ApiException.conflict("INVALID_STATE", "O activitate anulata sau finalizata nu mai poate fi editata.");
        }
        long enrolled = enrollmentRepository.countByActivityIdAndStatus(id, EnrollmentStatus.ACTIVA);
        if (req.seats() < enrolled) {
            throw ApiException.badRequest("SEATS_TOO_LOW",
                    "Numarul de locuri nu poate fi mai mic decat numarul de inscrisi (" + enrolled + ").");
        }
        apply(a, req);
        if (req.publish() && a.getStatus() == ActivityStatus.CIORNA) {
            a.setStatus(ActivityStatus.PUBLICATA);
        }
        auditService.log(auth.id(), "EDITARE_ACTIVITATE", "ACTIVITATE", a.getId(), a.getTitle());
        return details(auth, id);
    }

    @Transactional
    public ActivityDetail publish(AuthUser auth, Integer id) {
        Activity a = organizerAccess.requireOwnActivity(auth, id);
        if (a.getStatus() != ActivityStatus.CIORNA) {
            throw ApiException.conflict("INVALID_STATE", "Doar o ciorna poate fi publicata.");
        }
        a.setStatus(ActivityStatus.PUBLICATA);
        auditService.log(auth.id(), "PUBLICARE_ACTIVITATE", "ACTIVITATE", a.getId(), a.getTitle());
        return details(auth, id);
    }

    @Transactional
    public ActivityDetail cancel(AuthUser auth, Integer id) {
        Activity a = organizerAccess.requireOwnActivity(auth, id);
        if (a.getStatus() == ActivityStatus.FINALIZATA) {
            throw ApiException.conflict("INVALID_STATE", "O activitate finalizata nu mai poate fi anulata.");
        }
        a.setStatus(ActivityStatus.ANULATA);
        qrCodeRepository.deactivateAllForActivity(id);
        auditService.log(auth.id(), "ANULARE_ACTIVITATE", "ACTIVITATE", a.getId(), a.getTitle());
        return details(auth, id);
    }

    /** Lista voluntarilor inscrisi la o activitate proprie (SA20). */
    @Transactional(readOnly = true)
    public List<EnrollmentDto> enrollments(AuthUser auth, Integer id) {
        organizerAccess.requireOwnActivity(auth, id);
        return enrollmentRepository.findByActivityIdAndStatusOrderByEnrolledAtAsc(id, EnrollmentStatus.ACTIVA)
                .stream()
                .map(e -> new EnrollmentDto(e.getId(), e.getUser().getId(), e.getUser().getName(),
                        e.getUser().getEmail(), e.getEnrolledAt()))
                .toList();
    }

    private void apply(Activity a, ActivityRequest req) {
        Cause cause = causeRepository.findById(req.causeId()).orElseThrow(() -> ApiException.notFound("Cauza"));
        a.setCause(cause);
        a.setTitle(req.title().trim());
        a.setDescription(req.description().trim());
        a.setStartAt(req.startAt());
        a.setEndAt(req.endAt());
        a.setLocation(req.location().trim());
        a.setSeats(req.seats());
        a.setRequirements(req.requirements());
        a.setContact(req.contact());
    }

    ActivitySummary toSummary(Activity a) {
        long enrolled = enrollmentRepository.countByActivityIdAndStatus(a.getId(), EnrollmentStatus.ACTIVA);
        return ActivitySummary.from(a, enrolled, isInProgress(a));
    }

    List<ActivitySummary> toSummaries(List<Activity> activities) {
        Map<Integer, Long> counts = enrollmentRepository.countActiveByActivity(
                activities.stream().map(Activity::getId).toList());
        return activities.stream()
                .map(a -> ActivitySummary.from(a, counts.getOrDefault(a.getId(), 0L), isInProgress(a)))
                .toList();
    }

    boolean isInProgress(Activity a) {
        return a.isInProgress(LocalDateTime.now(clock), props.attendance().scheduleToleranceMinutes());
    }
}
