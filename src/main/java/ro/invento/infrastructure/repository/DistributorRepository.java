package ro.invento.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.invento.domain.Distributor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DistributorRepository extends JpaRepository<Distributor, UUID> {
    Optional<Distributor> findByNameIgnoreCase(String name);
    List<Distributor> findByNameContainingIgnoreCase(String fragment);
}

