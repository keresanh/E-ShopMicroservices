package eshopProduct.productService.dao;

import eshopProduct.productService.model.Product;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class ProductDao extends BaseDao<Product>{
    public ProductDao() { super(Product.class); }

    public List<Product> findProductsByName(String name) {
        return entityManager.createQuery(
                        "SELECT p FROM Product p WHERE LOWER(p.name) LIKE :name", Product.class)
                .setParameter("name", "%" + name.toLowerCase() + "%")
                .getResultList();
    }

    public List<Product> findByType(String type) {
        return entityManager
                .createNamedQuery("Product.findByType", Product.class)
                .setParameter("type", type)
                .getResultList();
    }

}
