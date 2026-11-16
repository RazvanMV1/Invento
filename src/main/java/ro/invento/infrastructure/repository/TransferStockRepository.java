package ro.invento.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.invento.domain.TransferStatus;
import ro.invento.domain.TransferStock;
import java.util.List;
import java.util.UUID;

public interface TransferStockRepository extends JpaRepository<TransferStock, UUID> {
    List<TransferStock> findBySourceStoreId(UUID sourceStoreId);
    List<TransferStock> findByDestinationStoreId(UUID destinationStoreId);
    List<TransferStock> findByStatus(TransferStatus status);

    @Query("select t from TransferStock t where t.status = ro.invento.domain.TransferStatus.SENT "
            + "and t.destinationStore.id = :destinationStoreId")
    List<TransferStock> findPendingByDestinationStoreId(@Param("destinationStoreId") UUID destinationStoreId);
}

