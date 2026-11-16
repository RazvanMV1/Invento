package ro.invento.factory;

import org.springframework.stereotype.Component;
import ro.invento.domain.Store;
import ro.invento.domain.TransferLine;
import ro.invento.domain.TransferStatus;
import ro.invento.domain.TransferStock;
import ro.invento.domain.User;
import ro.invento.service.ValidationService;
import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Component
public final class DefaultTransferStockFactory implements TransferStockFactory {
    private final ValidationService validation;
    private final Clock clock;

    public DefaultTransferStockFactory(ValidationService validation, Clock clock) {
        this.validation = validation;
        this.clock = clock;
    }

    @Override
    public TransferStock create(User requestedBy, Store sourceStore, Store destinationStore, List<TransferLine> lines) {
        return validation.validate(new TransferStock(UUID.randomUUID(), sourceStore, destinationStore, requestedBy,
                lines, TransferStatus.SENT, clock.instant(), null, null, null));
    }
}

