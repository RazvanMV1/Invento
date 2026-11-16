package ro.invento.application;

import ro.invento.domain.Delivery;
import ro.invento.domain.Distributor;
import ro.invento.domain.ItemRequest;
import ro.invento.domain.Product;
import ro.invento.domain.Sale;
import ro.invento.domain.Store;
import ro.invento.domain.StoreStock;
import ro.invento.domain.TransferStock;
import ro.invento.domain.User;
import java.util.List;
import java.util.UUID;

public interface WorkflowService {
    void registerStore(User administrator, Store store);
    void registerDistributor(User administrator, Distributor distributor);
    void registerUser(User administrator, User user);
    void registerProduct(User administrator, Product product);
    void setMinimumStock(User administrator, UUID storeId, UUID productId, int minimum);

    Delivery announceDelivery(Distributor distributor, UUID storeId, List<ItemRequest> items);
    Delivery acceptDelivery(User manager, UUID deliveryId);
    Delivery rejectDelivery(User manager, UUID deliveryId, String reason);

    TransferStock announceTransfer(User actor, UUID sourceStoreId, UUID destinationStoreId, List<ItemRequest> items);
    TransferStock acceptTransfer(User manager, UUID transferId);
    TransferStock rejectTransfer(User manager, UUID transferId, String reason);

    Sale registerSale(User cashier, List<ItemRequest> items);

    StoreStock stock(User actor, UUID storeId, UUID productId);
    List<Delivery> pendingDeliveries(User actor);
    List<Delivery> ownDeliveries(Distributor distributor);
    List<TransferStock> pendingTransfers(User actor);
    List<StoreStock> replenishment(User actor, UUID storeId);
}

