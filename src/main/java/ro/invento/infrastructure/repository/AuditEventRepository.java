package ro.invento.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.invento.domain.AuditEventEntity;
import java.util.List;
import java.util.UUID;

public interface AuditEventRepository extends JpaRepository<AuditEventEntity, UUID> {
    List<AuditEventEntity> findAllByOrderByOccurredAtAsc();
}

