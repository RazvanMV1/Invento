package ro.invento.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "sale_lines")
@JsonRootName("saleLine")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SaleLine extends DocumentLine {

    @NotNull
    @Valid
    @Convert(converter = MoneyConverter.class)
    @Column(precision = 12, scale = 2, nullable = false)
    @JsonProperty("unitPrice")
    private Money unitPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id")
    @JsonBackReference("sale-lines")
    private Sale sale;

    protected SaleLine() {
    }

    public SaleLine(Product product, int quantity, Money unitPrice) {
        super(product, quantity);
        this.unitPrice = unitPrice;
    }

    public Money unitPrice() {
        return unitPrice;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    void setSale(Sale sale) {
        this.sale = sale;
    }

    public Sale getSale() {
        return sale;
    }
}
