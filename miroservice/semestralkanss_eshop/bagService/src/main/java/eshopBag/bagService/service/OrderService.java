package eshopBag.bagService.service;

import eshopBag.bagService.dao.BagDao;
import eshopBag.bagService.dao.OrderDao;
import eshopBag.bagService.client.ProductClient;
import eshopBag.bagService.dto.mapper.OrderDtoMapper;
import eshopBag.bagService.exception.ShopNotFoundException;
import eshopBag.bagService.exception.ValidationException;
import eshopBag.bagService.kafka.OrderEventProducer;
import eshopBag.bagService.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for order creation and order status changes.
 * Product data is loaded from productService through ProductClient.
 */
@Service
public class OrderService {

    private final BagDao bagDao;
    private final OrderDao orderDao;
    private final ProductClient productClient;
    private final OrderEventProducer orderEventProducer;
    private final OrderDtoMapper orderDtoMapper;

    public OrderService(BagDao bagDao, OrderDao orderDao, ProductClient productClient, OrderEventProducer orderEventProducer, OrderDtoMapper orderDtoMapper) {
        this.bagDao = bagDao;
        this.orderDao = orderDao;
        this.productClient = productClient;
        this.orderEventProducer = orderEventProducer;
        this.orderDtoMapper = orderDtoMapper;
    }

    /**
     * Finds an order by its unique identifier.
     */
    @Transactional(readOnly = true)
    public Order find(Integer id) {
        Order order = orderDao.find(id);
        if (order == null) throw ShopNotFoundException.create("Order", id);
        return order;
    }

    @Transactional(readOnly = true)
    public List<Order> getAllByCustomer(Integer customerId) {
        if (customerId == null) {
            throw new ValidationException("customerId must not be null");
        }
        return orderDao.findByCustomerId(customerId);
    }


    /**
     * Converts the customer's shopping bag into a new Order.
     *
     * Product existence, stock availability and current price are validated
     * through productService using ProductClient. The current price is stored
     * as a snapshot in OrderItem.
     *
     * Builder pattern usage:
     *   Order is constructed via Order.builder() to avoid manual setter chains
     *   and to enforce that all required fields (customerId, status, number) are set.
     *
     * @param customerId ID of the customer placing the order
     * @return the newly created Order entity
     * @throws ValidationException if customerId is null, bag is missing, or bag is empty
     */
    @Transactional
    public Order createOrderFromBag(Integer customerId) {
        if (customerId == null) throw new ValidationException("customerId must not be null");

        Bag bag = bagDao.findByCustomerId(customerId)
                .orElseThrow(() -> new ShopNotFoundException("No bag found for customer " + customerId));

        if (bag.getBagItems() == null || bag.getBagItems().isEmpty()) {
            throw new ValidationException("Bag is empty. Nothing to order.");
        }

        List<OrderItem> orderItems = new ArrayList<>();

        for (BagItem bagItem : bag.getBagItems()) {
            Integer productId = bagItem.getProductId();

            productClient.validateProductExists(productId);
            productClient.validateStock(productId, bagItem.getAmount());
            BigDecimal currentPrice = productClient.getCurrentPrice(productId);

            OrderItem item = new OrderItem();
            item.setProductId(productId);
            item.setAmount(bagItem.getAmount());
            item.setPrice(currentPrice);
            orderItems.add(item);
        }

        Order order = Order.builder()
                .customerId(customerId)
                .status(OrderStatus.CREATED)
                .number(nextOrderNumber())
                .items(orderItems)
                .build();

        orderDao.persist(order);

        bag.clear();
        bagDao.update(bag);

        return order;
    }

    /**
     * Confirms an order (CREATED → CONFIRMED).
     */
    @Transactional
    public Order confirmOrder(Integer customerId, Integer orderId) {
        Order order = findAndVerifyOwnership(customerId, orderId);
        applyTransition(order, OrderStatus.CONFIRMED);
        orderDao.update(order);
        orderEventProducer.sendOrderCreated(orderDtoMapper.toDto(order));
        return order;
    }

    /**
     * Cancels an existing order.
     * Only works if the order belongs to the user and isn't already cancelled.
     */
    @Transactional
    public Order cancelOrder(Integer customerId, Integer orderId) {
        Order order = findAndVerifyOwnership(customerId, orderId);
        applyTransition(order, OrderStatus.CANCELLED);

        orderDao.update(order);
        return order;
    }

    private Order findAndVerifyOwnership(Integer customerId, Integer orderId) {
        if (customerId == null || orderId == null) {
            throw new ValidationException("customerId and orderId must not be null");
        }

        Order order = find(orderId);

        if (!order.getCustomerId().equals(customerId)) {
            throw new ValidationException("Order " + orderId + " does not belong to customer " + customerId);
        }
        return order;
    }

    /**
     * Applies a status transition using the State-guard defined on the enum.
     * Throws a ValidationException if the transition is not permitted.
     */
    private void applyTransition(Order order, OrderStatus targetStatus) {
        if (!order.getStatus().canTransitionTo(targetStatus)) {
            throw new ValidationException(
                    "Cannot transition order " + order.getId() + " from " + order.getStatus() + " to " + targetStatus);
        }
        order.setStatus(targetStatus);
    }

    /**
     * Internal helper to generate a sequential order number.
     */
    private int nextOrderNumber() {
        return orderDao.findMaxOrderNumber() + 1;
    }
}