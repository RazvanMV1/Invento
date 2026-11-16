package ro.invento.factory;

import org.springframework.stereotype.Component;
import ro.invento.domain.Delivery;
import ro.invento.domain.DeliveryLine;
import ro.invento.domain.DeliveryStatus;
import ro.invento.domain.Distributor;
import ro.invento.domain.Store;
import ro.invento.service.ValidationService;
import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Component
public final class DefaultDeliveryFactory implements DeliveryFactory {
    private final ValidationService validation;
    private final Clock clock;

    public DefaultDeliveryFactory(ValidationService validation, Clock clock) {
        this.validation = validation;
        this.clock = clock;
    }

    @Override
    public Delivery create(Distributor distributor, Store store, List<DeliveryLine> lines) {
        return validation.validate(new Delivery(UUID.randomUUID(), distributor, store, lines,
                DeliveryStatus.SENT, clock.instant(), null, null, null));
    }
}
