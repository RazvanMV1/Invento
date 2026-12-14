package ro.invento.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "products")
@JsonRootName("product")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Product {

    @Id
    @NotNull
    @JsonProperty("id")
    private UUID id;

    @NotBlank
    @Column(nullable = false, unique = true)
    @JsonProperty("sku")
    private String sku;

    @NotBlank
    @Column(nullable = false)
    @JsonProperty("name")
    private String name;

    @NotNull
    @Valid
    @Convert(converter = MoneyConverter.class)
    @Column(precision = 12, scale = 2, nullable = false)
    @JsonProperty("price")
    private Money price;

    protected Product() {
    }

    public Product(UUID id, String sku, String name, Money price) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.price = price;
    }

    @JsonIgnore
    @AssertTrue(message = "Product price must be positive")
    public boolean isPricePositive() {
        return price == null || price.amount() == null || price.amount().signum() > 0;
    }

    public UUID id() {
        return id;
    }

    public String sku() {
        return sku;
    }

    public String name() {
        return name;
    }

    public Money price() {
        return price;
    }

    public UUID getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public Money getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
