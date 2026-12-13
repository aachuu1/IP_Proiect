package ro.unibuc.impactxp.dto;

import ro.unibuc.impactxp.model.AttendanceStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// action e CHECK_IN sau CHECK_OUT
public record ScanResultDto(
        String action,
        Integer activityId,
        String activityTitle,
        LocalDateTime checkInTime,
        LocalDateTime checkOutTime,
        BigDecimal durationHours,
        AttendanceStatus status,
        String message
) {
}
