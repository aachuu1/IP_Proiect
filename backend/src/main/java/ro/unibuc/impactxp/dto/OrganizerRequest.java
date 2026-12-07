package ro.unibuc.impactxp.dto;

import jakarta.validation.constraints.NotBlank;

// datele trimise cand cineva cere cont de organizator
public record OrganizerRequest(
        @NotBlank(message = "Numele organizatiei este obligatoriu.")
        String name,

        String description,

        @NotBlank(message = "Descrie dovada apartenentei la organizatie.")
        String membershipProof
) {
}
