package ro.unibuc.impactxp.dto;

import ro.unibuc.impactxp.model.AttendanceStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// o activitate din istoricul voluntarului
public record HistoryItemDto(
        Integer attendanceId,
        Integer activityId,
        String activityTitle,
        CauseDto cause,
        String organizationName,
        LocalDateTime date,
        AttendanceStatus status,
        BigDecimal durationHours,
        BigDecimal confirmedHours,
        int xpAwarded
) {
}
