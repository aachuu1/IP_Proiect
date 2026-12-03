package ro.unibuc.impactxp.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ro.unibuc.impactxp.dto.ActivityDtos.*;
import ro.unibuc.impactxp.security.AuthUser;
import ro.unibuc.impactxp.service.ActivityService;
import ro.unibuc.impactxp.service.EnrollmentService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ActivityController {

    private final ActivityService activityService;
    private final EnrollmentService enrollmentService;

    public ActivityController(ActivityService activityService, EnrollmentService enrollmentService) {
        this.activityService = activityService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/causes")
    public List<CauseDto> causes() {
        return activityService.causes();
    }

    // ---- Voluntar: descoperire si inscriere ----

    @GetMapping("/activities")
    public List<ActivitySummary> search(@RequestParam(required = false) String q,
                                        @RequestParam(required = false) Integer causeId,
                                        @RequestParam(defaultValue = "false") boolean onlyAvailable) {
        return activityService.search(q, causeId, onlyAvailable);
    }

    @GetMapping("/activities/{id}")
    public ActivityDetail details(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return activityService.details(auth, id);
    }

    @PostMapping("/activities/{id}/enroll")
    public ActivityDetail enroll(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return enrollmentService.enroll(auth, id);
    }

    @DeleteMapping("/activities/{id}/enroll")
    public ActivityDetail cancelEnrollment(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return enrollmentService.cancel(auth, id);
    }

    @GetMapping("/me/enrollments")
    public List<MyEnrollmentDto> myEnrollments(@AuthenticationPrincipal AuthUser auth) {
        return enrollmentService.myEnrollments(auth);
    }

    // ---- Organizator: gestionarea activitatilor ----

    @GetMapping("/organizer/activities")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public List<ActivitySummary> organizerActivities(@AuthenticationPrincipal AuthUser auth) {
        return activityService.organizerActivities(auth);
    }

    @PostMapping("/activities")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityDetail create(@AuthenticationPrincipal AuthUser auth, @Valid @RequestBody ActivityRequest request) {
        return activityService.create(auth, request);
    }

    @PutMapping("/activities/{id}")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public ActivityDetail update(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id,
                                 @Valid @RequestBody ActivityRequest request) {
        return activityService.update(auth, id, request);
    }

    @PostMapping("/activities/{id}/publish")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public ActivityDetail publish(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return activityService.publish(auth, id);
    }

    @PostMapping("/activities/{id}/cancel")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public ActivityDetail cancel(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return activityService.cancel(auth, id);
    }

    @GetMapping("/activities/{id}/enrollments")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public List<EnrollmentDto> enrollments(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return activityService.enrollments(auth, id);
    }
}
