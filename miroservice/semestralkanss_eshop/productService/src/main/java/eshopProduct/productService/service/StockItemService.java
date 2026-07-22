package eshopProduct.productService.service;

import eshopProduct.productService.dao.ProductDao;
import eshopProduct.productService.dao.StockItemDao;
import eshopProduct.productService.exeption.ShopNotFoundException;
import eshopProduct.productService.exeption.ValidationException;
import eshopProduct.productService.model.Product;
import eshopProduct.productService.model.StockItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing product stock items (inventory).
 * Handles CRUD operations for stock locations and implements inventory clearance
 * logic when processing order updates.
 */
@Service
public class StockItemService {

    private final StockItemDao stockItemDao;
    private final ProductDao productDao;

    public StockItemService(StockItemDao stockItemDao, ProductDao productDao) {
        this.stockItemDao = stockItemDao;
        this.productDao = productDao;
    }

    /**
     * Returns all stock items for selected product.
     * This method is read-only because it does not change the database.
     *
     * @param productId id of the product
     * @return list of stock items for the product
     */
    @Transactional(readOnly = true)
    public List<StockItem> findStockByProduct(Integer productId) {
        return stockItemDao.findByProductId(productId);
    }

    /**
     * Creates new stock item for selected product.
     *
     * The method validates quantity and location, checks whether
     * the product exists, connects stock item with product and saves it.
     *
     * @param productId id of the product
     * @param stockItem stock item to be created
     * @return created stock item
     */
    @Transactional
    public StockItem createStockItem(Integer productId, StockItem stockItem) {
        if (stockItem == null) {
            throw new ValidationException("Stock item must not be null");
        }

        if (stockItem.getQuantity() == null || stockItem.getQuantity() < 0) {
            throw new ValidationException("quantity must not be negative");
        }

        if (stockItem.getLocation() == null || stockItem.getLocation().isBlank()) {
            throw new ValidationException("location must not be empty");
        }

        Product product = productDao.find(productId);
        if (product == null) {
            throw ShopNotFoundException.create("Product", productId);
        }

        stockItem.setProduct(product);
        stockItemDao.persist(stockItem);

        return stockItem;
    }

    /**
     * Updates existing stock item.
     *
     * Only quantity and location are updated. product connection
     * is not changed here.
     *
     * @param id id of the stock item
     * @param updated stock item with updated data
     */
    @Transactional
    public void updateStockItem(Integer id, StockItem updated) {
        if (updated == null) {
            throw new ValidationException("Stock item must not be null");
        }

        if (updated.getQuantity() == null || updated.getQuantity() < 0) {
            throw new ValidationException("quantity must not be negative");
        }

        if (updated.getLocation() == null || updated.getLocation().isBlank()) {
            throw new ValidationException("location must not be empty");
        }

        StockItem existing = stockItemDao.find(id);
        if (existing == null) {
            throw ShopNotFoundException.create("StockItem", id);
        }

        existing.setQuantity(updated.getQuantity());
        existing.setLocation(updated.getLocation());

        stockItemDao.update(existing);
    }

    /**
     * Deletes stock item by id.
     * If stock item does not exist, not found exception is thrown.
     *
     * @param id id of the stock item
     */
    @Transactional
    public void deleteStockItem(Integer id) {
        StockItem existing = stockItemDao.find(id);
        if (existing == null) {
            throw ShopNotFoundException.create("StockItem", id);
        }

        stockItemDao.delete(existing);
    }

    /**
     * Decreases stock quantity for selected product.
     *
     * This method is used after order confirmation. It first checks
     * total available quantity and then decreases stock items one by one.
     *
     * @param productId id of the product
     * @param amount amount that should be removed from stock
     */
    @Transactional
    public void decreaseStock(Integer productId, int amount) {
        if (productId == null) {
            throw new ValidationException("productId must not be null");
        }

        if (amount <= 0) {
            throw new ValidationException("amount must be greater than zero");
        }

        List<StockItem> stockItems = stockItemDao.findByProductId(productId);

        int totalQuantity = stockItems.stream()
                .mapToInt(StockItem::getQuantity)
                .sum();

        if (totalQuantity < amount) {
            throw new ValidationException("not enough stock for product " + productId);
        }

        int remainingAmount = amount;

        for (StockItem stockItem : stockItems) {
            if (remainingAmount == 0) {
                break;
            }

            int currentQuantity = stockItem.getQuantity();

            if (currentQuantity >= remainingAmount) {
                stockItem.setQuantity(currentQuantity - remainingAmount);
                stockItemDao.update(stockItem);
                remainingAmount = 0;
            } else {
                stockItem.setQuantity(0);
                stockItemDao.update(stockItem);
                remainingAmount -= currentQuantity;
            }
        }
    }
}