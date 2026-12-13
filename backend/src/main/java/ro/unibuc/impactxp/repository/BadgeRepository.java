package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.model.Badge;

import java.util.List;

public interface BadgeRepository extends JpaRepository<Badge, Integer> {

    List<Badge> findAllByOrderByIdAsc();
}
