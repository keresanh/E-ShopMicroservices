package eshopBag.bagService.dao;

import eshopBag.bagService.model.Bag;
import jakarta.persistence.NoResultException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class BagDao extends BaseDao<Bag> {

    public BagDao() {
        super(Bag.class);
    }

    /**
     * Finds a permanent (not temporary) shopping bag by customer ID.
     *
     * @param customerId The ID of the customer to whom the bag belongs
     * @return An Optional object containing the found bag, or Optional.empty() if the bag is not found
     */
    public Optional<Bag> findByCustomerId(Integer customerId) {
        try {
            return Optional.ofNullable(
                    entityManager.createQuery("SELECT b FROM Bag b WHERE b.customerId = :owner AND b.temp = false", Bag.class)
                            .setParameter("owner", customerId)
                            .getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}
