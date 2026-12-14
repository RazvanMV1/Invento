package ro.invento.rest;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.invento.domain.Delivery;
import ro.invento.domain.DeliveryStatus;
import ro.invento.infrastructure.repository.DeliveryRepository;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryRepository deliveryRepository;

    @Autowired
    public DeliveryController(DeliveryRepository deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    @GetMapping
    public List<Delivery> findAll() {
        return deliveryRepository.findAll();
    }

    @GetMapping("/{id}")
    public Delivery findById(@PathVariable UUID id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Delivery not found: " + id));
    }

    @GetMapping("/distributor/{distributorId}")
    public List<Delivery> findByDistributor(@PathVariable UUID distributorId) {
        return deliveryRepository.findByDistributorId(distributorId);
    }

    @GetMapping("/status/{status}")
    public List<Delivery> findByStatus(@PathVariable DeliveryStatus status) {
        return deliveryRepository.findByStatus(status);
    }

    @GetMapping("/pending/store/{storeId}")
    public List<Delivery> findPendingByStore(@PathVariable UUID storeId) {
        return deliveryRepository.findPendingByStoreId(storeId);
    }

    @PostMapping
    public ResponseEntity<Delivery> create(@Valid @RequestBody Delivery delivery) {
        if (deliveryRepository.existsById(delivery.id())) {
            throw new IllegalStateException("Delivery ID already exists: " + delivery.id());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(deliveryRepository.save(delivery));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Delivery not found: " + id));
        deliveryRepository.delete(delivery);
        return ResponseEntity.noContent().build();
    }
}
