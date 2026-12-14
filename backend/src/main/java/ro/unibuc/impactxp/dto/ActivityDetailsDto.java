package ro.unibuc.impactxp.dto;

import ro.unibuc.impactxp.model.EnrollmentStatus;

public record ActivityDetailsDto(
        ActivityDto summary,
        String description,
        String requirements,
        String contact,
        boolean ownedByMe,
        EnrollmentStatus myEnrollmentStatus,
        MyAttendanceDto myAttendance
) {
}
