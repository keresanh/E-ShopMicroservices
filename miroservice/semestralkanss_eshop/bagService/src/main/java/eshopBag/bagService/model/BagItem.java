package eshopBag.bagService.model;

import jakarta.persistence.*;

@Entity
@Table(name = "shop_bag_item")
public class BagItem extends AbstractEntity{
    @Column(nullable = false)
    private int amount;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bag_id", nullable = false)
    private Bag bag;

    @Column(name = "product_id", nullable = false)
    private Integer productId;

    public int getAmount() {
        return amount;
    }
    public void setAmount(int amount) {
        this.amount = amount;
    }

    public Bag getBag() {
        return bag;
    }
    public void setBag(Bag bag) {
        this.bag = bag;
    }

    public Integer getProductId() {
        return productId;
    }
    public void setProductId(Integer productId) {
        this.productId = productId;
    }
}