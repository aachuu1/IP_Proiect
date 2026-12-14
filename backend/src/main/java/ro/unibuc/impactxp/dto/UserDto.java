package ro.unibuc.impactxp.dto;

import ro.unibuc.impactxp.model.Role;

public record UserDto(Integer id, String name, String email, Role role, int xpTotal, int level,
                      OrganizationDto organization) {
}
