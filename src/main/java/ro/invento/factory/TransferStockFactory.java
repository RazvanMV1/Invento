package ro.invento.factory;

import ro.invento.domain.Store;
import ro.invento.domain.TransferLine;
import ro.invento.domain.TransferStock;
import ro.invento.domain.User;
import java.util.List;

public interface TransferStockFactory {
    TransferStock create(User requestedBy, Store sourceStore, Store destinationStore, List<TransferLine> lines);
}

