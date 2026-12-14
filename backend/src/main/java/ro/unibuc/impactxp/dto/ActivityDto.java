package ro.unibuc.impactxp.dto;

import ro.unibuc.impactxp.model.ActivityStatus;

import java.time.LocalDateTime;

// datele unei activitati afisate in liste
public record ActivityDto(
        Integer id,
        String title,
        CauseDto cause,
        Integer organizationId,
        String organizationName,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String location,
        int seats,
        long enrolledCount,
        long seatsLeft,
        ActivityStatus status,
        boolean inProgress
) {
}
