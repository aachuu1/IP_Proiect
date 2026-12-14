package ro.unibuc.impactxp.dto;

import java.time.LocalDateTime;
import java.util.UUID;

// qrImage e poza PNG in base64, se pune direct in <img src>
public record QrDto(Integer activityId, UUID token, String shortCode, LocalDateTime generatedAt,
                    LocalDateTime expiresAt, long ttlSeconds, String qrImage) {
}
