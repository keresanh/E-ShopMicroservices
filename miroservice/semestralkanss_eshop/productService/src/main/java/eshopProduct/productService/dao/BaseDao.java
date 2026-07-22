package eshopProduct.productService.dao;

import eshopProduct.productService.exeption.ShopPersistenceException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Objects;

/**
 * Base dao class for common database operations.
 *
 * This class contains basic crud methods that can be reused
 * by all specific dao classes in the product service.
 *
 */
public abstract class BaseDao<T> {

    /**
     * Entity manager used for communication with the database.
     * It is injected by jpa through persistence context.
     */
    @PersistenceContext
    protected EntityManager entityManager;

    private final Class<T> entityClass;

    public BaseDao(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    /**
     * Saves a new entity into the database.
     *
     * If saving fails, the original exception is wrapped
     * into custom shop persistence exception.
     *
     * @param entity entity to be saved
     */
    public void persist(T entity) {
        Objects.requireNonNull(entity);
        try {
            entityManager.persist(entity);
        } catch (RuntimeException e) {
            throw new ShopPersistenceException("Failed to persist entity: " + entity.getClass().getSimpleName(), e);
        }
    }

    /**
     * Finds entity by its id.
     *
     * @param id primary key of the entity
     * @return found entity or null if entity does not exist
     */
    public T find(Object id) {
        Objects.requireNonNull(id);
        return entityManager.find(entityClass, id);
    }

    /**
     * Updates an existing entity in the database.
     *
     * Merge returns managed entity instance, therefore the returned value
     * should be used after calling this method.
     *
     * @param entity entity with updated data
     * @return managed updated entity
     */
    public T update(T entity) {
        Objects.requireNonNull(entity);
        try {
            return entityManager.merge(entity);
        } catch (RuntimeException e) {
            throw new ShopPersistenceException("Failed to update entity: " + entity.getClass().getSimpleName(), e);
        }
    }

    /**
     * Deletes entity from the database.
     *
     * If the entity is not managed by entity manager,
     * it is merged before removing.
     *
     * @param entity entity to be deleted
     */
    public void delete(T entity) {
        try {
            entityManager.remove(entityManager.contains(entity) ? entity : entityManager.merge(entity));
        } catch (RuntimeException e) {
            throw new ShopPersistenceException("Failed to delete entity: " + entity.getClass().getSimpleName(), e);
        }
    }

    /**
     * Returns all entities of this type from the database.
     * Query is created dynamically using the entity class name.
     *
     * @return list of all entities
     */
    public List<T> findAll() {
        try{
            return entityManager
                    .createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e", entityClass)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new ShopPersistenceException("Failed to find all entities of type: " + entityClass.getSimpleName(), e);
        }
    }
}