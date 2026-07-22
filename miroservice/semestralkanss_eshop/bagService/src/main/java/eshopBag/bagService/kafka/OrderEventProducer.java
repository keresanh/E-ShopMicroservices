package eshopBag.bagService.kafka;

import eshopBag.bagService.dto.OrderDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Service responsible for sending order events to kafka.
 *
 * This producer publishes an event when a new order is created.
 */
@Service
public class OrderEventProducer {

    /**
     * Kafka template used for sending order messages.
     */
    private final KafkaTemplate<String, OrderDto> kafkaTemplate;

    /**
     * Kafka topic where order-created events are sent.
     *
     * The value is loaded from application properties.
     */
    @Value("${kafka.send.topic}")
    private String topic;

    /**
     * Creates order event producer with kafka template.
     *
     * @param kafkaTemplate template used for sending messages to kafka
     */
    public OrderEventProducer(KafkaTemplate<String, OrderDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Sends information about created order to kafka.
     *
     * Order id is used as the message key. This helps kafka keep
     * messages with the same order id in the same partition.
     *
     * @param orderDto created order data
     */
    public void sendOrderCreated(OrderDto orderDto) {
        kafkaTemplate.send(topic, orderDto.id().toString(), orderDto)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        System.out.println("Kafka SUCCESS: order-created sent, orderId = " + orderDto.id());
                    } else {
                        System.out.println("Kafka ERROR: order-created was not sent, orderId = " + orderDto.id());
                        ex.printStackTrace();
                    }
                });
    }
}
