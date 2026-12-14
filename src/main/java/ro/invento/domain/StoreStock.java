package ro.invento.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "store_stocks",
        uniqueConstraints = @UniqueConstraint(columnNames = {"store_id", "product_id"})
)
@JsonRootName("storeStock")
@JsonIgnoreProperties(ignoreUnknown = true)
public class StoreStock {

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
    @JoinColumn(name = "product_id", nullable = false)
    @JsonProperty("product")
    private Product product;

    @PositiveOrZero
    @Column(nullable = false)
    @JsonProperty("quantity")
    private int quantity;

    @PositiveOrZero
    @Column(nullable = false)
    @JsonProperty("minimumQuantity")
    private int minimumQuantity;

    protected StoreStock() {
    }

    public StoreStock(Store store, Product product, int quantity, int minimumQuantity) {
        this(UUID.randomUUID(), store, product, quantity, minimumQuantity);
    }

    public StoreStock(UUID id, Store store, Product product, int quantity, int minimumQuantity) {
        this.id = id;
        this.store = store;
        this.product = product;
        this.quantity = quantity;
        this.minimumQuantity = minimumQuantity;
    }

    public StoreStock withQuantity(int newQuantity) {
        return new StoreStock(this.id, this.store, this.product, newQuantity, this.minimumQuantity);
    }

    public StoreStock withMinimumQuantity(int newMinimumQuantity) {
        return new StoreStock(this.id, this.store, this.product, this.quantity, newMinimumQuantity);
    }

    public UUID id() {
        return id;
    }

    public Store store() {
        return store;
    }

    public Product product() {
        return product;
    }

    public int quantity() {
        return quantity;
    }

    public int minimumQuantity() {
        return minimumQuantity;
    }

    public UUID getId() {
        return id;
    }

    public Store getStore() {
        return store;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getMinimumQuantity() {
        return minimumQuantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setMinimumQuantity(int minimumQuantity) {
        this.minimumQuantity = minimumQuantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StoreStock other)) return false;
        return Objects.equals(store, other.store)
                && Objects.equals(product, other.product)
                && quantity == other.quantity
                && minimumQuantity == other.minimumQuantity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(store, product, quantity, minimumQuantity);
    }
}
