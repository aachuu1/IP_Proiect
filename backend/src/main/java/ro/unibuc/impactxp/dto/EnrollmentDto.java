package ro.unibuc.impactxp.dto;

import java.time.LocalDateTime;

// un voluntar inscris, vazut de organizator
public record EnrollmentDto(Integer enrollmentId, Integer userId, String userName, String userEmail,
                            LocalDateTime enrolledAt) {
}
