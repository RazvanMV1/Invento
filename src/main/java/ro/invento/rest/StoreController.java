package ro.invento.rest;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.invento.domain.Store;
import ro.invento.infrastructure.repository.StoreRepository;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/stores")
public class StoreController {

    private final StoreRepository storeRepository;

    @Autowired
    public StoreController(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    @GetMapping
    public List<Store> findAll() {
        return storeRepository.findAll();
    }

    @GetMapping("/{id}")
    public Store findById(@PathVariable UUID id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Store not found: " + id));
    }

    @GetMapping("/search")
    public Store findByName(@RequestParam String name) {
        return storeRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new IllegalArgumentException("Store not found: " + name));
    }

    @PostMapping
    public ResponseEntity<Store> create(@Valid @RequestBody Store store) {
        if (storeRepository.existsById(store.id())) {
            throw new IllegalStateException("Store ID already exists: " + store.id());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(storeRepository.save(store));
    }

    @PutMapping("/{id}")
    public Store update(@PathVariable UUID id, @Valid @RequestBody Store store) {
        if (!storeRepository.existsById(id)) {
            throw new IllegalArgumentException("Store not found: " + id);
        }
        return storeRepository.save(new Store(id, store.name(), store.address()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!storeRepository.existsById(id)) {
            throw new IllegalArgumentException("Store not found: " + id);
        }
        storeRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
