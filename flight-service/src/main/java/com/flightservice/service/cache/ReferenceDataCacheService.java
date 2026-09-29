package com.flightservice.service.cache;

import com.flightservice.dto.external.AircraftDto;
import com.flightservice.dto.external.AirlineDto;
import com.flightservice.dto.external.AirportDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Reference Data Cache Service - Simple Redis wrapper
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

    @Value("${cache.redis.ttl.reference-data:7200}")
    private long ttlSeconds;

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

    // ===================== CACHE READ/WRITE OPERATIONS =====================

    public Optional<AirlineDto> getAirline(Long airlineId) {
        try {
            Object value = redisTemplate.opsForValue().get(generateKey("airline", airlineId.toString()));
            return value instanceof AirlineDto dto ? Optional.of(dto) : Optional.empty();
        } catch (Exception e) {
            log.warn("Failed to read airline cache for ID {}: {}", airlineId, e.getMessage());
            return Optional.empty();
        }
    }

    public void putAirline(Long airlineId, AirlineDto airline) {
        try {
            redisTemplate.opsForValue().set(generateKey("airline", airlineId.toString()), airline, ttlSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Failed to write airline cache for ID {}: {}", airlineId, e.getMessage());
        }
    }

    public Optional<AirportDto> getAirport(Long airportId) {
        try {
            Object value = redisTemplate.opsForValue().get(generateKey("airport", airportId.toString()));
            return value instanceof AirportDto dto ? Optional.of(dto) : Optional.empty();
        } catch (Exception e) {
            log.warn("Failed to read airport cache for ID {}: {}", airportId, e.getMessage());
            return Optional.empty();
        }
    }

    public void putAirport(Long airportId, AirportDto airport) {
        try {
            redisTemplate.opsForValue().set(generateKey("airport", airportId.toString()), airport, ttlSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Failed to write airport cache for ID {}: {}", airportId, e.getMessage());
        }
    }

    public Optional<AircraftDto> getAircraft(Long aircraftId) {
        try {
            Object value = redisTemplate.opsForValue().get(generateKey("aircraft", aircraftId.toString()));
            return value instanceof AircraftDto dto ? Optional.of(dto) : Optional.empty();
        } catch (Exception e) {
            log.warn("Failed to read aircraft cache for ID {}: {}", aircraftId, e.getMessage());
            return Optional.empty();
        }
    }

    public void putAircraft(Long aircraftId, AircraftDto aircraft) {
        try {
            redisTemplate.opsForValue().set(generateKey("aircraft", aircraftId.toString()), aircraft, ttlSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Failed to write aircraft cache for ID {}: {}", aircraftId, e.getMessage());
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