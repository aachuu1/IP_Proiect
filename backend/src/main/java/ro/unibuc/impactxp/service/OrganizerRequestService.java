package ro.unibuc.impactxp.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.dto.OrganizationDto;
import ro.unibuc.impactxp.dto.OrganizerRequest;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.model.Organization;
import ro.unibuc.impactxp.model.OrganizationStatus;
import ro.unibuc.impactxp.model.Role;
import ro.unibuc.impactxp.model.User;
import ro.unibuc.impactxp.repository.OrganizationRepository;
import ro.unibuc.impactxp.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// cererile de cont de organizator: trimitere de catre voluntar, aprobare/respingere/revocare de catre admin
@Service
public class OrganizerRequestService {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public OrganizerRequestService(OrganizationRepository organizationRepository, UserRepository userRepository,
                                   AuditService auditService, NotificationService notificationService) {
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    // cerere noua sau retrimitere dupa ce a fost respinsa
    @Transactional
    public OrganizationDto submit(User user, OrganizerRequest request) {
        if (user.getRole() == Role.ADMIN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Administratorul nu poate cere cont de organizator.");
        }
        Organization org = organizationRepository.findByUserId(user.getId()).orElse(null);
        if (org == null) {
            org = new Organization();
            org.setUser(user);
        } else if (org.getStatus() == OrganizationStatus.IN_ASTEPTARE) {
            throw new ApiException(HttpStatus.CONFLICT, "Ai deja o cerere in asteptare.");
        } else if (org.getStatus() == OrganizationStatus.APROBATA) {
            throw new ApiException(HttpStatus.CONFLICT, "Contul tau de organizator este deja aprobat.");
        }

        org.setName(request.name().trim());
        org.setDescription(request.description());
        org.setMembershipProof(request.membershipProof().trim());
        org.setStatus(OrganizationStatus.IN_ASTEPTARE);
        org.setRequestedAt(LocalDateTime.now());
        organizationRepository.save(org);

        auditService.log(user.getId(), "CERERE_ORGANIZATOR", "ORGANIZATIE", org.getId(), org.getName());
        return OrganizationDto.from(org);
    }

    @Transactional
    public OrganizationDto submit(Integer userId, OrganizerRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Utilizatorul nu exista."));
        return submit(user, request);
    }

    public List<OrganizationDto> getRequests(OrganizationStatus status) {
        List<Organization> orgs;
        if (status == null) {
            orgs = organizationRepository.findAllByOrderByRequestedAtDesc();
        } else {
            orgs = organizationRepository.findByStatusOrderByRequestedAtAsc(status);
        }
        List<OrganizationDto> result = new ArrayList<>();
        for (Organization org : orgs) {
            result.add(OrganizationDto.from(org));
        }
        return result;
    }

    @Transactional
    public OrganizationDto approve(Integer adminId, Integer orgId) {
        Organization org = findOrganization(orgId);
        if (org.getStatus() != OrganizationStatus.IN_ASTEPTARE) {
            throw new ApiException(HttpStatus.CONFLICT, "Doar cererile in asteptare pot fi aprobate.");
        }
        org.setStatus(OrganizationStatus.APROBATA);
        org.getUser().setRole(Role.ORGANIZATOR);

        auditService.log(adminId, "APROBARE_ORGANIZATOR", "ORGANIZATIE", org.getId(), org.getName());
        notificationService.send(org.getUser(), "CONT_ORGANIZATOR", "Cont de organizator aprobat",
                "Cererea pentru " + org.getName() + " a fost aprobata. Poti publica activitati.");
        return OrganizationDto.from(org);
    }

    @Transactional
    public OrganizationDto reject(Integer adminId, Integer orgId) {
        Organization org = findOrganization(orgId);
        if (org.getStatus() != OrganizationStatus.IN_ASTEPTARE) {
            throw new ApiException(HttpStatus.CONFLICT, "Doar cererile in asteptare pot fi respinse.");
        }
        org.setStatus(OrganizationStatus.RESPINSA);

        auditService.log(adminId, "RESPINGERE_ORGANIZATOR", "ORGANIZATIE", org.getId(), org.getName());
        notificationService.send(org.getUser(), "CONT_ORGANIZATOR", "Cerere de organizator respinsa",
                "Cererea pentru " + org.getName() + " a fost respinsa. O poti corecta si retrimite din profil.");
        return OrganizationDto.from(org);
    }

    @Transactional
    public OrganizationDto revoke(Integer adminId, Integer orgId) {
        Organization org = findOrganization(orgId);
        if (org.getStatus() != OrganizationStatus.APROBATA) {
            throw new ApiException(HttpStatus.CONFLICT, "Doar un cont de organizator aprobat poate fi revocat.");
        }
        org.setStatus(OrganizationStatus.REVOCATA);
        org.getUser().setRole(Role.VOLUNTAR);

        auditService.log(adminId, "REVOCARE_ORGANIZATOR", "ORGANIZATIE", org.getId(), org.getName());
        notificationService.send(org.getUser(), "CONT_ORGANIZATOR", "Rol de organizator revocat",
                "Rolul de organizator pentru " + org.getName() + " a fost revocat.");
        return OrganizationDto.from(org);
    }

    private Organization findOrganization(Integer id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cererea nu exista."));
    }
}
