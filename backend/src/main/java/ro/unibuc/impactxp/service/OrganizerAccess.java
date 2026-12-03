package ro.unibuc.impactxp.service;

import org.springframework.stereotype.Component;
import ro.unibuc.impactxp.domain.Activity;
import ro.unibuc.impactxp.domain.Organization;
import ro.unibuc.impactxp.domain.OrganizationStatus;
import ro.unibuc.impactxp.domain.Role;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.repository.ActivityRepository;
import ro.unibuc.impactxp.repository.OrganizationRepository;
import ro.unibuc.impactxp.security.AuthUser;

/**
 * Autorizare pe server dupa rol SI dupa apartenenta resursei (SA36, SP03):
 * un organizator poate modifica doar activitatile organizatiei sale aprobate.
 */
@Component
public class OrganizerAccess {

    private final OrganizationRepository organizationRepository;
    private final ActivityRepository activityRepository;

    public OrganizerAccess(OrganizationRepository organizationRepository, ActivityRepository activityRepository) {
        this.organizationRepository = organizationRepository;
        this.activityRepository = activityRepository;
    }

    public Organization requireApprovedOrganization(AuthUser auth) {
        if (auth.role() != Role.ORGANIZATOR) {
            throw ApiException.forbidden("Doar organizatorii aprobati pot efectua aceasta actiune.");
        }
        Organization org = organizationRepository.findByUserId(auth.id())
                .orElseThrow(() -> ApiException.forbidden("Nu ai o organizatie asociata contului."));
        if (org.getStatus() != OrganizationStatus.APROBATA) {
            throw ApiException.forbidden("Organizatia ta nu este aprobata.");
        }
        return org;
    }

    public Activity requireOwnActivity(AuthUser auth, Integer activityId) {
        Organization org = requireApprovedOrganization(auth);
        Activity activity = activityRepository.findDetailedById(activityId)
                .orElseThrow(() -> ApiException.notFound("Activitatea"));
        if (!activity.getOrganization().getId().equals(org.getId())) {
            throw ApiException.forbidden("Activitatea nu apartine organizatiei tale.");
        }
        return activity;
    }
}
