package ro.unibuc.impactxp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Numele este obligatoriu.")
        String name,

        @NotBlank(message = "Email-ul este obligatoriu.")
        @Email(message = "Email-ul nu este valid.")
        String email,

        @NotBlank(message = "Parola este obligatorie.")
        @Size(min = 8, message = "Parola trebuie sa aiba minim 8 caractere.")
        String password,

        // acordul GDPR e obligatoriu
        @AssertTrue(message = "Trebuie sa iti exprimi acordul pentru prelucrarea datelor personale.")
        boolean gdprConsent,

        boolean wantsOrganizer,

        @Valid
        OrganizerRequest organization
) {
}
