package ro.unibuc.impactxp.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public final class QrDtos {

    private QrDtos() {
    }

    /**
     * Token-ul curent al activitatii. qrImage este PNG-ul generat cu ZXing pe server,
     * ca data URL, gata de afisat in <img>. shortCode este codul de fallback de 6 caractere (3.1.5).
     */
    public record QrResponse(
            Integer activityId,
            UUID token,
            String shortCode,
            LocalDateTime generatedAt,
            LocalDateTime expiresAt,
            long ttlSeconds,
            String qrImage
    ) {
    }
}
