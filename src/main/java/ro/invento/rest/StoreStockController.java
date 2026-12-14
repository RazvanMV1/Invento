package ro.invento.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ro.invento.domain.StoreStock;
import ro.invento.infrastructure.repository.StoreStockRepository;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/stocks")
public class StoreStockController {

    private final StoreStockRepository stockRepository;

    @Autowired
    public StoreStockController(StoreStockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @GetMapping
    public List<StoreStock> findAll() {
        return stockRepository.findAll();
    }

    @GetMapping("/{id}")
    public StoreStock findById(@PathVariable UUID id) {
        return stockRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("StoreStock not found: " + id));
    }

    @GetMapping("/store/{storeId}")
    public List<StoreStock> findByStore(@PathVariable UUID storeId) {
        return stockRepository.findByStoreId(storeId);
    }

    @GetMapping("/store/{storeId}/replenishment")
    public List<StoreStock> findReplenishment(@PathVariable UUID storeId) {
        return stockRepository.findReplenishmentByStoreId(storeId);
    }

    @GetMapping("/store/{storeId}/product/{productId}")
    public StoreStock findByStoreAndProduct(@PathVariable UUID storeId, @PathVariable UUID productId) {
        return stockRepository.findByStoreIdAndProductId(storeId, productId)
                .orElseThrow(() -> new IllegalArgumentException("Store/product stock not found"));
    }
}
