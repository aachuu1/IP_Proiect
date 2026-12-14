package ro.unibuc.impactxp.security;

import ro.unibuc.impactxp.model.Role;

// utilizatorul logat, luat din token (nu ne bazam pe id-uri trimise de frontend)
public record AuthUser(Integer id, String email, Role role) {
}
