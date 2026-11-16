package ro.invento.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.invento.domain.Role;
import ro.invento.domain.User;
import java.util.List;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    List<User> findByRole(Role role);
    List<User> findByStoreId(UUID storeId);
}

