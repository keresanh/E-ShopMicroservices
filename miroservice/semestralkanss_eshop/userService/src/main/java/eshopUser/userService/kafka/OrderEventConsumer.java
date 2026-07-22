package eshopUser.userService.kafka;

import eshopUser.userService.dto.OrderDto;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

/**
 * Kafka consumer for order events.
 *
 * This component listens to kafka topic and receives information
 * about created orders from another microservice.
 */
@Component
public class OrderEventConsumer {

    Logger logger = Logger.getLogger(OrderEventConsumer.class.getName());

    /**
     * Processes received order-created message.
     *
     * The topic name is loaded from application properties.
     * When a new order message is received, the method logs its content.
     *
     * @param message received order data
     */
    @KafkaListener(
            topics = "${kafka.receive.topic}",
            groupId = "user-service-group"
    )
    public void process(@Payload OrderDto message) {
        System.out.println("User service received order created message: " + message);
    }
}