package ro.unibuc.impactxp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ro.unibuc.impactxp.domain.Organization;
import ro.unibuc.impactxp.domain.OrganizationStatus;

import java.time.LocalDateTime;

public final class OrganizationDtos {

    private OrganizationDtos() {
    }

    /**
     * Raport proiectare 3.3: aprobare simplificata, fara documente legale de ONG,
     * doar validarea apartenentei la organizatia studenteasca.
     */
    public record OrganizerRequestPayload(
            @NotBlank(message = "Numele organizatiei este obligatoriu.")
            @Size(max = 150)
            String name,

            @Size(max = 2000)
            String description,

            @NotBlank(message = "Descrie dovada apartenentei la organizatie (ex: rol, link, email institutional).")
            @Size(max = 2000)
            String membershipProof
    ) {
    }

    public record OrganizationDto(
            Integer id,
            String name,
            String description,
            String membershipProof,
            OrganizationStatus status,
            LocalDateTime requestedAt,
            Integer userId,
            String userName,
            String userEmail
    ) {
        public static OrganizationDto from(Organization o) {
            return new OrganizationDto(o.getId(), o.getName(), o.getDescription(), o.getMembershipProof(),
                    o.getStatus(), o.getRequestedAt(), o.getUser().getId(), o.getUser().getName(),
                    o.getUser().getEmail());
        }
    }
}
