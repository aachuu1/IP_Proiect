package ro.unibuc.impactxp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.domain.Organization;
import ro.unibuc.impactxp.domain.OrganizationStatus;
import ro.unibuc.impactxp.domain.Role;
import ro.unibuc.impactxp.domain.User;
import ro.unibuc.impactxp.dto.OrganizationDtos.OrganizationDto;
import ro.unibuc.impactxp.dto.OrganizationDtos.OrganizerRequestPayload;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.repository.OrganizationRepository;
import ro.unibuc.impactxp.repository.UserRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Fluxul contului de organizator (diagrama de stari 8.3, SP04):
 * Voluntar -> Cerere in asteptare -> (aprobare) Cont organizator | (respingere) Cerere respinsa -> retrimitere;
 * Cont organizator -> (revocare) Voluntar.
 */
@Service
public class OrganizerRequestService {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final Clock clock;

    public OrganizerRequestService(OrganizationRepository organizationRepository, UserRepository userRepository,
                                   AuditService auditService, NotificationService notificationService, Clock clock) {
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
        this.clock = clock;
    }

    /** Trimite o cerere noua sau retrimite una respinsa/revocata. */
    @Transactional
    public OrganizationDto submit(User user, OrganizerRequestPayload payload) {
        if (user.getRole() == Role.ADMIN) {
            throw ApiException.badRequest("INVALID_ROLE", "Administratorul nu poate solicita cont de organizator.");
        }
        Organization org = organizationRepository.findByUserId(user.getId()).orElse(null);
        if (org != null) {
            if (org.getStatus() == OrganizationStatus.IN_ASTEPTARE) {
                throw ApiException.conflict("REQUEST_PENDING", "Ai deja o cerere in asteptare.");
            }
            if (org.getStatus() == OrganizationStatus.APROBATA) {
                throw ApiException.conflict("ALREADY_ORGANIZER", "Contul tau de organizator este deja aprobat.");
            }
        } else {
            org = new Organization();
            org.setUser(user);
        }
        boolean resubmit = org.getId() != null;
        org.setName(payload.name().trim());
        org.setDescription(payload.description());
        org.setMembershipProof(payload.membershipProof().trim());
        org.setStatus(OrganizationStatus.IN_ASTEPTARE);
        org.setRequestedAt(LocalDateTime.now(clock));
        organizationRepository.save(org);
        auditService.log(user.getId(), resubmit ? "RETRIMITERE_CERERE_ORGANIZATOR" : "CERERE_ORGANIZATOR",
                "ORGANIZATIE", org.getId(), org.getName());
        return OrganizationDto.from(org);
    }

    @Transactional
    public OrganizationDto submit(Integer userId, OrganizerRequestPayload payload) {
        User user = userRepository.findById(userId).orElseThrow(() -> ApiException.notFound("Utilizatorul"));
        return submit(user, payload);
    }

    @Transactional(readOnly = true)
    public List<OrganizationDto> list(OrganizationStatus status) {
        List<Organization> orgs = status == null
                ? organizationRepository.findAllByOrderByRequestedAtDesc()
                : organizationRepository.findByStatusOrderByRequestedAtAsc(status);
        return orgs.stream().map(OrganizationDto::from).toList();
    }

    @Transactional
    public OrganizationDto approve(Integer adminId, Integer organizationId) {
        Organization org = load(organizationId);
        requireStatus(org, OrganizationStatus.IN_ASTEPTARE, "Doar cererile in asteptare pot fi aprobate.");
        org.setStatus(OrganizationStatus.APROBATA);
        org.getUser().setRole(Role.ORGANIZATOR);
        auditService.log(adminId, "APROBARE_ORGANIZATOR", "ORGANIZATIE", org.getId(), org.getName());
        notificationService.notify(org.getUser(), "CONT_ORGANIZATOR", "Cont de organizator aprobat",
                "Cererea pentru " + org.getName() + " a fost aprobata. Poti publica activitati.");
        return OrganizationDto.from(org);
    }

    @Transactional
    public OrganizationDto reject(Integer adminId, Integer organizationId) {
        Organization org = load(organizationId);
        requireStatus(org, OrganizationStatus.IN_ASTEPTARE, "Doar cererile in asteptare pot fi respinse.");
        org.setStatus(OrganizationStatus.RESPINSA);
        auditService.log(adminId, "RESPINGERE_ORGANIZATOR", "ORGANIZATIE", org.getId(), org.getName());
        notificationService.notify(org.getUser(), "CONT_ORGANIZATOR", "Cerere de organizator respinsa",
                "Cererea pentru " + org.getName() + " a fost respinsa. O poti corecta si retrimite din profil.");
        return OrganizationDto.from(org);
    }

    @Transactional
    public OrganizationDto revoke(Integer adminId, Integer organizationId) {
        Organization org = load(organizationId);
        requireStatus(org, OrganizationStatus.APROBATA, "Doar un cont de organizator aprobat poate fi revocat.");
        org.setStatus(OrganizationStatus.REVOCATA);
        org.getUser().setRole(Role.VOLUNTAR);
        auditService.log(adminId, "REVOCARE_ORGANIZATOR", "ORGANIZATIE", org.getId(), org.getName());
        notificationService.notify(org.getUser(), "CONT_ORGANIZATOR", "Rol de organizator revocat",
                "Rolul de organizator pentru " + org.getName() + " a fost revocat.");
        return OrganizationDto.from(org);
    }

    private Organization load(Integer id) {
        return organizationRepository.findById(id).orElseThrow(() -> ApiException.notFound("Cererea"));
    }

    private static void requireStatus(Organization org, OrganizationStatus expected, String message) {
        if (org.getStatus() != expected) {
            throw ApiException.conflict("INVALID_STATE", message);
        }
    }
}
