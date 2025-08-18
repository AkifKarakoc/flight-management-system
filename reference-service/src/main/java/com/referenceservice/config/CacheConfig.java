package com.referenceservice.config;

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
 * Redis cache configuration for Reference Service.
 * Configures cache managers, TTL settings, and serialization for entities.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Cache names - v2 suffix eklendi eski cache conflict'i önlemek için
     */
    public static final String AIRPORTS_CACHE = "airports_v2";
    public static final String AIRLINES_CACHE = "airlines_v2";
    public static final String AIRCRAFT_CACHE = "aircraft_v2";
    public static final String USERS_CACHE = "users_v2";

    // Cache key pattern'leri aynı kalır
    public static final String CACHE_KEY_BY_ID = "#id";
    public static final String CACHE_KEY_BY_IATA = "'iata:' + #iata";
    public static final String CACHE_KEY_BY_ICAO = "'icao:' + #icao";
    public static final String CACHE_KEY_BY_REGISTRATION = "'registration:' + #registrationNumber";
    public static final String CACHE_KEY_ACTIVE_ALL = "'active:true'";
    public static final String CACHE_KEY_DROPDOWN = "'dropdown'";

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {

        // Basit serialization - guaranteed çalışır
        RedisCacheConfiguration defaultCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(1))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new JdkSerializationRedisSerializer()))
                .disableCachingNullValues();

        // Specific cache configurations
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        cacheConfigurations.put(AIRPORTS_CACHE, defaultCacheConfig.entryTtl(Duration.ofHours(4)));
        cacheConfigurations.put(AIRLINES_CACHE, defaultCacheConfig.entryTtl(Duration.ofHours(4)));
        cacheConfigurations.put(AIRCRAFT_CACHE, defaultCacheConfig.entryTtl(Duration.ofHours(2)));
        cacheConfigurations.put(USERS_CACHE, defaultCacheConfig.entryTtl(Duration.ofMinutes(30)));

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(defaultCacheConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
}