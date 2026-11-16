package ro.invento;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.jdbc.core.JdbcTemplate;
import ro.invento.application.WorkflowService;
import ro.invento.domain.*;
import ro.invento.infrastructure.persistence.DeliveryRepositoryJPA;
import ro.invento.infrastructure.persistence.IRepository;
import ro.invento.infrastructure.persistence.ProductRepositoryJPA;
import ro.invento.infrastructure.repository.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class JpaRepositoryTest extends DomainTestSupport {

    @Autowired
    private WorkflowService workflow;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private DistributorRepository distributorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StoreStockRepository stockRepository;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private TransferStockRepository transferRepository;

    @Autowired
    private AuditEventRepository auditRepository;

    @Autowired
    private ProductRepositoryJPA productRepositoryJPA;

    @Autowired
    private DeliveryRepositoryJPA deliveryRepositoryJPA;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void setup() {
        for (String table : List.of(
                "transfer_lines", "transfer_stocks",
                "delivery_lines", "deliveries",
                "sale_lines", "sales",
                "document_lines", "store_stocks",
                "products", "distributors", "users", "stores", "audit_events")) {
            jdbc.execute("DELETE FROM " + table);
        }

        workflow.registerStore(administrator, storeA);
        workflow.registerStore(administrator, storeB);
        workflow.registerDistributor(administrator, distributor);
        workflow.registerUser(administrator, administrator);
        workflow.registerUser(administrator, managerA);
        workflow.registerUser(administrator, managerB);
        workflow.registerUser(administrator, cashierA);
        workflow.registerProduct(administrator, coffee);
        workflow.registerProduct(administrator, tea);
    }

    @Test
    void springDataRepositoriesSupportDerivedAndCustomQueries() {
        assertThat(storeRepository.findByNameIgnoreCase("magazin a")).contains(storeA);
        assertThat(distributorRepository.findByNameContainingIgnoreCase("distribuitor")).containsExactly(distributor);
        assertThat(productRepository.findBySkuIgnoreCase("caf-001")).contains(coffee);
        assertThat(productRepository.findByCustomFilter("caf")).containsExactly(coffee);

        Delivery delivery = workflow.announceDelivery(distributor, storeA.id(), coffeeItems(6));
        assertThat(deliveryRepository.findByDistributorId(distributor.id())).containsExactly(delivery);
        assertThat(deliveryRepository.findPendingByStoreId(storeA.id())).containsExactly(delivery);

        workflow.acceptDelivery(managerA, delivery.id());
        assertThat(deliveryRepository.findPendingByStoreId(storeA.id())).isEmpty();
        assertThat(deliveryRepository.findByStatus(DeliveryStatus.ACCEPTED)).containsExactly(delivery);

        workflow.setMinimumStock(administrator, storeA.id(), coffee.id(), 10);
        assertThat(stockRepository.findReplenishmentByStoreId(storeA.id()))
                .extracting(StoreStock::product)
                .containsExactlyInAnyOrder(coffee, tea);

        Sale sale = workflow.registerSale(cashierA, coffeeItems(2));
        assertThat(saleRepository.findByStoreAndCreatedAfter(storeA.id(), Instant.now().minusSeconds(60)))
                .containsExactly(sale);
    }

    @Test
    void bonusEntityManagerRepositoriesPerformCrudOperations() {
        IRepository<Product, UUID> repo = productRepositoryJPA;
        Product cocoa = new Product(UUID.randomUUID(), "COC-001", "Cacao", Money.of("12.50"));
        repo.save(cocoa);

        assertThat(repo.existsById(cocoa.id())).isTrue();
        assertThat(repo.findById(cocoa.id())).contains(cocoa);
        assertThat(repo.findAll()).contains(coffee, tea, cocoa);

        repo.deleteById(cocoa.id());
        assertThat(repo.existsById(cocoa.id())).isFalse();

        Delivery delivery = new Delivery(UUID.randomUUID(), distributor, storeA,
                List.of(new DeliveryLine(coffee, 3)), DeliveryStatus.SENT,
                clock.instant(), null, null, null);
        deliveryRepositoryJPA.save(delivery);
        assertThat(deliveryRepositoryJPA.findById(delivery.id())).contains(delivery);
        deliveryRepositoryJPA.deleteById(delivery.id());
        assertThat(deliveryRepositoryJPA.existsById(delivery.id())).isFalse();
    }

    @Test
    void entityListenersSetLifecycleTimestampsAndBlockDeletingProcessedDocuments() {
        Delivery delivery = workflow.announceDelivery(distributor, storeA.id(), coffeeItems(5));
        assertThat(delivery.updatedAt()).isNotNull();

        Delivery accepted = workflow.acceptDelivery(managerA, delivery.id());
        assertThat(accepted.updatedAt()).isAfterOrEqualTo(delivery.updatedAt());

        assertThatThrownBy(() -> deliveryRepository.delete(accepted))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasCauseInstanceOf(IllegalStateException.class);

        Sale sale = workflow.registerSale(cashierA, coffeeItems(1));
        assertThatThrownBy(() -> saleRepository.delete(sale))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasCauseInstanceOf(IllegalStateException.class);
    }
}
