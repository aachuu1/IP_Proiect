package ro.unibuc.impactxp.web;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ro.unibuc.impactxp.domain.OrganizationStatus;
import ro.unibuc.impactxp.dto.OrganizationDtos.OrganizationDto;
import ro.unibuc.impactxp.dto.OrganizationDtos.OrganizerRequestPayload;
import ro.unibuc.impactxp.security.AuthUser;
import ro.unibuc.impactxp.service.OrganizerRequestService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrganizerRequestController {

    private final OrganizerRequestService service;

    public OrganizerRequestController(OrganizerRequestService service) {
        this.service = service;
    }

    /** Voluntarul solicita (sau retrimite, dupa respingere) contul de organizator. */
    @PostMapping("/organizer-requests")
    public OrganizationDto submit(@AuthenticationPrincipal AuthUser auth,
                                  @Valid @RequestBody OrganizerRequestPayload payload) {
        return service.submit(auth.id(), payload);
    }

    // ---- Administrator (protejat prin /api/admin/** -> ROLE_ADMIN) ----

    @GetMapping("/admin/organizer-requests")
    public List<OrganizationDto> list(@RequestParam(required = false) OrganizationStatus status) {
        return service.list(status);
    }

    @PostMapping("/admin/organizer-requests/{id}/approve")
    public OrganizationDto approve(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return service.approve(auth.id(), id);
    }

    @PostMapping("/admin/organizer-requests/{id}/reject")
    public OrganizationDto reject(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return service.reject(auth.id(), id);
    }

    @PostMapping("/admin/organizer-requests/{id}/revoke")
    public OrganizationDto revoke(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return service.revoke(auth.id(), id);
    }
}
