package ro.invento.domain;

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
@Table(name = "deliveries")
@EntityListeners(DocumentLifecycleListener.class)
public class Delivery {

    @Id
    @NotNull
    private UUID id;

    @NotNull
    @Valid
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "distributor_id", nullable = false)
    private Distributor distributor;

    @NotNull
    @Valid
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @NotEmpty
    @OneToMany(mappedBy = "delivery", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<@NotNull @Valid DeliveryLine> lines = new ArrayList<>();

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    @NotNull
    @Column(nullable = false)
    private Instant createdAt;

    private Instant updatedAt;

    private Instant processedAt;

    @Valid
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "processed_by_id")
    private User processedBy;

    private String rejectionReason;

    protected Delivery() {
    }

    public Delivery(UUID id, Distributor distributor, Store store, List<DeliveryLine> lines,
                    DeliveryStatus status, Instant createdAt, Instant processedAt,
                    User processedBy, String rejectionReason) {
        this.id = id;
        this.distributor = distributor;
        this.store = store;
        this.lines = new ArrayList<>();
        if (lines != null) {
            for (DeliveryLine line : lines) {
                if (line != null) {
                    line.setDelivery(this);
                }
                this.lines.add(line);
            }
        }
        this.status = status;
        this.createdAt = createdAt;
        this.processedAt = processedAt;
        this.processedBy = processedBy;
        this.rejectionReason = rejectionReason;
    }

    public void process(User manager, DeliveryStatus newStatus, Instant processedAt, String reason) {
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

    @AssertTrue(message = "A product may appear only once in a delivery")
    public boolean isProductListUnique() {
        if (lines == null) return true;
        var ids = lines.stream().filter(Objects::nonNull)
                .filter(l -> l.product() != null)
                .map(l -> l.product().id()).toList();
        return ids.stream().distinct().count() == ids.size();
    }

    @AssertTrue(message = "Delivery processing data must match its status and destination")
    public boolean isProcessingConsistent() {
        if (status == null) return true;
        if (status == DeliveryStatus.SENT) {
            return processedAt == null && processedBy == null && rejectionReason == null;
        }
        boolean validManager = processedBy != null && processedBy.role() == Role.MANAGER
                && store != null && Objects.equals(store.id(), processedBy.storeId());
        boolean validTime = processedAt != null && createdAt != null && !processedAt.isBefore(createdAt);
        boolean validReason = status == DeliveryStatus.REJECTED
                ? rejectionReason != null && !rejectionReason.isBlank() : rejectionReason == null;
        return validManager && validTime && validReason;
    }

    public UUID id() { return id; }
    public Distributor distributor() { return distributor; }
    public Store store() { return store; }
    public List<DeliveryLine> lines() { return Collections.unmodifiableList(lines); }
    public DeliveryStatus status() { return status; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
    public Instant processedAt() { return processedAt; }
    public User processedBy() { return processedBy; }
    public String rejectionReason() { return rejectionReason; }

    public UUID getId() { return id; }
    public Distributor getDistributor() { return distributor; }
    public Store getStore() { return store; }
    public List<DeliveryLine> getLines() { return Collections.unmodifiableList(lines); }
    public DeliveryStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getProcessedAt() { return processedAt; }
    public User getProcessedBy() { return processedBy; }
    public String getRejectionReason() { return rejectionReason; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Delivery other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
