package com.flightservice.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis Configuration for distributed caching
 * Configures Redis connection, serialization, and RedisTemplate
 * for high-performance reference data caching across flight operations.
 * Key Features:
 * - JSON serialization for complex objects
 * - String key serialization for readability
 * - Jackson ObjectMapper with Java 8 time support
 * - Connection pooling via Lettuce driver
 *
 * @author FMS Team
 * @version 1.0.0
 */
@Configuration
public class RedisConfig {

    @Value("${cache.redis.key-prefix:flight-service:}")
    private String keyPrefix;

    /**
     * Creates Redis connection factory with Lettuce driver
     * Lettuce provides connection pooling and better performance than Jedis
     *
     * @return RedisConnectionFactory configured for production use
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        return new LettuceConnectionFactory();
    }

    /**
     * Creates RedisTemplate with optimized serialization
     * Key Design Decisions:
     * - String keys for readability and debugging
     * - JSON values for complex object storage
     * - Jackson with Java 8 time module for LocalDateTime support
     * - Key prefix for namespace isolation
     *
     * @param connectionFactory Redis connection factory
     * @return Configured RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Configure Jackson ObjectMapper for JSON serialization
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL);
        objectMapper.registerModule(new JavaTimeModule()); // Java 8 time support
        objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Configure JSON serializer - Yeni yöntem
        Jackson2JsonRedisSerializer<Object> jsonSerializer = new Jackson2JsonRedisSerializer<>(objectMapper, Object.class);

        // Configure string serializer for keys
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        // Set serializers
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        // Enable transaction support
        template.setEnableTransactionSupport(true);

        template.afterPropertiesSet();
        return template;
    }

    /**
     * Gets the configured key prefix for cache namespacing
     *
     * @return Key prefix string
     */
    public String getKeyPrefix() {
        return keyPrefix;
    }

    /**
     * Generates cache key with prefix and category
     *
     * @param category cache category (airlines, airports, aircraft)
     * @param identifier unique identifier
     * @return Formatted cache key
     */
    public static String generateCacheKey(String prefix, String category, String identifier) {
        return prefix + category + ":" + identifier;
    }

    /**
     * Generates cache key for all items in a category
     *
     * @param category cache category
     * @return Formatted cache key for all items
     */
    public static String generateAllItemsKey(String prefix, String category) {
        return prefix + category + ":all";
    }
}