package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.model.Organization;
import ro.unibuc.impactxp.model.OrganizationStatus;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Integer> {

    Optional<Organization> findByUserId(Integer userId);

    List<Organization> findByStatusOrderByRequestedAtAsc(OrganizationStatus status);

    List<Organization> findAllByOrderByRequestedAtDesc();
}
