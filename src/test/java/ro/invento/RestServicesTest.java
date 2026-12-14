package ro.invento;

import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import ro.invento.domain.*;
import ro.invento.service.AuditEvent;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RestServicesTest extends DomainTestSupport {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ObjectMapper objectMapper;

    private final RestTemplate restTemplate = new RestTemplate();

    private String baseUrl(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void cleanDatabase() {
        for (String table : List.of(
                "transfer_lines", "transfer_stocks",
                "delivery_lines", "deliveries",
                "sale_lines", "sales",
                "document_lines", "store_stocks",
                "products", "distributors", "users", "stores", "audit_events")) {
            jdbc.execute("DELETE FROM " + table);
        }
    }

    @Test
    void resourceControllersSupportCrudAndSearchViaRestTemplate() {
        ResponseEntity<Store> createdStore = restTemplate.postForEntity(
                baseUrl("/api/stores"), storeA, Store.class);
        assertThat(createdStore.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createdStore.getBody()).isEqualTo(storeA);

        Store fetchedStore = restTemplate.getForObject(
                baseUrl("/api/stores/" + storeA.id()), Store.class);
        assertThat(fetchedStore).isNotNull();
        assertThat(fetchedStore.name()).isEqualTo("Magazin A");

        Store searchedStore = restTemplate.getForObject(
                baseUrl("/api/stores/search?name=magazin a"), Store.class);
        assertThat(searchedStore).isEqualTo(storeA);

        Store updatedStorePayload = new Store(storeA.id(), "Magazin A Updated", "Strada Noua 10");
        ResponseEntity<Store> updatedStore = restTemplate.exchange(
                baseUrl("/api/stores/" + storeA.id()),
                HttpMethod.PUT,
                new HttpEntity<>(updatedStorePayload),
                Store.class);
        assertThat(updatedStore.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updatedStore.getBody().name()).isEqualTo("Magazin A Updated");

        ResponseEntity<Product> createdProduct = restTemplate.postForEntity(
                baseUrl("/api/products"), coffee, Product.class);
        assertThat(createdProduct.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<List<Product>> searchProducts = restTemplate.exchange(
                baseUrl("/api/products/search?term=caf"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {});
        assertThat(searchProducts.getBody()).containsExactly(coffee);

        Product bySku = restTemplate.getForObject(
                baseUrl("/api/products/sku/CAF-001"), Product.class);
        assertThat(bySku).isEqualTo(coffee);

        restTemplate.postForEntity(baseUrl("/api/distributors"), distributor, Distributor.class);
        restTemplate.postForEntity(baseUrl("/api/users"), administrator, User.class);
        restTemplate.postForEntity(baseUrl("/api/users"), managerA, User.class);

        ResponseEntity<List<User>> managers = restTemplate.exchange(
                baseUrl("/api/users?role=MANAGER"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {});
        assertThat(managers.getBody()).containsExactly(managerA);

        restTemplate.delete(baseUrl("/api/stores/" + storeA.id()));
        assertThatThrownBy(() -> restTemplate.getForObject(baseUrl("/api/stores/" + storeA.id()), Store.class))
                .isInstanceOf(HttpClientErrorException.NotFound.class);
    }

    @Test
    void aggregateJsonSerializationAvoidsCyclesAndValidationFields() throws Exception {
        Delivery delivery = new Delivery(
                UUID.randomUUID(),
                distributor,
                storeA,
                List.of(new DeliveryLine(coffee, 5)),
                DeliveryStatus.SENT,
                Instant.parse("2026-12-14T10:00:00Z"),
                null,
                null,
                null);

        assertThat(Delivery.class.getAnnotation(JsonRootName.class).value()).isEqualTo("delivery");
        assertThat(Sale.class.getAnnotation(JsonRootName.class).value()).isEqualTo("sale");
        assertThat(TransferStock.class.getAnnotation(JsonRootName.class).value()).isEqualTo("transferStock");

        String json = objectMapper.writeValueAsString(delivery);
        JsonNode root = objectMapper.readTree(json);
        assertThat(root.has("productListUnique")).isFalse();
        assertThat(root.has("processingConsistent")).isFalse();
        assertThat(root.get("lines").get(0).has("delivery")).isFalse();
        assertThat(root.get("lines").get(0).get("product").has("pricePositive")).isFalse();

        restTemplate.postForEntity(baseUrl("/api/stores"), storeA, Store.class);
        restTemplate.postForEntity(baseUrl("/api/distributors"), distributor, Distributor.class);
        restTemplate.postForEntity(baseUrl("/api/products"), coffee, Product.class);

        ResponseEntity<Delivery> posted = restTemplate.postForEntity(
                baseUrl("/api/deliveries"), delivery, Delivery.class);
        assertThat(posted.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(posted.getBody()).isNotNull();
        assertThat(posted.getBody().lines()).hasSize(1);
        assertThat(posted.getBody().lines().getFirst().product()).isEqualTo(coffee);
    }

    @Test
    void workflowRestEndpointsExecuteFullBusinessFlowAndAudit() {
        restTemplate.postForEntity(baseUrl("/api/users"), administrator, User.class);

        restTemplate.postForEntity(
                baseUrl("/api/workflow/stores?actorId=" + administrator.id()), storeA, Store.class);
        restTemplate.postForEntity(
                baseUrl("/api/workflow/stores?actorId=" + administrator.id()), storeB, Store.class);
        restTemplate.postForEntity(
                baseUrl("/api/workflow/distributors?actorId=" + administrator.id()), distributor, Distributor.class);
        restTemplate.postForEntity(
                baseUrl("/api/workflow/users?actorId=" + administrator.id()), managerA, User.class);
        restTemplate.postForEntity(
                baseUrl("/api/workflow/users?actorId=" + administrator.id()), managerB, User.class);
        restTemplate.postForEntity(
                baseUrl("/api/workflow/users?actorId=" + administrator.id()), cashierA, User.class);
        restTemplate.postForEntity(
                baseUrl("/api/workflow/products?actorId=" + administrator.id()), coffee, Product.class);

        ResponseEntity<Delivery> announced = restTemplate.postForEntity(
                baseUrl("/api/workflow/deliveries?distributorId=" + distributor.id() + "&storeId=" + storeA.id()),
                coffeeItems(10),
                Delivery.class);
        assertThat(announced.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Delivery delivery = announced.getBody();
        assertThat(delivery).isNotNull();
        assertThat(delivery.status()).isEqualTo(DeliveryStatus.SENT);

        // Wrong store manager gets 403 Forbidden
        assertThatThrownBy(() -> restTemplate.postForEntity(
                baseUrl("/api/workflow/deliveries/" + delivery.id() + "/accept?actorId=" + managerB.id()),
                null,
                Delivery.class))
                .isInstanceOf(HttpClientErrorException.Forbidden.class);

        // Destination manager accepts delivery -> stock increases to 10
        Delivery acceptedDelivery = restTemplate.postForObject(
                baseUrl("/api/workflow/deliveries/" + delivery.id() + "/accept?actorId=" + managerA.id()),
                null,
                Delivery.class);
        assertThat(acceptedDelivery.status()).isEqualTo(DeliveryStatus.ACCEPTED);

        StoreStock storeAStock = restTemplate.getForObject(
                baseUrl("/api/workflow/stocks?actorId=" + managerA.id() + "&storeId=" + storeA.id() + "&productId=" + coffee.id()),
                StoreStock.class);
        assertThat(storeAStock.quantity()).isEqualTo(10);

        // Processed delivery cannot be deleted (EntityListener -> 409 Conflict)
        assertThatThrownBy(() -> restTemplate.delete(baseUrl("/api/deliveries/" + delivery.id())))
                .isInstanceOf(HttpClientErrorException.Conflict.class);

        // Transfer 4 units from storeA to storeB
        TransferStock transfer = restTemplate.postForObject(
                baseUrl("/api/workflow/transfers?actorId=" + managerA.id()
                        + "&sourceStoreId=" + storeA.id()
                        + "&destinationStoreId=" + storeB.id()),
                coffeeItems(4),
                TransferStock.class);
        TransferStock acceptedTransfer = restTemplate.postForObject(
                baseUrl("/api/workflow/transfers/" + transfer.id() + "/accept?actorId=" + managerB.id()),
                null,
                TransferStock.class);
        assertThat(acceptedTransfer.status()).isEqualTo(TransferStatus.ACCEPTED);

        // Cashier sells 2 units in storeA (remaining stock: 4)
        ResponseEntity<Sale> saleResponse = restTemplate.postForEntity(
                baseUrl("/api/workflow/sales?cashierId=" + cashierA.id()),
                coffeeItems(2),
                Sale.class);
        assertThat(saleResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Sale sale = saleResponse.getBody();
        assertThat(sale).isNotNull();

        Money total = restTemplate.getForObject(
                baseUrl("/api/workflow/sales/" + sale.id() + "/total"), Money.class);
        assertThat(total.amount()).isEqualByComparingTo("51.00");

        // Insufficient stock returns 400 Bad Request
        assertThatThrownBy(() -> restTemplate.postForEntity(
                baseUrl("/api/workflow/sales?cashierId=" + cashierA.id()),
                coffeeItems(99),
                Sale.class))
                .isInstanceOf(HttpClientErrorException.BadRequest.class);

        // Minimum stock & replenishment alert
        restTemplate.put(
                baseUrl("/api/workflow/stores/" + storeA.id() + "/products/" + coffee.id()
                        + "/minimum-stock?actorId=" + administrator.id() + "&minimum=5"),
                null);
        ResponseEntity<List<StoreStock>> replenishment = restTemplate.exchange(
                baseUrl("/api/workflow/replenishment?actorId=" + managerA.id() + "&storeId=" + storeA.id()),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {});
        assertThat(replenishment.getBody()).hasSize(1);
        assertThat(replenishment.getBody().getFirst().quantity()).isEqualTo(4);

        // Audit trail exposed via AuditController
        ResponseEntity<List<AuditEvent>> auditEvents = restTemplate.exchange(
                baseUrl("/api/audit"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {});
        assertThat(auditEvents.getBody()).extracting(AuditEvent::action)
                .contains("STORE_REGISTERED", "DELIVERY_SENT", "DELIVERY_ACCEPTED",
                        "TRANSFER_SENT", "TRANSFER_ACCEPTED", "SALE_REGISTERED", "MINIMUM_STOCK_CHANGED");

        // Resource query endpoints for stocks, sales, deliveries, transfers
        ResponseEntity<List<StoreStock>> storeBStocks = restTemplate.exchange(
                baseUrl("/api/stocks/store/" + storeB.id()),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {});
        assertThat(storeBStocks.getBody()).hasSize(1);
        assertThat(storeBStocks.getBody().getFirst().quantity()).isEqualTo(4);

        ResponseEntity<List<Sale>> storeASales = restTemplate.exchange(
                baseUrl("/api/sales/store/" + storeA.id()),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {});
        assertThat(storeASales.getBody()).hasSize(1);
        assertThat(storeASales.getBody().getFirst().lines()).hasSize(1);

        ResponseEntity<List<TransferStock>> storeBTransfers = restTemplate.exchange(
                baseUrl("/api/transfers/destination/" + storeB.id()),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {});
        assertThat(storeBTransfers.getBody()).hasSize(1);
        assertThat(storeBTransfers.getBody().getFirst().status()).isEqualTo(TransferStatus.ACCEPTED);

        // Rejection flow via REST-RPC
        Delivery toReject = restTemplate.postForObject(
                baseUrl("/api/workflow/deliveries?distributorId=" + distributor.id() + "&storeId=" + storeA.id()),
                coffeeItems(3),
                Delivery.class);
        Delivery rejected = restTemplate.postForObject(
                baseUrl("/api/workflow/deliveries/" + toReject.id() + "/reject?actorId=" + managerA.id()),
                new ro.invento.rest.WorkflowController.ReasonRequest("Ambalaj deteriorat"),
                Delivery.class);
        assertThat(rejected.status()).isEqualTo(DeliveryStatus.REJECTED);
        assertThat(rejected.rejectionReason()).isEqualTo("Ambalaj deteriorat");
    }
}
