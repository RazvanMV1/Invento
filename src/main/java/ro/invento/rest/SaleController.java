package ro.invento.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.invento.domain.Sale;
import ro.invento.infrastructure.repository.SaleRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleRepository saleRepository;

    @Autowired
    public SaleController(SaleRepository saleRepository) {
        this.saleRepository = saleRepository;
    }

    @GetMapping
    public List<Sale> findAll() {
        return saleRepository.findAll();
    }

    @GetMapping("/{id}")
    public Sale findById(@PathVariable UUID id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found: " + id));
    }

    @GetMapping("/store/{storeId}")
    public List<Sale> findByStore(
            @PathVariable UUID storeId,
            @RequestParam(required = false) Instant since) {
        if (since != null) {
            return saleRepository.findByStoreAndCreatedAfter(storeId, since);
        }
        return saleRepository.findByStoreId(storeId);
    }

    @GetMapping("/cashier/{cashierId}")
    public List<Sale> findByCashier(@PathVariable UUID cashierId) {
        return saleRepository.findByCashierId(cashierId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found: " + id));
        saleRepository.delete(sale);
        return ResponseEntity.noContent().build();
    }
}
