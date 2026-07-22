package eshopBag.bagService.dao;

import eshopBag.bagService.model.Payment;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PaymentDao extends BaseDao<Payment> {

    public PaymentDao() {
        super(Payment.class);
    }

    /**
     * Finds a payment associated with a specific order ID.
     *
     * @param orderId ID of the order
     * @return Optional containing the found Payment, or Optional.empty() if not found
     */
    public Optional<Payment> findByOrderId(Integer orderId) {
        try {
            return Optional.ofNullable(
                    entityManager.createQuery(
                                    "SELECT p FROM Payment p WHERE p.order.id = :oid",
                                    Payment.class)
                            .setParameter("oid", orderId)
                            .getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}