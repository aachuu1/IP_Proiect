package ro.unibuc.impactxp.dto;

import ro.unibuc.impactxp.model.Organization;
import ro.unibuc.impactxp.model.OrganizationStatus;

import java.time.LocalDateTime;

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
                o.getStatus(), o.getRequestedAt(), o.getUser().getId(), o.getUser().getName(), o.getUser().getEmail());
    }
}
