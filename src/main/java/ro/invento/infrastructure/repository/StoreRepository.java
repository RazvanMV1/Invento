package ro.invento.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.invento.domain.Store;
import java.util.Optional;
import java.util.UUID;

public interface StoreRepository extends JpaRepository<Store, UUID> {
    Optional<Store> findByNameIgnoreCase(String name);
}

