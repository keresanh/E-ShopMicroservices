package eshopBag.bagService.config;

import eshopBag.bagService.dto.OrderDto;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration class for kafka producer.
 *
 * This class defines all beans needed to send order messages
 * from the bag service to kafka.
 */
@Configuration
public class KafkaConfig {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${kafka.send.topic}")
    private String sendTopic;

    /**
     * Creates producer factory for sending {@link OrderDto} dto messages.
     * String serializer is used for the message key.
     * json serializer is used for the message value.
     *
     * @return configured Kafka producer factory
     */
    @Bean
    public ProducerFactory<String, OrderDto> producerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(config);
    }

    /**
     * Creates kafka template for sending {@link OrderDto} dto messages.
     *
     * This template is used in the service layer to publish messages to kafka.
     * @return configured Kafka template
     */
    @Bean
    public KafkaTemplate<String, OrderDto> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    /**
     * Creates kafka topic for order messages.
     *
     * The topic name is taken from application properties.
     * @return configured Kafka topic
     */
    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name(sendTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}