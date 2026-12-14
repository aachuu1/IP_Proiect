package ro.unibuc.impactxp.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ro.unibuc.impactxp.dto.*;
import ro.unibuc.impactxp.security.AuthUser;
import ro.unibuc.impactxp.service.AttendanceService;
import ro.unibuc.impactxp.service.ProfileService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final ProfileService profileService;

    public AttendanceController(AttendanceService attendanceService, ProfileService profileService) {
        this.attendanceService = attendanceService;
        this.profileService = profileService;
    }

    // voluntarul: scanarea la sosire si la plecare
    @PostMapping("/attendance/checkin")
    public ScanResultDto checkIn(@AuthenticationPrincipal AuthUser auth, @RequestBody ScanRequest request) {
        return attendanceService.checkIn(auth, request);
    }

    @PostMapping("/attendance/checkout")
    public ScanResultDto checkOut(@AuthenticationPrincipal AuthUser auth, @RequestBody ScanRequest request) {
        return attendanceService.checkOut(auth, request);
    }

    @GetMapping("/me/profile")
    @PreAuthorize("hasRole('VOLUNTAR')")
    public ProfileDto getProfile(@AuthenticationPrincipal AuthUser auth) {
        return profileService.getProfile(auth.id());
    }

    // organizatorul: confirmarea prezentelor
    @GetMapping("/activities/{id}/attendances")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public List<AttendanceDto> getAttendances(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return attendanceService.getAttendances(auth, id);
    }

    @PostMapping("/activities/{id}/attendances/manual")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceDto addManual(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id,
                                   @Valid @RequestBody ManualAttendanceRequest request) {
        return attendanceService.addManual(auth, id, request);
    }

    @PostMapping("/activities/{id}/attendances/confirm-all")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public ConfirmAllResultDto confirmAll(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return attendanceService.confirmAll(auth, id);
    }

    @PostMapping("/activities/{id}/finish")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void finish(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        attendanceService.finish(auth, id);
    }

    @PostMapping("/attendances/{id}/confirm")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public ConfirmResultDto confirm(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id,
                                    @Valid @RequestBody(required = false) ConfirmRequest request) {
        return attendanceService.confirm(auth, id, request == null ? null : request.hours());
    }

    @PostMapping("/attendances/{id}/reject")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public AttendanceDto reject(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return attendanceService.reject(auth, id);
    }

    @PutMapping("/attendances/{id}")
    @PreAuthorize("hasRole('ORGANIZATOR')")
    public AttendanceDto correct(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id,
                                 @Valid @RequestBody ManualAttendanceRequest request) {
        return attendanceService.correct(auth, id, request);
    }
}
