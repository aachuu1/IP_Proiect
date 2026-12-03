package ro.unibuc.impactxp.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.domain.Role;
import ro.unibuc.impactxp.domain.User;
import ro.unibuc.impactxp.dto.AuthDtos.*;
import ro.unibuc.impactxp.dto.OrganizationDtos.OrganizationDto;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.repository.OrganizationRepository;
import ro.unibuc.impactxp.repository.UserRepository;
import ro.unibuc.impactxp.security.JwtService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizerRequestService organizerRequestService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;
    private final Clock clock;

    public AuthService(UserRepository userRepository, OrganizationRepository organizationRepository,
                       OrganizerRequestService organizerRequestService, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuditService auditService, Clock clock) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.organizerRequestService = organizerRequestService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
        this.clock = clock;
    }

    /** La inregistrare utilizatorul primeste cont de voluntar (diagrama de stari 8.3). */
    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("EMAIL_TAKEN", "Exista deja un cont cu acest email.");
        }
        User user = new User();
        user.setName(req.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(Role.VOLUNTAR);
        user.setGdprConsent(true);
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now(clock));
        userRepository.save(user);
        auditService.log(user.getId(), "INREGISTRARE", "UTILIZATOR", user.getId(), "acord GDPR exprimat");

        if (req.wantsOrganizer()) {
            organizerRequestService.submit(user, req.organization());
        }
        return new AuthResponse(jwtService.generate(user), toDto(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new BadCredentialsException("bad credentials"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("bad credentials");
        }
        if (!user.isActive()) {
            throw new DisabledException("disabled");
        }
        return new AuthResponse(jwtService.generate(user), toDto(user));
    }

    @Transactional(readOnly = true)
    public UserDto me(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> ApiException.notFound("Utilizatorul"));
        return toDto(user);
    }

    UserDto toDto(User user) {
        OrganizationDto org = organizationRepository.findByUserId(user.getId())
                .map(OrganizationDto::from)
                .orElse(null);
        return new UserDto(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getXpTotal(), user.getLevel(), org);
    }
}
