package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.domain.AuditEntry;

public interface AuditRepository extends JpaRepository<AuditEntry, Long> {
}
