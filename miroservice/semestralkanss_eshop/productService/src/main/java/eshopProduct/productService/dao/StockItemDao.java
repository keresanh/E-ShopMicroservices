package eshopProduct.productService.dao;

import eshopProduct.productService.model.StockItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class StockItemDao extends BaseDao<StockItem> {

    public StockItemDao() {
        super(StockItem.class);
    }

    public List<StockItem> findByProductId(Integer productId) {
        return entityManager.createQuery(
                        "SELECT s FROM StockItem s WHERE s.product.id = :productId",
                        StockItem.class)
                .setParameter("productId", productId)
                .getResultList();
    }
}