package eshopProduct.productService.kafka;

import eshopProduct.productService.dto.OrderDto;
import eshopProduct.productService.dto.OrderItemDto;
import eshopProduct.productService.service.StockItemService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for order events.
 *
 * This component listens to order messages from kafka.
 * When an order is received, product stock is decreased
 * according to ordered product amounts.
 */
@Component
public class OrderEventConsumer {

    private final StockItemService stockItemService;

    public OrderEventConsumer(StockItemService stockItemService) {
        this.stockItemService = stockItemService;
    }

    /**
     * Processes received order message.
     *
     * For each item in the order, the product stock is decreased
     * by the ordered amount.
     *
     * @param message received order data
     */
    @KafkaListener(topics = "${kafka.receive.topic}", groupId = "product-service-group")
    public void process(@Payload OrderDto message) {
        System.out.println("Product service received order confirmed message: " + message);

        for (OrderItemDto item : message.items()) {
            stockItemService.decreaseStock(item.productId(), item.amount());
            System.out.println("Stock decreased for product " + item.productId()
                    + ", amount = " + item.amount());
        }
    }
}