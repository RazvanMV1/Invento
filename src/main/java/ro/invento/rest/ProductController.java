package ro.invento.rest;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.invento.domain.Product;
import ro.invento.infrastructure.repository.ProductRepository;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;

    @Autowired
    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    public Product findById(@PathVariable UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    @GetMapping("/sku/{sku}")
    public Product findBySku(@PathVariable String sku) {
        return productRepository.findBySkuIgnoreCase(sku)
                .orElseThrow(() -> new IllegalArgumentException("Product not found for SKU: " + sku));
    }

    @GetMapping("/search")
    public List<Product> search(@RequestParam String term) {
        return productRepository.findByCustomFilter(term);
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody Product product) {
        if (productRepository.existsById(product.id())
                || productRepository.findBySkuIgnoreCase(product.sku().strip()).isPresent()) {
            throw new IllegalStateException("Product ID and SKU must be unique");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(productRepository.save(product));
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable UUID id, @Valid @RequestBody Product product) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found: " + id);
        }
        return productRepository.save(new Product(id, product.sku(), product.name(), product.price()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found: " + id);
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
