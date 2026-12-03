package ro.unibuc.impactxp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import ro.unibuc.impactxp.domain.Role;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "Numele este obligatoriu.")
            @Size(max = 150, message = "Numele poate avea maxim 150 de caractere.")
            String name,

            @NotBlank(message = "Email-ul este obligatoriu.")
            @Email(message = "Email-ul nu este valid.")
            @Size(max = 255)
            String email,

            @NotBlank(message = "Parola este obligatorie.")
            @Size(min = 8, max = 100, message = "Parola trebuie sa aiba minim 8 caractere.")
            String password,

            /* GDPR: acord explicit obligatoriu la inregistrare (SA03) */
            @NotNull(message = "Acordul GDPR este obligatoriu.")
            @AssertTrue(message = "Trebuie sa iti exprimi acordul pentru prelucrarea datelor personale.")
            Boolean gdprConsent,

            boolean wantsOrganizer,

            @Valid
            OrganizationDtos.OrganizerRequestPayload organization
    ) {
        @AssertTrue(message = "Completeaza datele organizatiei pentru a solicita cont de organizator.")
        public boolean isOrganizationProvidedWhenRequested() {
            return !wantsOrganizer || organization != null;
        }
    }

    public record LoginRequest(
            @NotBlank(message = "Email-ul este obligatoriu.") String email,
            @NotBlank(message = "Parola este obligatorie.") String password
    ) {
    }

    public record UserDto(
            Integer id,
            String name,
            String email,
            Role role,
            int xpTotal,
            int level,
            OrganizationDtos.OrganizationDto organization
    ) {
    }

    public record AuthResponse(String token, UserDto user) {
    }
}
