package ro.unibuc.impactxp.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QrCodeTest {

    @Test
    void codeIsValidOnlyWhileActiveAndBeforeExpiry() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 5, 10, 0);
        QrCode qr = new QrCode();
        qr.setExpiresAt(now.plusSeconds(60));

        assertTrue(qr.isValidAt(now.plusSeconds(30)));
        assertFalse(qr.isValidAt(now.plusSeconds(61)));

        qr.setActive(false);
        assertFalse(qr.isValidAt(now.plusSeconds(30)));
    }
}
