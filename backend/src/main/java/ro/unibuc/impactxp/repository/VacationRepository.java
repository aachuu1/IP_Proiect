package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.model.Vacation;

public interface VacationRepository extends JpaRepository<Vacation, Integer> {
}
