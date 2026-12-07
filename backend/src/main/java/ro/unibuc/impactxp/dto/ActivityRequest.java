package ro.unibuc.impactxp.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record ActivityRequest(
        @NotNull(message = "Alege cauza.")
        Integer causeId,

        @NotBlank(message = "Titlul este obligatoriu.")
        String title,

        @NotBlank(message = "Descrierea este obligatorie.")
        String description,

        @NotNull(message = "Data de inceput este obligatorie.")
        LocalDateTime startAt,

        @NotNull(message = "Data de sfarsit este obligatorie.")
        LocalDateTime endAt,

        @NotBlank(message = "Locatia este obligatorie.")
        String location,

        @Min(value = 1, message = "Numarul de locuri trebuie sa fie cel putin 1.")
        int seats,

        String requirements,
        String contact,

        // true = publica direct, false = salveaza ca ciorna
        boolean publish
) {
}
