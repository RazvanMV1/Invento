package ro.invento.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.invento.domain.Delivery;
import ro.invento.domain.DeliveryStatus;
import java.util.List;
import java.util.UUID;

public interface DeliveryRepository extends JpaRepository<Delivery, UUID> {
    List<Delivery> findByDistributorId(UUID distributorId);
    List<Delivery> findByStatus(DeliveryStatus status);

    @Query("select d from Delivery d where d.status = ro.invento.domain.DeliveryStatus.SENT and d.store.id = :storeId")
    List<Delivery> findPendingByStoreId(@Param("storeId") UUID storeId);
}

