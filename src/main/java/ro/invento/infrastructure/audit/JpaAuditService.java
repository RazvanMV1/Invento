package ro.invento.infrastructure.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.invento.domain.AuditEventEntity;
import ro.invento.infrastructure.repository.AuditEventRepository;
import ro.invento.service.AuditEvent;
import ro.invento.service.AuditService;
import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class JpaAuditService implements AuditService {

    private final AuditEventRepository repository;
    private final Clock clock;

    public JpaAuditService(AuditEventRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void record(UUID actorId, String action, UUID entityId) {
        repository.save(new AuditEventEntity(UUID.randomUUID(), clock.instant(), actorId, action, entityId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditEvent> events() {
        return repository.findAllByOrderByOccurredAtAsc().stream()
                .map(e -> new AuditEvent(e.getOccurredAt(), e.getActorId(), e.getAction(), e.getEntityId()))
                .toList();
    }
}

