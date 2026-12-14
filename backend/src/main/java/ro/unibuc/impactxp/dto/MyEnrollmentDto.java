package ro.unibuc.impactxp.dto;

import java.time.LocalDateTime;

public record MyEnrollmentDto(Integer enrollmentId, LocalDateTime enrolledAt, ActivityDto activity) {
}
