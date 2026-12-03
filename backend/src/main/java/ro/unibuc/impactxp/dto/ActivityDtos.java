package ro.unibuc.impactxp.dto;

import jakarta.validation.constraints.*;
import ro.unibuc.impactxp.domain.Activity;
import ro.unibuc.impactxp.domain.ActivityStatus;
import ro.unibuc.impactxp.domain.Cause;
import ro.unibuc.impactxp.domain.EnrollmentStatus;

import java.time.LocalDateTime;

public final class ActivityDtos {

    private ActivityDtos() {
    }

    public record CauseDto(Integer id, String name, String color) {
        public static CauseDto from(Cause c) {
            return new CauseDto(c.getId(), c.getName(), c.getColor());
        }
    }

    public record ActivityRequest(
            @NotNull(message = "Alege cauza.")
            Integer causeId,

            @NotBlank(message = "Titlul este obligatoriu.")
            @Size(max = 200)
            String title,

            @NotBlank(message = "Descrierea este obligatorie.")
            @Size(max = 5000)
            String description,

            @NotNull(message = "Data de inceput este obligatorie.")
            LocalDateTime startAt,

            @NotNull(message = "Data de sfarsit este obligatorie.")
            LocalDateTime endAt,

            @NotBlank(message = "Locatia este obligatorie.")
            @Size(max = 255)
            String location,

            @Min(value = 1, message = "Numarul de locuri trebuie sa fie cel putin 1.")
            @Max(value = 1000, message = "Numarul de locuri poate fi maxim 1000.")
            int seats,

            @Size(max = 2000)
            String requirements,

            @Size(max = 255)
            String contact,

            /* true = "Publica activitatea", false = "Salveaza ciorna" */
            boolean publish
    ) {
        @AssertTrue(message = "Data de sfarsit trebuie sa fie dupa data de inceput.")
        public boolean isIntervalValid() {
            return startAt == null || endAt == null || endAt.isAfter(startAt);
        }
    }

    public record ActivitySummary(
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
        public static ActivitySummary from(Activity a, long enrolledCount, boolean inProgress) {
            return new ActivitySummary(a.getId(), a.getTitle(), CauseDto.from(a.getCause()),
                    a.getOrganization().getId(), a.getOrganization().getName(), a.getStartAt(), a.getEndAt(),
                    a.getLocation(), a.getSeats(), enrolledCount, Math.max(0, a.getSeats() - enrolledCount),
                    a.getStatus(), inProgress);
        }
    }

    public record ActivityDetail(
            ActivitySummary summary,
            String description,
            String requirements,
            String contact,
            boolean ownedByMe,
            EnrollmentStatus myEnrollmentStatus
    ) {
    }

    public record MyEnrollmentDto(Integer enrollmentId, LocalDateTime enrolledAt, ActivitySummary activity) {
    }

    public record EnrollmentDto(
            Integer enrollmentId,
            Integer userId,
            String userName,
            String userEmail,
            LocalDateTime enrolledAt
    ) {
    }
}
