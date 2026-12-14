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
@Table(name = "sales")
@EntityListeners(DocumentLifecycleListener.class)
@JsonRootName("sale")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Sale {

    @Id
    @NotNull
    @JsonProperty("id")
    private UUID id;

    @NotNull
    @Valid
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "store_id", nullable = false)
    @JsonProperty("store")
    private Store store;

    @NotNull
    @Valid
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "cashier_id", nullable = false)
    @JsonProperty("cashier")
    private User cashier;

    @NotEmpty
    @OneToMany(mappedBy = "sale", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("sale-lines")
    @JsonProperty("lines")
    private List<@NotNull @Valid SaleLine> lines = new ArrayList<>();

    @NotNull
    @Column(nullable = false)
    @JsonProperty("createdAt")
    private Instant createdAt;

    @JsonProperty("updatedAt")
    private Instant updatedAt;

    protected Sale() {
    }

    public Sale(UUID id, Store store, User cashier, List<SaleLine> lines, Instant createdAt) {
        this.id = id;
        this.store = store;
        this.cashier = cashier;
        setLines(lines);
        this.createdAt = createdAt;
    }

    protected void setLines(List<SaleLine> lines) {
        this.lines = new ArrayList<>();
        if (lines != null) {
            for (SaleLine line : lines) {
                if (line != null) {
                    line.setSale(this);
                }
                this.lines.add(line);
            }
        }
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
    @AssertTrue(message = "Cashier must belong to the sale store")
    public boolean isCashierValid() {
        return cashier == null || store == null || (cashier.role() == Role.CASHIER
                && Objects.equals(store.id(), cashier.storeId()));
    }

    @JsonIgnore
    @AssertTrue(message = "A product may appear only once in a sale")
    public boolean isProductListUnique() {
        if (lines == null) return true;
        var ids = lines.stream().filter(Objects::nonNull)
                .filter(l -> l.product() != null)
                .map(l -> l.product().id()).toList();
        return ids.stream().distinct().count() == ids.size();
    }

    public UUID id() { return id; }
    public Store store() { return store; }
    public User cashier() { return cashier; }
    public List<SaleLine> lines() { return Collections.unmodifiableList(lines); }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }

    public UUID getId() { return id; }
    public Store getStore() { return store; }
    public User getCashier() { return cashier; }
    public List<SaleLine> getLines() { return Collections.unmodifiableList(lines); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sale other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
