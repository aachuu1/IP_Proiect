package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.domain.Organization;
import ro.unibuc.impactxp.domain.OrganizationStatus;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Integer> {
    Optional<Organization> findByUserId(Integer userId);

    @EntityGraph(attributePaths = "user")
    List<Organization> findByStatusOrderByRequestedAtAsc(OrganizationStatus status);

    @EntityGraph(attributePaths = "user")
    List<Organization> findAllByOrderByRequestedAtDesc();
}
