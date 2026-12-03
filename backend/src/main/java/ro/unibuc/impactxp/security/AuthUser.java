package ro.unibuc.impactxp.security;

import ro.unibuc.impactxp.domain.Role;

/**
 * Identitatea utilizatorului autentificat, extrasa din JWT.
 * Serverul foloseste DOAR aceasta identitate, nu un user_id trimis de client (SP03).
 */
public record AuthUser(Integer id, String email, Role role) {
}
