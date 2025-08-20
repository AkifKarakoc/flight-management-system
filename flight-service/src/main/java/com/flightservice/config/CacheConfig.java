package com.flightservice.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis cache configuration for Flight Service.
 * Configures cache managers, TTL settings, and serialization for flight and route entities.
 *
 * @author Flight Service Team
 * @version 1.0
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Cache names - v2 suffix for cache versioning
     */
    public static final String FLIGHTS_CACHE = "flights_v2";
    public static final String ROUTES_CACHE = "routes_v2";

    // Cache key patterns
    public static final String CACHE_KEY_BY_ID = "#id";
    public static final String CACHE_KEY_BY_FLIGHT_NUMBER = "'flight:' + #flightNumber";
    public static final String CACHE_KEY_BY_ROUTE_NAME = "'route:' + #routeName";
    public static final String CACHE_KEY_ACTIVE_ALL = "'active:true'";
    public static final String CACHE_KEY_BY_DATE = "'date:' + #date";
    public static final String CACHE_KEY_DROPDOWN = "'dropdown'";
    public static final String CACHE_KEY_PAGINATED = "'page:' + #pageable.pageNumber + ':' + #pageable.pageSize";
    public static final String CACHE_KEY_BETWEEN_AIRPORTS = "'between:' + #originAirportId + ':' + #destinationAirportId";

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {

        // Basic serialization configuration
        RedisCacheConfiguration defaultCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(1))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new JdkSerializationRedisSerializer()));

        // Different TTL for different cache types
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // Flights cache - shorter TTL due to frequent updates
        cacheConfigurations.put(FLIGHTS_CACHE, defaultCacheConfig
                .entryTtl(Duration.ofMinutes(30)));
        
        // Routes cache - longer TTL as routes change less frequently
        cacheConfigurations.put(ROUTES_CACHE, defaultCacheConfig
                .entryTtl(Duration.ofHours(2)));

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(defaultCacheConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
}