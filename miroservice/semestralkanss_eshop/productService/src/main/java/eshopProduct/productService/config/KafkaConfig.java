package eshopProduct.productService.config;

import eshopProduct.productService.dto.OrderDto;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration class for kafka consumer.
 *
 * This class defines beans needed by product service to receive
 * order messages from kafka.
 */
@Configuration
public class KafkaConfig {

    /**
     * Address of the kafka server.
     * The value is loaded from application properties.
     */
    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;

    /**
     * Creates consumer factory for reading order dto messages from kafka.
     *
     * String deserializer is used for message keys.
     * JSON deserializer is used for message values.
     *
     * @return consumer factory for order dto messages
     */
    @Bean
    public ConsumerFactory<String, OrderDto> consumerFactory() {
        JsonDeserializer<OrderDto> deserializer = new JsonDeserializer<>(OrderDto.class);

        // allows deserialization of dto classes from kafka messages
        deserializer.addTrustedPackages("*");

        // type headers are not used because producer sends json without type information
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> config = new HashMap<>();

        // kafka server address
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);

        // consumer group id for product service
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "product-service");

        // if there is no saved offset, messages are read from the beginning
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        // deserializer for kafka message key
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        return new DefaultKafkaConsumerFactory<>(
                config,
                new StringDeserializer(),
                deserializer
        );
    }

    /**
     * Creates kafka listener container factory.
     *
     * This factory is used by methods annotated with @KafkaListener
     * to receive order dto messages from kafka.
     *
     * @return kafka listener container factory
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, OrderDto> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, OrderDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(consumerFactory());

        return factory;
    }
}
