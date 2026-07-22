package eshopProduct.productService.config;

import com.hazelcast.config.Config;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.spring.cache.HazelcastCacheManager;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for hazelcast caching.
 *
 * This class enables cache support in spring and creates
 * hazelcast cache manager for the product service.
 */
@Configuration
@EnableCaching
public class HazelcastConfig {

    @Bean
    public HazelcastInstance hazelcastInstance() {
        return Hazelcast.newHazelcastInstance(new Config());
    }

    /**
     * Creates spring cache manager based on hazelcast.
     *
     * @param hazelcastInstance hazelcast instance used for cache storage
     * @return cache manager bean
     */
    @Bean(name = "cacheManager")
    public CacheManager cacheManager(HazelcastInstance hazelcastInstance) {
        return new HazelcastCacheManager(hazelcastInstance);
    }
}