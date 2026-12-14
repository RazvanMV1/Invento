package ro.invento.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "delivery_lines")
@JsonRootName("deliveryLine")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeliveryLine extends DocumentLine {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_id")
    @JsonBackReference("delivery-lines")
    private Delivery delivery;

    protected DeliveryLine() {
    }

    public DeliveryLine(Product product, int quantity) {
        super(product, quantity);
    }

    void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }

    public Delivery getDelivery() {
        return delivery;
    }
}
