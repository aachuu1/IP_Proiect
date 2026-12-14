package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.model.Cause;

import java.util.Optional;

public interface CauseRepository extends JpaRepository<Cause, Integer> {

    Optional<Cause> findByName(String name);
}
