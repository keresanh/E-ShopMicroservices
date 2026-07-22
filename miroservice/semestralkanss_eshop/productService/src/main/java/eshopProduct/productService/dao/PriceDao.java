package eshopProduct.productService.dao;

import eshopProduct.productService.model.Price;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PriceDao extends BaseDao<Price> {

    public PriceDao() {
        super(Price.class);
    }

    public List<Price> findByProductId(Integer productId) {
        return entityManager.createQuery(
                        "SELECT p FROM Price p WHERE p.product.id = :productId ORDER BY p.validFrom DESC",
                        Price.class)
                .setParameter("productId", productId)
                .getResultList();
    }
}