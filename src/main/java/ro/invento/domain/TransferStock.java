package ro.invento.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "transfer_stocks")
@EntityListeners(DocumentLifecycleListener.class)
@JsonRootName("transferStock")
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransferStock {

    @Id
    @NotNull
    @JsonProperty("id")
    private UUID id;

    @NotNull
    @Valid
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "source_store_id", nullable = false)
    @JsonProperty("sourceStore")
    private Store sourceStore;

    @NotNull
    @Valid
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "destination_store_id", nullable = false)
    @JsonProperty("destinationStore")
    private Store destinationStore;

    @NotNull
    @Valid
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "requested_by_id", nullable = false)
    @JsonProperty("requestedBy")
    private User requestedBy;

    @NotEmpty
    @OneToMany(mappedBy = "transferStock", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("transfer-lines")
    @JsonProperty("lines")
    private List<@NotNull @Valid TransferLine> lines = new ArrayList<>();

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @JsonProperty("status")
    private TransferStatus status;

    @NotNull
    @Column(nullable = false)
    @JsonProperty("createdAt")
    private Instant createdAt;

    @JsonProperty("updatedAt")
    private Instant updatedAt;

    @JsonProperty("processedAt")
    private Instant processedAt;

    @Valid
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "processed_by_id")
    @JsonProperty("processedBy")
    private User processedBy;

    @JsonProperty("rejectionReason")
    private String rejectionReason;

    protected TransferStock() {
    }

    public TransferStock(UUID id, Store sourceStore, Store destinationStore, User requestedBy,
                         List<TransferLine> lines, TransferStatus status, Instant createdAt,
                         Instant processedAt, User processedBy, String rejectionReason) {
        this.id = id;
        this.sourceStore = sourceStore;
        this.destinationStore = destinationStore;
        this.requestedBy = requestedBy;
        setLines(lines);
        this.status = status;
        this.createdAt = createdAt;
        this.processedAt = processedAt;
        this.processedBy = processedBy;
        this.rejectionReason = rejectionReason;
    }

    protected void setLines(List<TransferLine> lines) {
        this.lines = new ArrayList<>();
        if (lines != null) {
            for (TransferLine line : lines) {
                if (line != null) {
                    line.setTransferStock(this);
                }
                this.lines.add(line);
            }
        }
    }

    public void process(User manager, TransferStatus newStatus, Instant processedAt, String reason) {
        this.status = newStatus;
        this.processedBy = manager;
        this.processedAt = processedAt;
        this.rejectionReason = reason;
    }

    void markPersisted(Instant now) {
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
    }

    void markUpdated(Instant now) {
        this.updatedAt = now;
    }

    @JsonIgnore
    @AssertTrue(message = "Source and destination stores must be different")
    public boolean isStoresDistinct() {
        return sourceStore == null || destinationStore == null
                || !Objects.equals(sourceStore.id(), destinationStore.id());
    }

    @JsonIgnore
    @AssertTrue(message = "Transfer must be initiated by an administrator or source store manager")
    public boolean isRequesterValid() {
        if (requestedBy == null) return true;
        if (requestedBy.role() == Role.ADMINISTRATOR) return true;
        return requestedBy.role() == Role.MANAGER && sourceStore != null
                && Objects.equals(sourceStore.id(), requestedBy.storeId());
    }

    @JsonIgnore
    @AssertTrue(message = "A product may appear only once in a transfer")
    public boolean isProductListUnique() {
        if (lines == null) return true;
        var ids = lines.stream().filter(Objects::nonNull)
                .filter(l -> l.product() != null)
                .map(l -> l.product().id()).toList();
        return ids.stream().distinct().count() == ids.size();
    }

    @JsonIgnore
    @AssertTrue(message = "Transfer processing data must match its status and destination")
    public boolean isProcessingConsistent() {
        if (status == null) return true;
        if (status == TransferStatus.SENT) {
            return processedAt == null && processedBy == null && rejectionReason == null;
        }
        boolean validManager = processedBy != null && processedBy.role() == Role.MANAGER
                && destinationStore != null && Objects.equals(destinationStore.id(), processedBy.storeId());
        boolean validTime = processedAt != null && createdAt != null && !processedAt.isBefore(createdAt);
        boolean validReason = status == TransferStatus.REJECTED
                ? rejectionReason != null && !rejectionReason.isBlank() : rejectionReason == null;
        return validManager && validTime && validReason;
    }

    public UUID id() { return id; }
    public Store sourceStore() { return sourceStore; }
    public Store destinationStore() { return destinationStore; }
    public User requestedBy() { return requestedBy; }
    public List<TransferLine> lines() { return Collections.unmodifiableList(lines); }
    public TransferStatus status() { return status; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
    public Instant processedAt() { return processedAt; }
    public User processedBy() { return processedBy; }
    public String rejectionReason() { return rejectionReason; }

    public UUID getId() { return id; }
    public Store getSourceStore() { return sourceStore; }
    public Store getDestinationStore() { return destinationStore; }
    public User getRequestedBy() { return requestedBy; }
    public List<TransferLine> getLines() { return Collections.unmodifiableList(lines); }
    public TransferStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getProcessedAt() { return processedAt; }
    public User getProcessedBy() { return processedBy; }
    public String getRejectionReason() { return rejectionReason; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TransferStock other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

