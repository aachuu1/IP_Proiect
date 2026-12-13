package ro.unibuc.impactxp.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

// pentru adaugarea manuala a unei prezente sau corectarea orelor
public record ManualAttendanceRequest(
        Integer enrollmentId,
        @NotNull(message = "Ora de check-in este obligatorie.")
        LocalDateTime checkInTime,
        @NotNull(message = "Ora de check-out este obligatorie.")
        LocalDateTime checkOutTime
) {
}
