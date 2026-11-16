package ro.invento.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ro.invento.domain.Delivery;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class DeliveryRepositoryJPA implements IRepository<Delivery, UUID> {

    @Autowired
    private EntityManager entityManager;

    @Override
    public Delivery save(Delivery entity) {
        if (entity.id() != null && findById(entity.id()).isPresent()) {
            return entityManager.merge(entity);
        }
        entityManager.persist(entity);
        return entity;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Delivery> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(Delivery.class, id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Delivery> findAll() {
        return entityManager.createQuery("select d from Delivery d", Delivery.class).getResultList();
    }

    @Override
    public void delete(Delivery entity) {
        Delivery managed = entityManager.contains(entity) ? entity : entityManager.merge(entity);
        entityManager.remove(managed);
    }

    @Override
    public void deleteById(UUID id) {
        findById(id).ifPresent(entityManager::remove);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID id) {
        return findById(id).isPresent();
    }
}

