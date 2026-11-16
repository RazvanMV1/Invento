package ro.invento.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.invento.domain.StoreStock;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StoreStockRepository extends JpaRepository<StoreStock, UUID> {
    Optional<StoreStock> findByStoreIdAndProductId(UUID storeId, UUID productId);
    List<StoreStock> findByStoreId(UUID storeId);

    @Query("select s from StoreStock s where s.store.id = :storeId and s.quantity <= s.minimumQuantity")
    List<StoreStock> findReplenishmentByStoreId(@Param("storeId") UUID storeId);
}

