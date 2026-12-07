package ro.unibuc.impactxp.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivityTest {

    private Activity activity(ActivityStatus status, LocalDateTime start, LocalDateTime end) {
        Activity a = new Activity();
        a.setStatus(status);
        a.setStartAt(start);
        a.setEndAt(end);
        return a;
    }

    @Test
    void publishedActivityIsInProgressDuringItsInterval() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 5, 10, 0);
        Activity a = activity(ActivityStatus.PUBLICATA, start, start.plusHours(3));

        assertTrue(a.isInProgress(start.plusMinutes(30)));
        assertTrue(a.isInProgress(start.minusMinutes(59)));   // in toleranta de o ora
        assertFalse(a.isInProgress(start.minusHours(2)));
        assertFalse(a.isInProgress(start.plusHours(5)));
    }

    @Test
    void draftOrCancelledActivityIsNeverInProgress() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 5, 10, 0);
        assertFalse(activity(ActivityStatus.CIORNA, start, start.plusHours(3)).isInProgress(start.plusMinutes(10)));
        assertFalse(activity(ActivityStatus.ANULATA, start, start.plusHours(3)).isInProgress(start.plusMinutes(10)));
    }
}
