package ro.invento;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ro.invento.domain.*;
import ro.invento.factory.DeliveryFactory;
import ro.invento.factory.SaleFactory;
import ro.invento.factory.TransferStockFactory;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class AggregateFactoryTest extends DomainTestSupport {

    @Autowired
    private DeliveryFactory deliveryFactory;

    @Autowired
    private SaleFactory saleFactory;

    @Autowired
    private TransferStockFactory transferStockFactory;

    @Test
    void deliveryStartsSentWithCorrectAssociationsAndTime() {
        Delivery delivery = deliveryFactory.create(distributor, storeA, List.of(new DeliveryLine(coffee, 4)));
        assertThat(delivery.id()).isNotNull();
        assertThat(delivery.distributor()).isEqualTo(distributor);
        assertThat(delivery.store()).isEqualTo(storeA);
        assertThat(delivery.lines().getFirst().product()).isEqualTo(coffee);
        assertThat(delivery.status()).isEqualTo(DeliveryStatus.SENT);
        assertThat(delivery.createdAt()).isNotNull();
        assertThat(delivery.processedAt()).isNull();
    }

    @Test
    void aggregateMakesDefensiveCopyOfLines() {
        List<DeliveryLine> input = new ArrayList<>(List.of(new DeliveryLine(coffee, 4)));
        Delivery delivery = deliveryFactory.create(distributor, storeA, input);
        input.clear();
        assertThat(delivery.lines()).hasSize(1);
        assertThatThrownBy(() -> delivery.lines().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void deliveryRejectsEmptyLines() {
        assertThatThrownBy(() -> deliveryFactory.create(distributor, storeA, List.of()))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void deliveryRejectsDuplicateProducts() {
        assertThatThrownBy(() -> deliveryFactory.create(distributor, storeA,
                List.of(new DeliveryLine(coffee, 1), new DeliveryLine(coffee, 2))))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void salePreservesPriceSnapshotAndImmutableLines() {
        Sale sale = saleFactory.create(cashierA, storeA, List.of(new SaleLine(coffee, 2, Money.of("20.00"))));
        assertThat(sale.lines().getFirst().unitPrice().amount()).isEqualByComparingTo("20.00");
        assertThat(coffee.price().amount()).isEqualByComparingTo("25.50");
        assertThatThrownBy(() -> sale.lines().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void saleRejectsCashierFromAnotherStore() {
        assertThatThrownBy(() -> saleFactory.create(cashierB, storeA, List.of(new SaleLine(coffee, 1, coffee.price()))))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void saleRejectsDuplicateProducts() {
        SaleLine line = new SaleLine(coffee, 1, coffee.price());
        assertThatThrownBy(() -> saleFactory.create(cashierA, storeA, List.of(line, line)))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void saleRejectsEmptyAggregate() {
        assertThatThrownBy(() -> saleFactory.create(cashierA, storeA, List.of()))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void transferStockStartsSentWithDistinctStores() {
        TransferStock transfer = transferStockFactory.create(managerA, storeA, storeB, List.of(new TransferLine(coffee, 3)));
        assertThat(transfer.id()).isNotNull();
        assertThat(transfer.sourceStore()).isEqualTo(storeA);
        assertThat(transfer.destinationStore()).isEqualTo(storeB);
        assertThat(transfer.status()).isEqualTo(TransferStatus.SENT);
        assertThatThrownBy(() -> transfer.lines().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void transferStockRejectsSameSourceAndDestinationStore() {
        assertThatThrownBy(() -> transferStockFactory.create(administrator, storeA, storeA, List.of(new TransferLine(coffee, 1))))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void differentAggregatesReceiveDifferentIds() {
        var lines = List.of(new DeliveryLine(coffee, 1));
        assertThat(deliveryFactory.create(distributor, storeA, lines).id())
                .isNotEqualTo(deliveryFactory.create(distributor, storeA, lines).id());
    }
}
