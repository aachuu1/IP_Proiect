package ro.unibuc.impactxp.dto;

import java.time.LocalDateTime;

public record NotificationDto(Integer id, String type, String title, String message, boolean read,
                              LocalDateTime createdAt) {
}
