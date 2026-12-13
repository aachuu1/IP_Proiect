package ro.unibuc.impactxp.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.dto.*;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.model.*;
import ro.unibuc.impactxp.repository.ActivityRepository;
import ro.unibuc.impactxp.repository.AttendanceRepository;
import ro.unibuc.impactxp.repository.CauseRepository;
import ro.unibuc.impactxp.repository.EnrollmentRepository;
import ro.unibuc.impactxp.repository.OrganizationRepository;
import ro.unibuc.impactxp.repository.QrCodeRepository;
import ro.unibuc.impactxp.security.AuthUser;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final CauseRepository causeRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final OrganizationRepository organizationRepository;
    private final QrCodeRepository qrCodeRepository;
    private final AttendanceRepository attendanceRepository;
    private final AuditService auditService;

    public ActivityService(ActivityRepository activityRepository, CauseRepository causeRepository,
                           EnrollmentRepository enrollmentRepository, OrganizationRepository organizationRepository,
                           QrCodeRepository qrCodeRepository, AttendanceRepository attendanceRepository,
                           AuditService auditService) {
        this.activityRepository = activityRepository;
        this.causeRepository = causeRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.organizationRepository = organizationRepository;
        this.qrCodeRepository = qrCodeRepository;
        this.attendanceRepository = attendanceRepository;
        this.auditService = auditService;
    }

    public List<CauseDto> getCauses() {
        List<CauseDto> result = new ArrayList<>();
        for (Cause c : causeRepository.findAll()) {
            result.add(CauseDto.from(c));
        }
        return result;
    }

    // activitatile publicate care nu s-au terminat, cu filtrele din pagina de cautare
    public List<ActivityDto> search(String q, Integer causeId, boolean onlyAvailable) {
        List<Activity> activities = activityRepository
                .findByStatusAndEndAtAfterOrderByStartAtAsc(ActivityStatus.PUBLICATA, LocalDateTime.now());
        String text = q == null ? "" : q.trim().toLowerCase();

        List<ActivityDto> result = new ArrayList<>();
        for (Activity a : activities) {
            if (causeId != null && !a.getCause().getId().equals(causeId)) {
                continue;
            }
            // cautam textul in titlu sau in numele organizatiei
            if (!text.isEmpty() && !a.getTitle().toLowerCase().contains(text)
                    && !a.getOrganization().getName().toLowerCase().contains(text)) {
                continue;
            }
            ActivityDto dto = toDto(a);
            if (onlyAvailable && dto.seatsLeft() == 0) {
                continue;
            }
            result.add(dto);
        }
        return result;
    }

    public ActivityDetailsDto getDetails(AuthUser auth, Integer id) {
        Activity a = findActivity(id);
        boolean mine = a.getOrganization().getUser().getId().equals(auth.id());
        // ciornele le vede doar organizatorul care le-a creat
        if (a.getStatus() == ActivityStatus.CIORNA && !mine) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Activitatea nu exista.");
        }
        Enrollment enrollment = enrollmentRepository.findByUserIdAndActivityId(auth.id(), id).orElse(null);
        EnrollmentStatus myStatus = enrollment == null ? null : enrollment.getStatus();
        // prezenta voluntarului la activitate (daca a scanat deja)
        MyAttendanceDto myAttendance = null;
        if (enrollment != null) {
            Attendance att = attendanceRepository.findByEnrollmentId(enrollment.getId()).orElse(null);
            if (att != null) {
                myAttendance = MyAttendanceDto.from(att);
            }
        }
        return new ActivityDetailsDto(toDto(a), a.getDescription(), a.getRequirements(), a.getContact(), mine, myStatus,
                myAttendance);
    }

    public List<ActivityDto> getOrganizerActivities(AuthUser auth) {
        Organization org = getApprovedOrganization(auth);
        List<ActivityDto> result = new ArrayList<>();
        for (Activity a : activityRepository.findByOrganizationIdOrderByStartAtDesc(org.getId())) {
            result.add(toDto(a));
        }
        return result;
    }

    @Transactional
    public ActivityDetailsDto create(AuthUser auth, ActivityRequest request) {
        Organization org = getApprovedOrganization(auth);
        checkInterval(request);

        Activity a = new Activity();
        a.setOrganization(org);
        a.setCreatedAt(LocalDateTime.now());
        copyFields(a, request);
        a.setStatus(request.publish() ? ActivityStatus.PUBLICATA : ActivityStatus.CIORNA);
        activityRepository.save(a);

        auditService.log(auth.id(), request.publish() ? "PUBLICARE_ACTIVITATE" : "CREARE_CIORNA",
                "ACTIVITATE", a.getId(), a.getTitle());
        return getDetails(auth, a.getId());
    }

    @Transactional
    public ActivityDetailsDto update(AuthUser auth, Integer id, ActivityRequest request) {
        Activity a = getOwnActivity(auth, id);
        if (a.getStatus() == ActivityStatus.ANULATA || a.getStatus() == ActivityStatus.FINALIZATA) {
            throw new ApiException(HttpStatus.CONFLICT, "O activitate anulata sau finalizata nu mai poate fi editata.");
        }
        checkInterval(request);
        long enrolled = enrollmentRepository.countByActivityIdAndStatus(id, EnrollmentStatus.ACTIVA);
        if (request.seats() < enrolled) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Numarul de locuri nu poate fi mai mic decat numarul de inscrisi (" + enrolled + ").");
        }

        copyFields(a, request);
        if (request.publish() && a.getStatus() == ActivityStatus.CIORNA) {
            a.setStatus(ActivityStatus.PUBLICATA);
        }
        auditService.log(auth.id(), "EDITARE_ACTIVITATE", "ACTIVITATE", a.getId(), a.getTitle());
        return getDetails(auth, id);
    }

    @Transactional
    public ActivityDetailsDto publish(AuthUser auth, Integer id) {
        Activity a = getOwnActivity(auth, id);
        if (a.getStatus() != ActivityStatus.CIORNA) {
            throw new ApiException(HttpStatus.CONFLICT, "Doar o ciorna poate fi publicata.");
        }
        a.setStatus(ActivityStatus.PUBLICATA);
        auditService.log(auth.id(), "PUBLICARE_ACTIVITATE", "ACTIVITATE", a.getId(), a.getTitle());
        return getDetails(auth, id);
    }

    @Transactional
    public ActivityDetailsDto cancel(AuthUser auth, Integer id) {
        Activity a = getOwnActivity(auth, id);
        if (a.getStatus() == ActivityStatus.FINALIZATA) {
            throw new ApiException(HttpStatus.CONFLICT, "O activitate finalizata nu mai poate fi anulata.");
        }
        a.setStatus(ActivityStatus.ANULATA);
        // dupa anulare codul QR nu mai trebuie sa mearga
        for (QrCode qr : qrCodeRepository.findByActivityIdAndActiveTrue(id)) {
            qr.setActive(false);
        }
        auditService.log(auth.id(), "ANULARE_ACTIVITATE", "ACTIVITATE", a.getId(), a.getTitle());
        return getDetails(auth, id);
    }

    // lista voluntarilor inscrisi, pentru organizator
    public List<EnrollmentDto> getEnrollments(AuthUser auth, Integer id) {
        getOwnActivity(auth, id);
        List<EnrollmentDto> result = new ArrayList<>();
        for (Enrollment e : enrollmentRepository.findByActivityIdAndStatusOrderByEnrolledAtAsc(id, EnrollmentStatus.ACTIVA)) {
            result.add(new EnrollmentDto(e.getId(), e.getUser().getId(), e.getUser().getName(),
                    e.getUser().getEmail(), e.getEnrolledAt()));
        }
        return result;
    }

    // organizatia userului logat, doar daca e organizator aprobat
    public Organization getApprovedOrganization(AuthUser auth) {
        if (auth.role() != Role.ORGANIZATOR) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Doar organizatorii aprobati pot face aceasta actiune.");
        }
        Organization org = organizationRepository.findByUserId(auth.id()).orElse(null);
        if (org == null || org.getStatus() != OrganizationStatus.APROBATA) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Organizatia ta nu este aprobata.");
        }
        return org;
    }

    // activitatea trebuie sa fie a organizatiei userului logat
    public Activity getOwnActivity(AuthUser auth, Integer id) {
        Organization org = getApprovedOrganization(auth);
        Activity a = findActivity(id);
        if (!a.getOrganization().getId().equals(org.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Activitatea nu apartine organizatiei tale.");
        }
        return a;
    }

    public ActivityDto toDto(Activity a) {
        long enrolled = enrollmentRepository.countByActivityIdAndStatus(a.getId(), EnrollmentStatus.ACTIVA);
        long seatsLeft = Math.max(0, a.getSeats() - enrolled);
        return new ActivityDto(a.getId(), a.getTitle(), CauseDto.from(a.getCause()), a.getOrganization().getId(),
                a.getOrganization().getName(), a.getStartAt(), a.getEndAt(), a.getLocation(), a.getSeats(),
                enrolled, seatsLeft, a.getStatus(), a.isInProgress(LocalDateTime.now()));
    }

    private Activity findActivity(Integer id) {
        return activityRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Activitatea nu exista."));
    }

    private void checkInterval(ActivityRequest request) {
        if (!request.endAt().isAfter(request.startAt())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Data de sfarsit trebuie sa fie dupa data de inceput.");
        }
    }

    private void copyFields(Activity a, ActivityRequest request) {
        Cause cause = causeRepository.findById(request.causeId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cauza nu exista."));
        a.setCause(cause);
        a.setTitle(request.title().trim());
        a.setDescription(request.description().trim());
        a.setStartAt(request.startAt());
        a.setEndAt(request.endAt());
        a.setLocation(request.location().trim());
        a.setSeats(request.seats());
        a.setRequirements(request.requirements());
        a.setContact(request.contact());
    }
}
