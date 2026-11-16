package ro.invento.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import ro.invento.domain.*;
import ro.invento.factory.DeliveryFactory;
import ro.invento.factory.SaleFactory;
import ro.invento.factory.TransferStockFactory;
import ro.invento.infrastructure.repository.*;
import ro.invento.service.AuditService;
import ro.invento.service.BusinessRuleException;
import ro.invento.service.ComputationService;
import ro.invento.service.ValidationService;
import java.time.Clock;
import java.util.*;

@Service
public class JpaWorkflowService implements WorkflowService {

    private final StoreRepository storeRepository;
    private final DistributorRepository distributorRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final StoreStockRepository stockRepository;
    private final DeliveryRepository deliveryRepository;
    private final SaleRepository saleRepository;
    private final TransferStockRepository transferRepository;
    private final ValidationService validation;
    private final ComputationService computation;
    private final DeliveryFactory deliveryFactory;
    private final SaleFactory saleFactory;
    private final TransferStockFactory transferFactory;
    private final AuditService audit;
    private final Clock clock;
    private final TransactionTemplate tx;

    public JpaWorkflowService(
            StoreRepository storeRepository,
            DistributorRepository distributorRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            StoreStockRepository stockRepository,
            DeliveryRepository deliveryRepository,
            SaleRepository saleRepository,
            TransferStockRepository transferRepository,
            ValidationService validation,
            ComputationService computation,
            DeliveryFactory deliveryFactory,
            SaleFactory saleFactory,
            TransferStockFactory transferFactory,
            AuditService audit,
            Clock clock,
            PlatformTransactionManager transactionManager) {
        this.storeRepository = storeRepository;
        this.distributorRepository = distributorRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.stockRepository = stockRepository;
        this.deliveryRepository = deliveryRepository;
        this.saleRepository = saleRepository;
        this.transferRepository = transferRepository;
        this.validation = validation;
        this.computation = computation;
        this.deliveryFactory = deliveryFactory;
        this.saleFactory = saleFactory;
        this.transferFactory = transferFactory;
        this.audit = audit;
        this.clock = clock;
        this.tx = new TransactionTemplate(transactionManager);
    }

    @Override
    public synchronized void registerStore(User administrator, Store store) {
        tx.executeWithoutResult(status -> {
            requireRole(administrator, Role.ADMINISTRATOR);
            validation.validate(store);
            if (storeRepository.existsById(store.id())) {
                throw new BusinessRuleException("Store ID already exists");
            }
            Store savedStore = storeRepository.save(store);
            productRepository.findAll().forEach(p ->
                    stockRepository.save(new StoreStock(savedStore, p, 0, 0)));
            audit.record(administrator.id(), "STORE_REGISTERED", savedStore.id());
        });
    }

    @Override
    public synchronized void registerDistributor(User administrator, Distributor distributor) {
        tx.executeWithoutResult(status -> {
            requireRole(administrator, Role.ADMINISTRATOR);
            validation.validate(distributor);
            if (distributorRepository.existsById(distributor.id())) {
                throw new BusinessRuleException("Distributor ID already exists");
            }
            Distributor saved = distributorRepository.save(distributor);
            audit.record(administrator.id(), "DISTRIBUTOR_REGISTERED", saved.id());
        });
    }

    @Override
    public synchronized void registerUser(User administrator, User user) {
        tx.executeWithoutResult(status -> {
            requireRole(administrator, Role.ADMINISTRATOR);
            validation.validate(user);
            if (userRepository.existsById(user.id())) {
                throw new BusinessRuleException("User ID already exists");
            }
            if (user.storeId() != null) {
                requireStore(user.storeId());
            }
            User saved = userRepository.save(user);
            audit.record(administrator.id(), "USER_REGISTERED", saved.id());
        });
    }

    @Override
    public synchronized void registerProduct(User administrator, Product product) {
        tx.executeWithoutResult(status -> {
            requireRole(administrator, Role.ADMINISTRATOR);
            validation.validate(product);
            String normalizedSku = product.sku().strip();
            if (productRepository.existsById(product.id()) || productRepository.findAll().stream()
                    .anyMatch(p -> p.sku().strip().equalsIgnoreCase(normalizedSku))) {
                throw new BusinessRuleException("Product ID and SKU must be unique");
            }
            Product savedProduct = productRepository.save(product);
            storeRepository.findAll().forEach(s ->
                    stockRepository.save(new StoreStock(s, savedProduct, 0, 0)));
            audit.record(administrator.id(), "PRODUCT_REGISTERED", savedProduct.id());
        });
    }

    @Override
    public synchronized void setMinimumStock(User administrator, UUID storeId, UUID productId, int minimum) {
        tx.executeWithoutResult(status -> {
            requireRole(administrator, Role.ADMINISTRATOR);
            StoreStock current = requireStock(storeId, productId);
            StoreStock updated = validation.validate(current.withMinimumQuantity(minimum));
            stockRepository.save(updated);
            audit.record(administrator.id(), "MINIMUM_STOCK_CHANGED", productId);
        });
    }

    @Override
    public synchronized Delivery announceDelivery(Distributor distributor, UUID storeId, List<ItemRequest> items) {
        return tx.execute(status -> {
            validation.validate(distributor);
            Distributor persistedDistributor = requireDistributor(distributor.id());
            Store store = requireStore(storeId);
            validateItems(items);
            List<DeliveryLine> lines = items.stream()
                    .map(i -> new DeliveryLine(requireProduct(i.productId()), i.quantity()))
                    .toList();
            Delivery delivery = deliveryFactory.create(persistedDistributor, store, lines);
            Delivery saved = deliveryRepository.save(delivery);
            audit.record(persistedDistributor.id(), "DELIVERY_SENT", saved.id());
            return saved;
        });
    }

    @Override
    public synchronized Delivery acceptDelivery(User manager, UUID deliveryId) {
        return tx.execute(status -> {
            Delivery delivery = requirePendingDelivery(manager, deliveryId);
            User persistedManager = ensureUserPersisted(manager);
            delivery.process(persistedManager, DeliveryStatus.ACCEPTED, clock.instant(), null);
            validation.validate(delivery);

            List<StoreStock> updates = new ArrayList<>();
            for (DeliveryLine line : delivery.lines()) {
                StoreStock current = requireStock(delivery.store().id(), line.product().id());
                int quantity;
                try {
                    quantity = Math.addExact(current.quantity(), line.quantity());
                } catch (ArithmeticException e) {
                    throw new BusinessRuleException("Stock quantity exceeds supported range");
                }
                current.setQuantity(quantity);
                updates.add(current);
            }
            stockRepository.saveAll(updates);
            Delivery saved = deliveryRepository.save(delivery);
            audit.record(manager.id(), "DELIVERY_ACCEPTED", saved.id());
            return saved;
        });
    }

    @Override
    public synchronized Delivery rejectDelivery(User manager, UUID deliveryId, String reason) {
        return tx.execute(status -> {
            Delivery delivery = requirePendingDelivery(manager, deliveryId);
            User persistedManager = ensureUserPersisted(manager);
            delivery.process(persistedManager, DeliveryStatus.REJECTED, clock.instant(), reason);
            validation.validate(delivery);
            Delivery saved = deliveryRepository.save(delivery);
            audit.record(manager.id(), "DELIVERY_REJECTED", saved.id());
            return saved;
        });
    }

    @Override
    public synchronized TransferStock announceTransfer(User actor, UUID sourceStoreId, UUID destinationStoreId, List<ItemRequest> items) {
        return tx.execute(status -> {
            validation.validate(actor);
            if (actor.role() != Role.ADMINISTRATOR
                    && !(actor.role() == Role.MANAGER && Objects.equals(sourceStoreId, actor.storeId()))) {
                throw denied();
            }
            Store sourceStore = requireStore(sourceStoreId);
            Store destinationStore = requireStore(destinationStoreId);
            validateItems(items);
            List<TransferLine> lines = new ArrayList<>();
            for (ItemRequest item : items) {
                Product product = requireProduct(item.productId());
                StoreStock sourceStock = requireStock(sourceStore.id(), product.id());
                if (sourceStock.quantity() < item.quantity()) {
                    throw new BusinessRuleException("Insufficient stock in source store: " + product.sku());
                }
                lines.add(new TransferLine(product, item.quantity()));
            }
            User persistedActor = ensureUserPersisted(actor);
            TransferStock transfer = transferFactory.create(persistedActor, sourceStore, destinationStore, lines);
            TransferStock saved = transferRepository.save(transfer);
            audit.record(actor.id(), "TRANSFER_SENT", saved.id());
            return saved;
        });
    }

    @Override
    public synchronized TransferStock acceptTransfer(User manager, UUID transferId) {
        return tx.execute(status -> {
            TransferStock transfer = requirePendingTransfer(manager, transferId);
            User persistedManager = ensureUserPersisted(manager);
            transfer.process(persistedManager, TransferStatus.ACCEPTED, clock.instant(), null);
            validation.validate(transfer);

            List<StoreStock> updates = new ArrayList<>();
            for (TransferLine line : transfer.lines()) {
                StoreStock sourceStock = requireStock(transfer.sourceStore().id(), line.product().id());
                if (sourceStock.quantity() < line.quantity()) {
                    throw new BusinessRuleException("Insufficient stock in source store: " + line.product().sku());
                }
                StoreStock destStock = requireStock(transfer.destinationStore().id(), line.product().id());
                int destQty;
                try {
                    destQty = Math.addExact(destStock.quantity(), line.quantity());
                } catch (ArithmeticException e) {
                    throw new BusinessRuleException("Stock quantity exceeds supported range");
                }
                sourceStock.setQuantity(sourceStock.quantity() - line.quantity());
                destStock.setQuantity(destQty);
                updates.add(sourceStock);
                updates.add(destStock);
            }
            stockRepository.saveAll(updates);
            TransferStock saved = transferRepository.save(transfer);
            audit.record(manager.id(), "TRANSFER_ACCEPTED", saved.id());
            return saved;
        });
    }

    @Override
    public synchronized TransferStock rejectTransfer(User manager, UUID transferId, String reason) {
        return tx.execute(status -> {
            TransferStock transfer = requirePendingTransfer(manager, transferId);
            User persistedManager = ensureUserPersisted(manager);
            transfer.process(persistedManager, TransferStatus.REJECTED, clock.instant(), reason);
            validation.validate(transfer);
            TransferStock saved = transferRepository.save(transfer);
            audit.record(manager.id(), "TRANSFER_REJECTED", saved.id());
            return saved;
        });
    }

    @Override
    public synchronized Sale registerSale(User cashier, List<ItemRequest> items) {
        return tx.execute(status -> {
            requireRole(cashier, Role.CASHIER);
            Store store = requireStore(cashier.storeId());
            validateItems(items);
            List<StoreStock> updates = new ArrayList<>();
            List<SaleLine> lines = new ArrayList<>();
            for (ItemRequest item : items) {
                Product product = requireProduct(item.productId());
                StoreStock current = requireStock(store.id(), product.id());
                if (current.quantity() < item.quantity()) {
                    throw new BusinessRuleException("Insufficient stock: " + product.sku());
                }
                current.setQuantity(current.quantity() - item.quantity());
                updates.add(current);
                lines.add(new SaleLine(product, item.quantity(), product.price()));
            }
            User persistedCashier = ensureUserPersisted(cashier);
            Sale sale = saleFactory.create(persistedCashier, store, lines);
            stockRepository.saveAll(updates);
            Sale saved = saleRepository.save(sale);
            audit.record(cashier.id(), "SALE_REGISTERED", saved.id());
            return saved;
        });
    }

    @Override
    public synchronized StoreStock stock(User actor, UUID storeId, UUID productId) {
        return tx.execute(status -> {
            requireStoreAccess(actor, storeId, true);
            return requireStock(storeId, productId);
        });
    }

    @Override
    public synchronized List<Delivery> pendingDeliveries(User actor) {
        return tx.execute(status -> {
            validation.validate(actor);
            if (actor.role() != Role.ADMINISTRATOR && actor.role() != Role.MANAGER) {
                throw denied();
            }
            if (actor.role() == Role.MANAGER) {
                requireStore(actor.storeId());
                return deliveryRepository.findPendingByStoreId(actor.storeId());
            }
            return deliveryRepository.findByStatus(DeliveryStatus.SENT);
        });
    }

    @Override
    public synchronized List<Delivery> ownDeliveries(Distributor distributor) {
        return tx.execute(status -> {
            validation.validate(distributor);
            return deliveryRepository.findByDistributorId(distributor.id());
        });
    }

    @Override
    public synchronized List<TransferStock> pendingTransfers(User actor) {
        return tx.execute(status -> {
            validation.validate(actor);
            if (actor.role() != Role.ADMINISTRATOR && actor.role() != Role.MANAGER) {
                throw denied();
            }
            if (actor.role() == Role.MANAGER) {
                requireStore(actor.storeId());
                return transferRepository.findPendingByDestinationStoreId(actor.storeId());
            }
            return transferRepository.findByStatus(TransferStatus.SENT);
        });
    }

    @Override
    public synchronized List<StoreStock> replenishment(User actor, UUID storeId) {
        return tx.execute(status -> {
            requireStoreAccess(actor, storeId, false);
            requireStore(storeId);
            return computation.replenishmentView(stockRepository.findByStoreId(storeId));
        });
    }

    private Delivery requirePendingDelivery(User manager, UUID deliveryId) {
        requireRole(manager, Role.MANAGER);
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new IllegalArgumentException("Delivery not found"));
        if (!delivery.store().id().equals(manager.storeId())) {
            throw denied();
        }
        if (delivery.status() != DeliveryStatus.SENT) {
            throw new BusinessRuleException("Delivery already processed");
        }
        return delivery;
    }

    private TransferStock requirePendingTransfer(User manager, UUID transferId) {
        requireRole(manager, Role.MANAGER);
        TransferStock transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new IllegalArgumentException("Transfer not found"));
        if (!transfer.destinationStore().id().equals(manager.storeId())) {
            throw denied();
        }
        if (transfer.status() != TransferStatus.SENT) {
            throw new BusinessRuleException("Transfer already processed");
        }
        return transfer;
    }

    private void validateItems(List<ItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessRuleException("At least one item is required");
        }
        items.forEach(validation::validate);
        if (items.stream().map(ItemRequest::productId).distinct().count() != items.size()) {
            throw new BusinessRuleException("A product may appear only once");
        }
    }

    private void requireRole(User actor, Role role) {
        validation.validate(actor);
        if (actor.role() != role) {
            throw denied();
        }
    }

    private void requireStoreAccess(User actor, UUID storeId, boolean allowCashier) {
        validation.validate(actor);
        if (actor.role() == Role.ADMINISTRATOR) return;
        if ((actor.role() == Role.MANAGER || (allowCashier && actor.role() == Role.CASHIER))
                && Objects.equals(storeId, actor.storeId())) {
            return;
        }
        throw denied();
    }

    private static SecurityException denied() {
        return new SecurityException("Action is not permitted for this role/store");
    }

    private Store requireStore(UUID id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Store not found"));
    }

    private Distributor requireDistributor(UUID id) {
        return distributorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Distributor not found"));
    }

    private Product requireProduct(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
    }

    private StoreStock requireStock(UUID storeId, UUID productId) {
        return stockRepository.findByStoreIdAndProductId(storeId, productId)
                .orElseThrow(() -> new IllegalArgumentException("Store/product stock not found"));
    }

    private User ensureUserPersisted(User user) {
        return userRepository.findById(user.id()).orElseGet(() -> userRepository.save(user));
    }
}

