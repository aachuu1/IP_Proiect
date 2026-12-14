package ro.unibuc.impactxp.service;

import org.springframework.stereotype.Service;
import ro.unibuc.impactxp.model.AuditLog;
import ro.unibuc.impactxp.repository.AuditLogRepository;

import java.time.LocalDateTime;

// salveaza in jurnal actiunile importante (cerut in raportul de proiectare)
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(Integer userId, String action, String entity, Integer entityId, String details) {
        AuditLog entry = new AuditLog();
        entry.setUserId(userId);
        entry.setAction(action);
        entry.setEntity(entity);
        entry.setEntityId(entityId);
        entry.setDetails(details);
        entry.setCreatedAt(LocalDateTime.now());
        auditLogRepository.save(entry);
    }
}
