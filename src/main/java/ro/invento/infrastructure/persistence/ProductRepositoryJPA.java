package ro.invento.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ro.invento.domain.Product;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class ProductRepositoryJPA implements IRepository<Product, UUID> {

    @Autowired
    private EntityManager entityManager;

    @Override
    public Product save(Product entity) {
        if (entity.id() != null && findById(entity.id()).isPresent()) {
            return entityManager.merge(entity);
        }
        entityManager.persist(entity);
        return entity;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(Product.class, id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return entityManager.createQuery("select p from Product p", Product.class).getResultList();
    }

    @Override
    public void delete(Product entity) {
        Product managed = entityManager.contains(entity) ? entity : entityManager.merge(entity);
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

