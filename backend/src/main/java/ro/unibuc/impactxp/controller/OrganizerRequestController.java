package ro.unibuc.impactxp.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ro.unibuc.impactxp.dto.OrganizationDto;
import ro.unibuc.impactxp.dto.OrganizerRequest;
import ro.unibuc.impactxp.model.OrganizationStatus;
import ro.unibuc.impactxp.security.AuthUser;
import ro.unibuc.impactxp.service.OrganizerRequestService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrganizerRequestController {

    private final OrganizerRequestService organizerRequestService;

    public OrganizerRequestController(OrganizerRequestService organizerRequestService) {
        this.organizerRequestService = organizerRequestService;
    }

    @PostMapping("/organizer-requests")
    public OrganizationDto submit(@AuthenticationPrincipal AuthUser auth, @Valid @RequestBody OrganizerRequest request) {
        return organizerRequestService.submit(auth.id(), request);
    }

    // rutele /api/admin/** sunt permise doar adminului (vezi SecurityConfig)
    @GetMapping("/admin/organizer-requests")
    public List<OrganizationDto> getRequests(@RequestParam(required = false) OrganizationStatus status) {
        return organizerRequestService.getRequests(status);
    }

    @PostMapping("/admin/organizer-requests/{id}/approve")
    public OrganizationDto approve(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return organizerRequestService.approve(auth.id(), id);
    }

    @PostMapping("/admin/organizer-requests/{id}/reject")
    public OrganizationDto reject(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return organizerRequestService.reject(auth.id(), id);
    }

    @PostMapping("/admin/organizer-requests/{id}/revoke")
    public OrganizationDto revoke(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return organizerRequestService.revoke(auth.id(), id);
    }
}
