package com.flightservice.service.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Reference Data Cache Service - Simple Redis wrapper
 *
 * Handles cache invalidation for reference data changes.
 * Keeps cache strategy simple and efficient following KISS principles.
 *
 * @author FMS Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReferenceDataCacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${cache.redis.key-prefix}")
    private String keyPrefix;

    // Cache TTL values (in seconds)
    private static final long AIRLINE_TTL = 14400; // 4 hours
    private static final long AIRPORT_TTL = 14400; // 4 hours
    private static final long AIRCRAFT_TTL = 7200; // 2 hours

    // ===================== AIRLINE CACHE OPERATIONS =====================

    /**
     * Invalidates specific airline from cache
     */
    public void invalidateAirlineById(Long airlineId) {
        try {
            String key = generateKey("airline", airlineId.toString());
            redisTemplate.delete(key);
            log.debug("Invalidated airline cache for ID: {}", airlineId);
        } catch (Exception e) {
            log.warn("Failed to invalidate airline cache for ID {}: {}", airlineId, e.getMessage());
        }
    }

    /**
     * Invalidates all airline cache entries
     */
    public void invalidateAirlineCache() {
        try {
            String pattern = generateKey("airline", "*");
            invalidateCachePattern(pattern);
            log.debug("Invalidated all airline cache entries");
        } catch (Exception e) {
            log.warn("Failed to invalidate airline cache: {}", e.getMessage());
        }
    }

    /**
     * Caches airline data
     */
    public void cacheAirline(Long airlineId, Object airlineData) {
        try {
            String key = generateKey("airline", airlineId.toString());
            redisTemplate.opsForValue().set(key, airlineData, AIRLINE_TTL, TimeUnit.SECONDS);
            log.debug("Cached airline data for ID: {}", airlineId);
        } catch (Exception e) {
            log.warn("Failed to cache airline data for ID {}: {}", airlineId, e.getMessage());
        }
    }

    // ===================== AIRPORT CACHE OPERATIONS =====================

    /**
     * Invalidates specific airport from cache
     */
    public void invalidateAirportById(Long airportId) {
        try {
            String key = generateKey("airport", airportId.toString());
            redisTemplate.delete(key);
            log.debug("Invalidated airport cache for ID: {}", airportId);
        } catch (Exception e) {
            log.warn("Failed to invalidate airport cache for ID {}: {}", airportId, e.getMessage());
        }
    }

    /**
     * Invalidates all airport cache entries
     */
    public void invalidateAirportCache() {
        try {
            String pattern = generateKey("airport", "*");
            invalidateCachePattern(pattern);
            log.debug("Invalidated all airport cache entries");
        } catch (Exception e) {
            log.warn("Failed to invalidate airport cache: {}", e.getMessage());
        }
    }

    /**
     * Caches airport data
     */
    public void cacheAirport(Long airportId, Object airportData) {
        try {
            String key = generateKey("airport", airportId.toString());
            redisTemplate.opsForValue().set(key, airportData, AIRPORT_TTL, TimeUnit.SECONDS);
            log.debug("Cached airport data for ID: {}", airportId);
        } catch (Exception e) {
            log.warn("Failed to cache airport data for ID {}: {}", airportId, e.getMessage());
        }
    }

    // ===================== AIRCRAFT CACHE OPERATIONS =====================

    /**
     * Invalidates specific aircraft from cache
     */
    public void invalidateAircraftById(Long aircraftId) {
        try {
            String key = generateKey("aircraft", aircraftId.toString());
            redisTemplate.delete(key);
            log.debug("Invalidated aircraft cache for ID: {}", aircraftId);
        } catch (Exception e) {
            log.warn("Failed to invalidate aircraft cache for ID {}: {}", aircraftId, e.getMessage());
        }
    }

    /**
     * Invalidates all aircraft cache entries
     */
    public void invalidateAircraftCache() {
        try {
            String pattern = generateKey("aircraft", "*");
            invalidateCachePattern(pattern);
            log.debug("Invalidated all aircraft cache entries");
        } catch (Exception e) {
            log.warn("Failed to invalidate aircraft cache: {}", e.getMessage());
        }
    }

    /**
     * Caches aircraft data
     */
    public void cacheAircraft(Long aircraftId, Object aircraftData) {
        try {
            String key = generateKey("aircraft", aircraftId.toString());
            redisTemplate.opsForValue().set(key, aircraftData, AIRCRAFT_TTL, TimeUnit.SECONDS);
            log.debug("Cached aircraft data for ID: {}", aircraftId);
        } catch (Exception e) {
            log.warn("Failed to cache aircraft data for ID {}: {}", aircraftId, e.getMessage());
        }
    }

    // ===================== UTILITY METHODS =====================

    /**
     * Retrieves data from cache
     */
    public Object getFromCache(String category, String identifier) {
        try {
            String key = generateKey(category, identifier);
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            String key = generateKey(category, identifier);
            log.warn("Failed to get data from cache for {}: {}", key, e.getMessage());
            return null;
        }
    }

    /**
     * Checks if cache contains specific key
     */
    public boolean hasKey(String category, String identifier) {
        try {
            String key = generateKey(category, identifier);
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.warn("Failed to check cache key existence: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Clears all flight-service cache entries
     */
    public void clearAllCache() {
        try {
            String pattern = keyPrefix + "*";
            invalidateCachePattern(pattern);
            log.info("Cleared all flight-service cache entries");
        } catch (Exception e) {
            log.error("Failed to clear all cache: {}", e.getMessage());
        }
    }

    // ===================== PRIVATE HELPER METHODS =====================

    /**
     * Generates cache key with prefix
     */
    private String generateKey(String category, String identifier) {
        return keyPrefix + category + ":" + identifier;
    }

    /**
     * Invalidates cache entries matching pattern
     */
    private void invalidateCachePattern(String pattern) {
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.debug("Deleted {} cache entries matching pattern: {}", keys.size(), pattern);
            }
        } catch (Exception e) {
            log.warn("Failed to invalidate cache pattern {}: {}", pattern, e.getMessage());
        }
    }
}