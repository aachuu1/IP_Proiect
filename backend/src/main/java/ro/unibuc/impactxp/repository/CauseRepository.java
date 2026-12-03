package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.domain.Cause;

import java.util.Optional;

public interface CauseRepository extends JpaRepository<Cause, Integer> {
    Optional<Cause> findByNameIgnoreCase(String name);
}
