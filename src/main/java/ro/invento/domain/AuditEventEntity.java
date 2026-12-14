package ro.invento.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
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
@JsonRootName("auditEvent")
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuditEventEntity {

    @Id
    @NotNull
    @JsonProperty("id")
    private UUID id;

    @NotNull
    @Column(nullable = false)
    @JsonProperty("occurredAt")
    private Instant occurredAt;

    @NotNull
    @Column(nullable = false)
    @JsonProperty("actorId")
    private UUID actorId;

    @NotBlank
    @Column(nullable = false)
    @JsonProperty("action")
    private String action;

    @NotNull
    @Column(nullable = false)
    @JsonProperty("entityId")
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

