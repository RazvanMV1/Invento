package ro.invento.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.invento.domain.Product;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findBySkuIgnoreCase(String sku);

    @Query("select p from Product p where lower(p.name) like lower(concat('%', :term, '%')) "
            + "or lower(p.sku) like lower(concat('%', :term, '%'))")
    List<Product> findByCustomFilter(@Param("term") String term);
}

