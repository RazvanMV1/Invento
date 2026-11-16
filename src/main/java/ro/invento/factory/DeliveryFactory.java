package ro.invento.factory;

import ro.invento.domain.Delivery;
import ro.invento.domain.DeliveryLine;
import ro.invento.domain.Distributor;
import ro.invento.domain.Store;
import java.util.List;

public interface DeliveryFactory {
    Delivery create(Distributor distributor, Store store, List<DeliveryLine> lines);
}
