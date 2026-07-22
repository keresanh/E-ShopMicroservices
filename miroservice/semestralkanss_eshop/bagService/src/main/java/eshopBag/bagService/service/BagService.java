package eshopBag.bagService.service;

import eshopBag.bagService.dao.BagDao;
import eshopBag.bagService.client.ProductClient;
import eshopBag.bagService.exception.ValidationException;
import eshopBag.bagService.model.Bag;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class responsible for managing shopping carts.
 * Handles business logic such as adding, updating, and removing items,
 * and coordinates checking item availability through external services.
 */
@Service
public class BagService {
    private final BagDao bagDao;
    private final ProductClient productClient;

    public BagService(BagDao bagDao, ProductClient productClient) {
        this.bagDao = bagDao;
        this.productClient = productClient;
    }

    /**
     * Get the shopping bag belonging to the specified user.
     * If the user doesn't have a bag yet, a new one is created.
     *
     * @param customerId ID of the customer
     * @return the customer's shopping bag
     * @throws ValidationException if customerId is null
     */
    @Transactional(readOnly = true)
    public Bag getUserBag(Integer customerId) {
        if (customerId == null) throw new ValidationException("customerId must not be null");
        return bagDao.findByCustomerId(customerId)
                .orElseGet(() -> createBag(customerId));
    }

    /**
     * Add {@code amount} units of a product to the customer's bag,
     * or increase the quantity if the product is already present.
     * Product existence and stock availability are validated through productService.
     *
     * @param customerId ID of the customer
     * @param productId ID of the product to add
     * @param amount quantity of the product to add
     * @return the updated shopping bag
     * @throws ValidationException if validation parameters fail
     */
    @Transactional
    public Bag addProductToBag(Integer customerId, Integer productId, int amount) {
        if (amount <= 0) {
            throw new ValidationException("amount must be > 0");
        }
        if (productId == null) {
            throw new ValidationException("productId must not be null");
        }
        productClient.validateProductExists(productId);
        productClient.validateStock(productId, amount);

        Bag bag = bagDao.findByCustomerId(customerId)
                .orElseGet(() -> createBag(customerId));

        bag.addOrIncrease(productId, amount);
        bagDao.update(bag);
        return bag;
    }

    /**
     * Update the quantity of goods in the cart.
     * If the new amount is 0, the product is removed from the bag.
     * @param customerId ID of the customer
     * @param productId ID of the product to update
     * @param newAmount the new quantity for the product
     * @throws ValidationException if quantity is negative or product missing
     */
    @Transactional
    public void updateProductQuantityInBag(Integer customerId, Integer productId, int newAmount) {
        if (newAmount < 0) {
            throw new ValidationException("Amount cannot be negative");
        }
        if (productId == null) {
            throw new ValidationException("productId must not be null");
        }

        if (newAmount > 0) {
            productClient.validateProductExists(productId);
            productClient.validateStock(productId, newAmount);
        }

        Bag bag = getUserBag(customerId);

        if (newAmount == 0) {
            bag.removeProduct(productId);
        } else {
            bag.removeProduct(productId);
            bag.addOrIncrease(productId, newAmount);
        }
        bagDao.update(bag);
    }

    /**
     * Completely remove a product from the bag.
     *
     * @param customerId ID of the customer
     * @param productId ID of the product to remove
     */
    @Transactional
    public void deleteProductFromBag(Integer customerId, Integer productId) {
        Bag bag = getUserBag(customerId);
        bag.removeProduct(productId);
        bagDao.update(bag);
    }

    /**
     * Remove all items from the bag.
     */
    @Transactional
    public void clearBag(Integer customerId) {
        Bag bag = getUserBag(customerId);
        bag.clear();
        bagDao.update(bag);
    }

    /**
     * Helper method to create and link a new permanent bag to a user.
     */
    @Transactional
    public Bag createBag(Integer customerId) {
        Bag bag = new Bag();
        bag.setCustomerId(customerId);
        bag.setTemp(false);
        bagDao.persist(bag);
        return bag;
    }
}
