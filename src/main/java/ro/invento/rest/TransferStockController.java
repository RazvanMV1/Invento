package ro.invento.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.invento.domain.TransferStatus;
import ro.invento.domain.TransferStock;
import ro.invento.infrastructure.repository.TransferStockRepository;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transfers")
public class TransferStockController {

    private final TransferStockRepository transferRepository;

    @Autowired
    public TransferStockController(TransferStockRepository transferRepository) {
        this.transferRepository = transferRepository;
    }

    @GetMapping
    public List<TransferStock> findAll() {
        return transferRepository.findAll();
    }

    @GetMapping("/{id}")
    public TransferStock findById(@PathVariable UUID id) {
        return transferRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transfer not found: " + id));
    }

    @GetMapping("/source/{storeId}")
    public List<TransferStock> findBySource(@PathVariable UUID storeId) {
        return transferRepository.findBySourceStoreId(storeId);
    }

    @GetMapping("/destination/{storeId}")
    public List<TransferStock> findByDestination(@PathVariable UUID storeId) {
        return transferRepository.findByDestinationStoreId(storeId);
    }

    @GetMapping("/status/{status}")
    public List<TransferStock> findByStatus(@PathVariable TransferStatus status) {
        return transferRepository.findByStatus(status);
    }

    @GetMapping("/pending/destination/{storeId}")
    public List<TransferStock> findPendingByDestination(@PathVariable UUID storeId) {
        return transferRepository.findPendingByDestinationStoreId(storeId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        TransferStock transfer = transferRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transfer not found: " + id));
        transferRepository.delete(transfer);
        return ResponseEntity.noContent().build();
    }
}
