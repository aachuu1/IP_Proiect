package ro.unibuc.impactxp.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainRulesTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 5, 9, 0);

    private static Activity activity(ActivityStatus status) {
        Activity a = new Activity();
        a.setStatus(status);
        a.setStartAt(START);
        a.setEndAt(START.plusHours(4));
        return a;
    }

    @Test
    void activityIsInProgressOnlyWhenPublishedAndWithinToleratedInterval() {
        Activity a = activity(ActivityStatus.PUBLICATA);
        assertTrue(a.isInProgress(START.plusHours(1), 60));
        assertTrue(a.isInProgress(START.minusMinutes(60), 60));
        assertTrue(a.isInProgress(START.plusHours(5), 60));
        assertFalse(a.isInProgress(START.minusMinutes(61), 60));
        assertFalse(a.isInProgress(START.plusHours(5).plusMinutes(1), 60));
    }

    @Test
    void draftOrCancelledActivityIsNeverInProgress() {
        assertFalse(activity(ActivityStatus.CIORNA).isInProgress(START.plusHours(1), 60));
        assertFalse(activity(ActivityStatus.ANULATA).isInProgress(START.plusHours(1), 60));
    }

    @Test
    void qrCodeIsValidOnlyWhileActiveAndBeforeExpiry() {
        QrCode qr = new QrCode();
        qr.setActive(true);
        qr.setExpiresAt(START.plusSeconds(60));
        assertTrue(qr.isValidAt(START.plusSeconds(59)));
        assertFalse(qr.isValidAt(START.plusSeconds(60)));
        qr.setActive(false);
        assertFalse(qr.isValidAt(START));
    }
}
