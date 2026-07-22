package eshopProduct.productService.model;

import jakarta.persistence.*;

@Entity
@Table(name = "rating",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class Rating extends AbstractEntity{

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer stars; // 1..5

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getStars() {
        return stars;
    }

    public Product getProduct() {
        return product;
    }


    public void setProduct(Product product) {
        this.product = product;
    }

    public void setStars(Integer stars) {
        this.stars = stars;
    }
}