package ro.invento;

import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ro.invento.application.WorkflowService;
import ro.invento.factory.DeliveryFactory;
import ro.invento.factory.SaleFactory;
import ro.invento.factory.TransferStockFactory;
import ro.invento.infrastructure.persistence.DeliveryRepositoryJPA;
import ro.invento.infrastructure.persistence.ProductRepositoryJPA;
import ro.invento.service.AuditService;
import ro.invento.service.ComputationService;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class InventoApplicationTest {

    @Autowired
    private Validator validator;

    @Autowired
    private WorkflowService workflow;

    @Autowired
    private ComputationService computation;

    @Autowired
    private DeliveryFactory deliveryFactory;

    @Autowired
    private SaleFactory saleFactory;

    @Autowired
    private TransferStockFactory transferStockFactory;

    @Autowired
    private AuditService auditService;

    @Autowired
    private ProductRepositoryJPA productRepositoryJPA;

    @Autowired
    private DeliveryRepositoryJPA deliveryRepositoryJPA;

    @Test
    void applicationStartsWithBeanValidationAndPersistenceAvailable() {
        assertThat(validator).isNotNull();
        assertThat(workflow).isNotNull();
        assertThat(computation).isNotNull();
        assertThat(deliveryFactory).isNotNull();
        assertThat(saleFactory).isNotNull();
        assertThat(transferStockFactory).isNotNull();
        assertThat(auditService).isNotNull();
        assertThat(productRepositoryJPA).isNotNull();
        assertThat(deliveryRepositoryJPA).isNotNull();
    }
}
