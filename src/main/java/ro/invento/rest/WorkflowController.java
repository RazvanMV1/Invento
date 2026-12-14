package ro.invento.rest;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.invento.application.WorkflowService;
import ro.invento.domain.*;
import ro.invento.infrastructure.repository.DistributorRepository;
import ro.invento.infrastructure.repository.SaleRepository;
import ro.invento.infrastructure.repository.UserRepository;
import ro.invento.service.ComputationService;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {

    public record ReasonRequest(@JsonProperty("reason") String reason) {
    }

    private final WorkflowService workflowService;
    private final ComputationService computationService;
    private final UserRepository userRepository;
    private final DistributorRepository distributorRepository;
    private final SaleRepository saleRepository;

    @Autowired
    public WorkflowController(
            WorkflowService workflowService,
            ComputationService computationService,
            UserRepository userRepository,
            DistributorRepository distributorRepository,
            SaleRepository saleRepository) {
        this.workflowService = workflowService;
        this.computationService = computationService;
        this.userRepository = userRepository;
        this.distributorRepository = distributorRepository;
        this.saleRepository = saleRepository;
    }

    @PostMapping("/stores")
    public ResponseEntity<Store> registerStore(@RequestParam UUID actorId, @RequestBody Store store) {
        workflowService.registerStore(requireUser(actorId), store);
        return ResponseEntity.status(HttpStatus.CREATED).body(store);
    }

    @PostMapping("/distributors")
    public ResponseEntity<Distributor> registerDistributor(
            @RequestParam UUID actorId,
            @RequestBody Distributor distributor) {
        workflowService.registerDistributor(requireUser(actorId), distributor);
        return ResponseEntity.status(HttpStatus.CREATED).body(distributor);
    }

    @PostMapping("/users")
    public ResponseEntity<User> registerUser(@RequestParam UUID actorId, @RequestBody User user) {
        workflowService.registerUser(requireUser(actorId), user);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/products")
    public ResponseEntity<Product> registerProduct(@RequestParam UUID actorId, @RequestBody Product product) {
        workflowService.registerProduct(requireUser(actorId), product);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @PutMapping("/stores/{storeId}/products/{productId}/minimum-stock")
    public ResponseEntity<Void> setMinimumStock(
            @RequestParam UUID actorId,
            @PathVariable UUID storeId,
            @PathVariable UUID productId,
            @RequestParam int minimum) {
        workflowService.setMinimumStock(requireUser(actorId), storeId, productId, minimum);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/deliveries")
    public ResponseEntity<Delivery> announceDelivery(
            @RequestParam UUID distributorId,
            @RequestParam UUID storeId,
            @RequestBody List<ItemRequest> items) {
        Delivery delivery = workflowService.announceDelivery(requireDistributor(distributorId), storeId, items);
        return ResponseEntity.status(HttpStatus.CREATED).body(delivery);
    }

    @PostMapping("/deliveries/{deliveryId}/accept")
    public Delivery acceptDelivery(@RequestParam UUID actorId, @PathVariable UUID deliveryId) {
        return workflowService.acceptDelivery(requireUser(actorId), deliveryId);
    }

    @PostMapping("/deliveries/{deliveryId}/reject")
    public Delivery rejectDelivery(
            @RequestParam UUID actorId,
            @PathVariable UUID deliveryId,
            @RequestBody(required = false) ReasonRequest request) {
        String reason = request == null ? null : request.reason();
        return workflowService.rejectDelivery(requireUser(actorId), deliveryId, reason);
    }

    @PostMapping("/transfers")
    public ResponseEntity<TransferStock> announceTransfer(
            @RequestParam UUID actorId,
            @RequestParam UUID sourceStoreId,
            @RequestParam UUID destinationStoreId,
            @RequestBody List<ItemRequest> items) {
        TransferStock transfer = workflowService.announceTransfer(
                requireUser(actorId), sourceStoreId, destinationStoreId, items);
        return ResponseEntity.status(HttpStatus.CREATED).body(transfer);
    }

    @PostMapping("/transfers/{transferId}/accept")
    public TransferStock acceptTransfer(@RequestParam UUID actorId, @PathVariable UUID transferId) {
        return workflowService.acceptTransfer(requireUser(actorId), transferId);
    }

    @PostMapping("/transfers/{transferId}/reject")
    public TransferStock rejectTransfer(
            @RequestParam UUID actorId,
            @PathVariable UUID transferId,
            @RequestBody(required = false) ReasonRequest request) {
        String reason = request == null ? null : request.reason();
        return workflowService.rejectTransfer(requireUser(actorId), transferId, reason);
    }

    @PostMapping("/sales")
    public ResponseEntity<Sale> registerSale(
            @RequestParam UUID cashierId,
            @RequestBody List<ItemRequest> items) {
        Sale sale = workflowService.registerSale(requireUser(cashierId), items);
        return ResponseEntity.status(HttpStatus.CREATED).body(sale);
    }

    @GetMapping("/stocks")
    public StoreStock stock(
            @RequestParam UUID actorId,
            @RequestParam UUID storeId,
            @RequestParam UUID productId) {
        return workflowService.stock(requireUser(actorId), storeId, productId);
    }

    @GetMapping("/deliveries/pending")
    public List<Delivery> pendingDeliveries(@RequestParam UUID actorId) {
        return workflowService.pendingDeliveries(requireUser(actorId));
    }

    @GetMapping("/deliveries/own")
    public List<Delivery> ownDeliveries(@RequestParam UUID distributorId) {
        return workflowService.ownDeliveries(requireDistributor(distributorId));
    }

    @GetMapping("/transfers/pending")
    public List<TransferStock> pendingTransfers(@RequestParam UUID actorId) {
        return workflowService.pendingTransfers(requireUser(actorId));
    }

    @GetMapping("/replenishment")
    public List<StoreStock> replenishment(@RequestParam UUID actorId, @RequestParam UUID storeId) {
        return workflowService.replenishment(requireUser(actorId), storeId);
    }

    @GetMapping("/sales/{saleId}/total")
    public Money saleTotal(@PathVariable UUID saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found: " + saleId));
        return computationService.saleTotal(sale);
    }

    private User requireUser(UUID actorId) {
        return userRepository.findById(actorId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + actorId));
    }

    private Distributor requireDistributor(UUID distributorId) {
        return distributorRepository.findById(distributorId)
                .orElseThrow(() -> new IllegalArgumentException("Distributor not found: " + distributorId));
    }
}
