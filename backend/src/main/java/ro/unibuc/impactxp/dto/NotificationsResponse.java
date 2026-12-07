package ro.unibuc.impactxp.dto;

import java.util.List;

public record NotificationsResponse(long unread, List<NotificationDto> items) {
}
