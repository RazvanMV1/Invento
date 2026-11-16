package ro.invento.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_events")
public class AuditEventEntity {

    @Id
    @NotNull
    private UUID id;

    @NotNull
    @Column(nullable = false)
    private Instant occurredAt;

    @NotNull
    @Column(nullable = false)
    private UUID actorId;

    @NotBlank
    @Column(nullable = false)
    private String action;

    @NotNull
    @Column(nullable = false)
    private UUID entityId;

    protected AuditEventEntity() {
    }

    public AuditEventEntity(UUID id, Instant occurredAt, UUID actorId, String action, UUID entityId) {
        this.id = id;
        this.occurredAt = occurredAt;
        this.actorId = actorId;
        this.action = action;
        this.entityId = entityId;
    }

    public UUID getId() { return id; }
    public Instant getOccurredAt() { return occurredAt; }
    public UUID getActorId() { return actorId; }
    public String getAction() { return action; }
    public UUID getEntityId() { return entityId; }
}

