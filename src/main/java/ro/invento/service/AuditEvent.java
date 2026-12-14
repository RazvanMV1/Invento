package ro.invento.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AuditEvent(
        @JsonProperty("occurredAt") Instant occurredAt,
        @JsonProperty("actorId") UUID actorId,
        @JsonProperty("action") String action,
        @JsonProperty("entityId") UUID entityId) { }
