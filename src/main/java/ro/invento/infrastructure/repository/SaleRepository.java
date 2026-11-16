package ro.invento.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.invento.domain.Sale;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SaleRepository extends JpaRepository<Sale, UUID> {
    List<Sale> findByStoreId(UUID storeId);
    List<Sale> findByCashierId(UUID cashierId);

    @Query("select s from Sale s where s.store.id = :storeId and s.createdAt >= :since")
    List<Sale> findByStoreAndCreatedAfter(@Param("storeId") UUID storeId, @Param("since") Instant since);
}

