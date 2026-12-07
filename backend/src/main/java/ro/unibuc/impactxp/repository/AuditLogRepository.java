package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.model.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
