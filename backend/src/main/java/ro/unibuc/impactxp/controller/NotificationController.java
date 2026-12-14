package ro.unibuc.impactxp.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ro.unibuc.impactxp.dto.NotificationsResponse;
import ro.unibuc.impactxp.security.AuthUser;
import ro.unibuc.impactxp.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public NotificationsResponse getNotifications(@AuthenticationPrincipal AuthUser auth) {
        return notificationService.getNotifications(auth.id());
    }

    @PostMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllRead(@AuthenticationPrincipal AuthUser auth) {
        notificationService.markAllRead(auth.id());
    }
}
