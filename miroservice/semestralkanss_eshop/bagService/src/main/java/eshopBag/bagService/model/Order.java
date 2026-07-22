package eshopBag.bagService.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shop_order")
public class Order extends AbstractEntity{
    @Basic(optional = false)
    @Column(nullable = false)
    private int number;

    @Basic(optional = false)
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderStatus status;


    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<OrderItem> items = new ArrayList<>();

    @Column(name = "customer_id", nullable = false)
    private Integer customerId;

    protected Order() {}


    private Order(Builder builder) {
        this.number = builder.number;
        this.status = builder.status;
        this.customerId = builder.customerId;
        this.items = builder.items;

        for (OrderItem item : this.items) {
            item.setOrder(this);
        }
    }

    public BigDecimal getTotalPrice() {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
        for (OrderItem item : items) {
            item.setOrder(this);
        }
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer id) {
        this.customerId = id;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for creating order objects.
     *
     * Builder makes order creation clearer and allows setting
     * default order status.
     */
    public static final class Builder {
        private int number;
        private OrderStatus status  = OrderStatus.CREATED;
        private Integer customerId;
        private List<OrderItem> items = new ArrayList<>();

        private Builder() {}

        public Builder number(int number) {
            this.number = number;
            return this;
        }

        public Builder status(OrderStatus status) {
            this.status = status;
            return this;
        }

        public Builder customerId(Integer customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder items(List<OrderItem> items) {
            this.items = items != null ? items : new ArrayList<>();
            return this;
        }

        /**
         * Creates order object and validates required fields.
         *
         * @return created order
         */
        public Order build() {
            if (customerId == null)
                throw new IllegalStateException("Order.Builder: customerId is required");
            if (status == null)
                throw new IllegalStateException("Order.Builder: status is required");
            return new Order(this);
        }
    }
}
