package eshopProduct.productService.service;

import eshopProduct.productService.dao.PriceDao;
import eshopProduct.productService.dao.ProductDao;
import eshopProduct.productService.exeption.ShopNotFoundException;
import eshopProduct.productService.exeption.ValidationException;
import eshopProduct.productService.model.Price;
import eshopProduct.productService.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service for managing product prices.
 * Handles retrieving price history and creating new prices with validation.
 */
@Service
public class PriceService {

    private final PriceDao priceDao;
    private final ProductDao productDao;

    public PriceService(PriceDao priceDao, ProductDao productDao) {
        this.priceDao = priceDao;
        this.productDao = productDao;
    }

    /**
     * Returns all prices for selected product.
     * This method is read-only because it does not change the database.
     *
     * @param productId id of the product
     * @return list of prices for the product
     */
    @Transactional(readOnly = true)
    public List<Price> findPricesByProduct(Integer productId) {
        return priceDao.findByProductId(productId);
    }

    /**
     * Creates new price for selected product.
     *
     * The method validates price data, checks whether the product exists,
     * connects price with product and saves it.
     *
     * @param productId id of the product
     * @param price price to be created
     * @return created price
     */
    @Transactional
    public Price createPrice(Integer productId, Price price) {
        if (price == null) {
            throw new ValidationException("Price must not be null");
        }

        if (price.getAmount() == null || price.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("price amount must not be negative");
        }

        if (price.getValidFrom() == null) {
            throw new ValidationException("validFrom must not be null");
        }

        Product product = productDao.find(productId);
        if (product == null) {
            throw ShopNotFoundException.create("Product", productId);
        }

        price.setProduct(product);
        priceDao.persist(price);

        return price;
    }
}