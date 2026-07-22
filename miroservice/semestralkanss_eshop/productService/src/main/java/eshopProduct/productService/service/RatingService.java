package eshopProduct.productService.service;

import eshopProduct.productService.dao.ProductDao;
import eshopProduct.productService.dao.RatingDao;
import eshopProduct.productService.exeption.ShopNotFoundException;
import eshopProduct.productService.exeption.ShopPersistenceException;
import eshopProduct.productService.exeption.ValidationException;
import eshopProduct.productService.model.Product;
import eshopProduct.productService.model.Rating;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for managing product ratings.
 * Handles adding, updating, and deleting ratings, as well as calculating average stars.
 */
@Service
public class RatingService {
    private final ProductDao productDao;
    private final RatingDao ratingDao;


    public RatingService(ProductDao productDao, RatingDao ratingDao) {
        this.productDao = productDao;
        this.ratingDao = ratingDao;
    }

    /**
     * Adds a new rating or updates an existing one for a specific product by a user.
     * Validation checks the star range (1-5) and existence of both user and product.
     *
     * @param userId ID of the user giving the rating
     * @param productId ID of the rated product
     * @param stars number of stars given (must be between 1 and 5)
     * @return the created or updated Rating entity
     */
    @Transactional
    public Rating addOrUpdateRating(Integer userId, Integer productId, int stars) {
        if (userId == null) throw new ValidationException("userId must not be null");
        if (productId == null) throw new ValidationException("productId must not be null");

        if (stars < 1 || stars > 5) {
            throw new ValidationException("stars must be in range 1..5");
        }

        final Product product = productDao.find(productId);
        if (product == null) {
            throw ShopNotFoundException.create("Product ", productId);
        }
        final Optional<Rating> existing = ratingDao.findByUserAndProduct(userId, productId);
        if (existing.isPresent()) {
            Rating r = existing.get();
            r.setStars(stars);
            ratingDao.update(r);
            return r;
        }

        // create new
        Rating r = new Rating();
        r.setUserId(userId);
        r.setProduct(product);
        r.setStars(stars);
        try {
            ratingDao.persist(r);
        } catch (ShopPersistenceException e) {
            throw new ValidationException("Duplicate rating for user " + userId + " and product " + productId);
        }
        return r;
    }

    /**
     * Removes a user's rating from a product.
     */
    @Transactional
    public void deleteRating(Integer userId, Integer productId) {
        if (userId == null) throw new ValidationException("userId must not be null");
        if (productId == null) throw new ValidationException("productId must not be null");

        Rating r = ratingDao.findByUserAndProduct(userId, productId)
                .orElseThrow(() -> new ShopNotFoundException("Rating not found for user " + userId + " and product " + productId));
        ratingDao.delete(r);
    }

    /**
     * Calculates the average star rating for a specific product.
     *
     * @param productId ID of the product
     * @return the average rating score, or 0.0 if the product has no ratings
     */
    @Transactional(readOnly = true)
    public double getAverageStars(Integer productId) {
        if (productId == null) throw new ValidationException("productId must not be null");

        Double avg = ratingDao.findAverageByProduct(productId);
        return avg == null ? 0.0 : avg.doubleValue();
    }
}