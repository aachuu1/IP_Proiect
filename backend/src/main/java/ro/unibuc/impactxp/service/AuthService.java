package ro.unibuc.impactxp.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.dto.*;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.model.Organization;
import ro.unibuc.impactxp.model.Role;
import ro.unibuc.impactxp.model.User;
import ro.unibuc.impactxp.repository.OrganizationRepository;
import ro.unibuc.impactxp.repository.UserRepository;
import ro.unibuc.impactxp.security.JwtService;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizerRequestService organizerRequestService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository, OrganizationRepository organizationRepository,
                       OrganizerRequestService organizerRequestService, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuditService auditService) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.organizerRequestService = organizerRequestService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    // orice cont nou e de voluntar; daca a cerut si cont de organizator se creeaza si cererea
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Exista deja un cont cu acest email.");
        }
        if (request.wantsOrganizer() && request.organization() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Completeaza datele organizatiei.");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.VOLUNTAR);
        user.setGdprConsent(true);
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);
        auditService.log(user.getId(), "INREGISTRARE", "UTILIZATOR", user.getId(), "acord GDPR");

        if (request.wantsOrganizer()) {
            organizerRequestService.submit(user, request.organization());
        }
        return new AuthResponse(jwtService.generateToken(user), toDto(user));
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email().trim()).orElse(null);
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Email sau parola incorecta.");
        }
        if (!user.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Contul este dezactivat.");
        }
        return new AuthResponse(jwtService.generateToken(user), toDto(user));
    }

    public UserDto getCurrentUser(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Utilizatorul nu exista."));
        return toDto(user);
    }

    private UserDto toDto(User user) {
        Organization org = organizationRepository.findByUserId(user.getId()).orElse(null);
        OrganizationDto orgDto = org == null ? null : OrganizationDto.from(org);
        return new UserDto(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getXpTotal(), user.getLevel(), orgDto);
    }
}
