package eshopBag.bagService.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shop_bag")
public class Bag extends AbstractEntity {

    @Column(name = "customer_id", nullable = false)
    private Integer customerId;

    @OneToMany(mappedBy = "bag", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<BagItem> bagItems = new ArrayList<>();

    @Column(nullable = false)
    private boolean temp = false;

    public int getTotalQuantity() {
        return bagItems.stream().mapToInt(BagItem::getAmount).sum();
    }

    /**
     * Adds a product to the bag or increases its amount if it already exists.
     *
     * @param productId ID of the product
     * @param amount quantity to add
     */
    public void addOrIncrease(Integer productId, int amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");

        for (BagItem item : bagItems) {
            if (productId.equals(item.getProductId())) {
                item.setAmount(item.getAmount() + amount);
                return;
            }
        }
        BagItem newItem = new BagItem();
        newItem.setBag(this);
        newItem.setProductId(productId);
        newItem.setAmount(amount);
        bagItems.add(newItem);
    }

    public void removeProduct(Integer productId) {
        bagItems.removeIf(item -> productId.equals(item.getProductId()));
    }

    public void clear() {
        bagItems.clear();
    }

    public Integer getCustomerId() {
        return customerId;
    }
    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public List<BagItem> getBagItems() {
        return bagItems;
    }

    public void setBagItems(List<BagItem> bagItems) {
        this.bagItems = bagItems;
    }

    public boolean isTemp() {
        return temp;
    }
    public void setTemp(boolean temp) {
        this.temp = temp;
    }
}