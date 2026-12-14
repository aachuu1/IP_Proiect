package ro.unibuc.impactxp.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ro.unibuc.impactxp.dto.QrDto;
import ro.unibuc.impactxp.security.AuthUser;
import ro.unibuc.impactxp.service.QrService;

@RestController
@RequestMapping("/api/activities/{id}/qr")
@PreAuthorize("hasRole('ORGANIZATOR')")
public class QrController {

    private final QrService qrService;

    public QrController(QrService qrService) {
        this.qrService = qrService;
    }

    @PostMapping("/generate")
    public QrDto generate(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return qrService.generate(auth, id);
    }

    @GetMapping("/current")
    public QrDto getCurrent(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        return qrService.getCurrent(auth, id);
    }

    @PostMapping("/stop")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void stop(@AuthenticationPrincipal AuthUser auth, @PathVariable Integer id) {
        qrService.stop(auth, id);
    }
}
