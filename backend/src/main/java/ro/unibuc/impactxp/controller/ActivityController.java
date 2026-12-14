package ro.unibuc.impactxp.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ro.unibuc.impactxp.dto.*;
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
    public List<CauseDto> getCauses() {
        return activityService.getCauses();
    }

    // ---- voluntar ----

    @GetMapping("/activities")
    public List<ActivityDto> search(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) Integer causeId,
                                    @RequestParam(defaultValue = "false") boolean onlyAvailable) {
        return activityService.search(q, causeId, onlyAvailable);
    }

    @GetMapping("/activities/{id}")
    public ActivityDetailsDto getDetails(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return activityService.getDetails(auth, id);
    }

    @PostMapping("/activities/{id}/enroll")
    public ActivityDetailsDto enroll(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return enrollmentService.enroll(auth, id);
    }

    @DeleteMapping("/activities/{id}/enroll")
    public ActivityDetailsDto cancelEnrollment(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return enrollmentService.cancel(auth, id);
    }

    @GetMapping("/me/enrollments")
    public List<MyEnrollmentDto> getMyEnrollments(@AuthenticationPrincipal AuthUser auth) {
        return enrollmentService.getMyEnrollments(auth);
    }

    // ---- organizator ----

    @GetMapping("/organizer/activities")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public List<ActivityDto> getOrganizerActivities(@AuthenticationPrincipal AuthUser auth) {
        return activityService.getOrganizerActivities(auth);
    }

    @PostMapping("/activities")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityDetailsDto create(@AuthenticationPrincipal AuthUser auth, @Valid @RequestBody ActivityRequest request) {
        return activityService.create(auth, request);
    }

    @PutMapping("/activities/{id}")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public ActivityDetailsDto update(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id,
                                     @Valid @RequestBody ActivityRequest request) {
        return activityService.update(auth, id, request);
    }

    @PostMapping("/activities/{id}/publish")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public ActivityDetailsDto publish(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return activityService.publish(auth, id);
    }

    @PostMapping("/activities/{id}/cancel")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public ActivityDetailsDto cancel(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return activityService.cancel(auth, id);
    }

    @GetMapping("/activities/{id}/enrollments")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public List<EnrollmentDto> getEnrollments(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return activityService.getEnrollments(auth, id);
    }
}
