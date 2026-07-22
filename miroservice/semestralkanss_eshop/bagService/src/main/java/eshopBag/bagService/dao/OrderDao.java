package eshopBag.bagService.dao;

import eshopBag.bagService.model.Order;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderDao extends BaseDao<Order> {

    public OrderDao() { super(Order.class); }

    /**
     * Finds the highest order number currently existing in the database.
     *
     * @return the maximum order number, or 0 if the table is empty
     */
    public int findMaxOrderNumber() {
        //using coalesce for returning first non_null argument
        Object result = entityManager
                .createQuery("SELECT COALESCE(MAX(o.number), 0) FROM Order o")
                .getSingleResult();
        return ((Number) result).intValue();
    }

    /**
     * Retrieves all orders belonging to a specific customer, sorted by ID descending.
     *
     * @param customerId ID of the customer
     * @return list of orders associated with the customer
     */
    public List<Order> findByCustomerId(Integer customerId) {
        return entityManager.createQuery(
                        "SELECT o FROM Order o WHERE o.customerId = :cid ORDER BY o.id DESC",
                        Order.class)
                .setParameter("cid", customerId)
                .getResultList();
    }
}
