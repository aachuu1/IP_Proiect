package ro.unibuc.impactxp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.domain.AuditEntry;
import ro.unibuc.impactxp.repository.AuditRepository;

import java.time.Clock;
import java.time.LocalDateTime;

/** Raport proiectare 3.1.6: "Toate actiunile sunt logate cu timestamp pentru audit." */
@Service
public class AuditService {

    private final AuditRepository repository;
    private final Clock clock;

    public AuditService(AuditRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void log(Integer userId, String action, String entity, Integer entityId, String details) {
        AuditEntry entry = new AuditEntry();
        entry.setUserId(userId);
        entry.setAction(action);
        entry.setEntity(entity);
        entry.setEntityId(entityId);
        entry.setDetails(details);
        entry.setCreatedAt(LocalDateTime.now(clock));
        repository.save(entry);
    }
}
