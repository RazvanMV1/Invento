package ro.invento.rest;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.invento.domain.Distributor;
import ro.invento.infrastructure.repository.DistributorRepository;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/distributors")
public class DistributorController {

    private final DistributorRepository distributorRepository;

    @Autowired
    public DistributorController(DistributorRepository distributorRepository) {
        this.distributorRepository = distributorRepository;
    }

    @GetMapping
    public List<Distributor> findAll() {
        return distributorRepository.findAll();
    }

    @GetMapping("/{id}")
    public Distributor findById(@PathVariable UUID id) {
        return distributorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Distributor not found: " + id));
    }

    @GetMapping("/search")
    public List<Distributor> search(@RequestParam String name) {
        return distributorRepository.findByNameContainingIgnoreCase(name);
    }

    @PostMapping
    public ResponseEntity<Distributor> create(@Valid @RequestBody Distributor distributor) {
        if (distributorRepository.existsById(distributor.id())) {
            throw new IllegalStateException("Distributor ID already exists: " + distributor.id());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(distributorRepository.save(distributor));
    }

    @PutMapping("/{id}")
    public Distributor update(@PathVariable UUID id, @Valid @RequestBody Distributor distributor) {
        if (!distributorRepository.existsById(id)) {
            throw new IllegalArgumentException("Distributor not found: " + id);
        }
        return distributorRepository.save(new Distributor(id, distributor.name(), distributor.contact()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!distributorRepository.existsById(id)) {
            throw new IllegalArgumentException("Distributor not found: " + id);
        }
        distributorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
