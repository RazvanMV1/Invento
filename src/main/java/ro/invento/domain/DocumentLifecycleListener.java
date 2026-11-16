package ro.invento.domain;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;
import java.time.Instant;

public class DocumentLifecycleListener {

    @PrePersist
    public void onPrePersist(Object entity) {
        Instant now = Instant.now();
        if (entity instanceof Delivery delivery) {
            delivery.markPersisted(now);
        } else if (entity instanceof TransferStock transfer) {
            transfer.markPersisted(now);
        } else if (entity instanceof Sale sale) {
            sale.markPersisted(now);
        }
    }

    @PreUpdate
    public void onPreUpdate(Object entity) {
        Instant now = Instant.now();
        if (entity instanceof Delivery delivery) {
            delivery.markUpdated(now);
        } else if (entity instanceof TransferStock transfer) {
            transfer.markUpdated(now);
        } else if (entity instanceof Sale sale) {
            sale.markUpdated(now);
        }
    }

    @PreRemove
    public void onPreRemove(Object entity) {
        if (entity instanceof Delivery delivery && delivery.status() != DeliveryStatus.SENT) {
            throw new IllegalStateException("Processed deliveries cannot be removed");
        }
        if (entity instanceof TransferStock transfer && transfer.status() != TransferStatus.SENT) {
            throw new IllegalStateException("Processed stock transfers cannot be removed");
        }
        if (entity instanceof Sale) {
            throw new IllegalStateException("Registered sales cannot be removed");
        }
    }
}

