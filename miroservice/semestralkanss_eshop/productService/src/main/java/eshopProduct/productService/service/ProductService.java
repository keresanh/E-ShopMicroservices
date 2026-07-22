package eshopProduct.productService.service;

import eshopProduct.productService.dao.ProductDao;
import eshopProduct.productService.exeption.ShopNotFoundException;
import eshopProduct.productService.exeption.ValidationException;
import eshopProduct.productService.model.Product;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service for managing products.
 * Handles CRUD operations, catalog searching, and filtering by product type.
 */
@Service
public class ProductService {
    private final ProductDao productDao;

    public ProductService(ProductDao productDao) {
        this.productDao = productDao;
    }

    /**
     * Retrieves all products available in the shop database.
     *
     * @return list of all products
     */
    @Cacheable(value = "products")
    @Transactional(readOnly = true)
    public List<Product> findAllProducts(){
        return productDao.findAll();
    }

    /**
     * Finds a single product by its ID.
     *
     * @param id the unique identifier of the product
     * @return the found Product entity
     */
    @Cacheable(value = "product", key = "#id")
    @Transactional(readOnly = true)
    public Product findProductById(Integer id) {
        final Product product = productDao.find(id);
        if (product == null) {
            throw ShopNotFoundException.create("Product", id);
        }
        return product;
    }

    /**
     * Searches for products where the name contains the provided query string.
     *
     * @param query the text fragment to search for in product names
     * @return list of matching products
     */
    @Cacheable(value = "products", key = "'search:' + #query")
    @Transactional(readOnly = true)
    public List<Product> searchProductsByName(String query) {
        return productDao.findProductsByName(query);
    }

    /**
     * Retrieves products belonging to a specific type or category tag.
     *
     * @param type the product type string filter
     * @return list of products matching the selected type
     */
    @Cacheable(value = "products", key = "'type:' + #type")
    @Transactional(readOnly = true)
    public List<Product> findProductsByType(String type) {
        return productDao.findByType(type);
    }

    /**
     * Creates and persists a new product record.
     *
     * @param product the product entity to create
     * @return the created and persisted Product entity
     */
    @CacheEvict(value = {"products", "product"}, allEntries = true)
    @Transactional
    public Product createProduct(Product product) {
        if (product == null) {
            throw new ValidationException("Product must not be null");
        }

        if (product.getName() == null || product.getName().isBlank()) {
            throw new ValidationException("product name must not be empty");
        }

        productDao.persist(product);
        return product;
    }

    /**
     * Updates an existing product's details.
     * Fetches the current entity from the database and updates its fields.
     *
     * @param updated data wrapper containing updated fields and product ID
     */
    @CacheEvict(value = {"products", "product"}, allEntries = true)
    @Transactional
    public void editProduct(Product updated) {
        if (updated == null || updated.getId() == null) {
            throw new ValidationException("Updated product and its ID must not be null");
        }

        Product existing = productDao.find(updated.getId());
        if (existing == null) {
            throw ShopNotFoundException.create("Product ", updated.getId());
        }

        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setImageUrl(updated.getImageUrl());
        existing.setSize(updated.getSize());
        existing.setType(updated.getType());
        productDao.update(existing);
    }

    /**
     * Removes a product from the database by its ID.
     */
    @CacheEvict(value = {"products", "product"}, allEntries = true)
    @Transactional
    public void removeProduct(Integer productId) {
        if (productId == null) {
            throw new ValidationException("Product ID must not be null");
        }

        Product product = productDao.find(productId);
        if (product == null) {
            throw ShopNotFoundException.create("Product ", productId);
        }
        productDao.delete(product);
    }
}
