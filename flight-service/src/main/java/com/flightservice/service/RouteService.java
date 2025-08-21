package com.flightservice.service;

import com.flightservice.client.ReferenceServiceClient;
import com.flightservice.dto.external.AirportDto;
import com.flightservice.dto.request.RouteRequest;
import com.flightservice.dto.response.RouteResponse;
import com.flightservice.entity.Route;
import com.flightservice.event.RouteEventPublisher;
import com.flightservice.exception.BusinessException;
import com.flightservice.exception.ResourceNotFoundException;
import com.flightservice.mapper.RouteMapper;
import com.flightservice.repository.RouteRepository;
import com.flightservice.util.ValidationUtils;
import com.flightservice.config.CacheConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import java.util.concurrent.CompletableFuture;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Route Service - Business logic for route operations
 * Follows reference service pattern:
 * - Simple validation logic
 * - Cache-friendly operations
 * - Business logic in service, not entity
 * - Minimal external service calls
 *
 * @author FMS Team
 * @version 2.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RouteService {

    private final RouteRepository routeRepository;
    private final RouteMapper routeMapper;
    private final ReferenceServiceClient referenceServiceClient;
    private final RouteEventPublisher eventPublisher;
    private final ValidationUtils validationUtils;
    private final CacheManager cacheManager;
    private final ApplicationContext applicationContext;

    // ===================== CREATE OPERATIONS =====================

    /**
     * Creates a new route with validation
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.ROUTES_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.ROUTES_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
    })
    public RouteResponse createRoute(RouteRequest request) {
        log.info("Creating route: {}", request.getName());

        // Validate using centralized validation utilities
        validationUtils.validateRouteNameUniqueness(request.getName());
        
        // IATA kodlarını ID'lere çevir
        RouteRequest enrichedRequest = enrichWithAirportIds(request);
        
        // Validate airports exist and are different
        validationUtils.validateAirportExists(enrichedRequest.getOriginAirportId());
        validationUtils.validateAirportExists(enrichedRequest.getDestinationAirportId());
        validationUtils.validateRouteAirportsAreDifferent(enrichedRequest.getOriginAirportId(), enrichedRequest.getDestinationAirportId());
        validationUtils.validateRouteUniqueness(enrichedRequest.getOriginAirportId(), enrichedRequest.getDestinationAirportId());
        
        // Via airports validation (if any)
        if (enrichedRequest.getViaAirportIds() != null && !enrichedRequest.getViaAirportIds().isEmpty()) {
            for (Long viaAirportId : enrichedRequest.getViaAirportIds()) {
                validationUtils.validateAirportExists(viaAirportId);
            }
        }
        
        // Basic route business rules validation
        validateRouteBusinessRules(request);

        Route route = routeMapper.toEntity(enrichedRequest);
        Route savedRoute = routeRepository.save(route);

        publishRouteCreatedAsync(savedRoute);

        // Clear route caches after transaction
        evictRouteCaches();

        RouteResponse response = routeMapper.toResponse(savedRoute);
        enrichRouteResponse(response, savedRoute);

        log.info("Successfully created route with ID: {} and name: {}", savedRoute.getId(), savedRoute.getName());
        return response;
    }

    // ===================== UPDATE OPERATIONS =====================

    /**
     * Updates an existing route
     */
    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = CacheConfig.ROUTES_CACHE, key = "#id"),
                    @CacheEvict(value = CacheConfig.ROUTES_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
                    @CacheEvict(value = CacheConfig.ROUTES_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
            },
            put = @CachePut(value = CacheConfig.ROUTES_CACHE, key = "#id")
    )
    public RouteResponse updateRoute(Long id, RouteRequest request) {
        log.info("Updating route with ID: {}", id);

        Route existingRoute = findRouteById(id);
        
        // Validate using centralized validation utilities for updates
        validationUtils.validateRouteNameUniquenessForUpdate(request.getName(), id);
        
        // IATA kodlarını ID'lere çevir
        RouteRequest enrichedRequest = enrichWithAirportIds(request);
        
        // Validate airports exist and are different  
        validationUtils.validateAirportExists(enrichedRequest.getOriginAirportId());
        validationUtils.validateAirportExists(enrichedRequest.getDestinationAirportId());
        validationUtils.validateRouteAirportsAreDifferent(enrichedRequest.getOriginAirportId(), enrichedRequest.getDestinationAirportId());
        
        // Via airports validation (if any)
        if (enrichedRequest.getViaAirportIds() != null && !enrichedRequest.getViaAirportIds().isEmpty()) {
            for (Long viaAirportId : enrichedRequest.getViaAirportIds()) {
                validationUtils.validateAirportExists(viaAirportId);
            }
        }
        
        // Basic route business rules validation
        validateRouteBusinessRules(request);

        routeMapper.updateEntity(enrichedRequest, existingRoute);
        Route updatedRoute = routeRepository.save(existingRoute);

        publishRouteUpdatedAsync(updatedRoute);

        // Clear route caches after transaction
        evictRouteCaches();

        RouteResponse response = routeMapper.toResponse(updatedRoute);
        enrichRouteResponse(response, updatedRoute);

        log.info("Successfully updated route with ID: {}", id);
        return response;
    }

    /**
     * Soft deletes a route
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.ROUTES_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.ROUTES_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.ROUTES_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
    })
    public void deleteRoute(Long id) {
        log.info("Deleting route with ID: {}", id);

        Route route = findRouteById(id);

        if (!route.getFlights().isEmpty()) {
            throw new BusinessException("Cannot delete route with existing flights");
        }

        route.setActive(false);
        routeRepository.save(route);

        // Publish event outside transaction
        publishRouteDeletedAsync(route);

        // Clear route caches after transaction
        evictRouteCaches();

        log.info("Successfully deleted route with ID: {}", id);
    }

    // ===================== READ OPERATIONS =====================

    /**
     * Gets route by ID with computed fields
     */
    @Cacheable(value = CacheConfig.ROUTES_CACHE, key = "#id")
    public RouteResponse getRouteById(Long id) {
        log.debug("Retrieving route with ID: {}", id);

        Route route = findRouteById(id);
        RouteResponse response = routeMapper.toResponse(route);
        enrichRouteResponse(response, route);

        return response;
    }

    /**
     * Gets all active routes with pagination
     * Strategic caching: Cache route entities, enrich after cache retrieval
     */
    @Cacheable(value = CacheConfig.ROUTES_CACHE, key = "'all:' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public Page<RouteResponse> getAllRoutes(Pageable pageable) {
        log.debug("Retrieving all active routes with pagination");

        return routeRepository.findByActiveTrue(pageable)
                .map(route -> {
                    RouteResponse response = routeMapper.toResponse(route);
                    enrichRouteResponse(response, route);
                    return response;
                });
    }

    /**
     * Gets routes between specific airports
     * Strategic caching: Cache route entities, enrich after cache retrieval
     */
    @Cacheable(value = CacheConfig.ROUTES_CACHE, key = "'between:' + #originAirportId + ':' + #destinationAirportId")
    public List<RouteResponse> getRoutesBetweenAirports(Long originAirportId, Long destinationAirportId) {
        log.debug("Retrieving routes between airports {} and {}", originAirportId, destinationAirportId);

        List<Route> routes = routeRepository.findByOriginAirportIdAndDestinationAirportIdAndActiveTrue(
                originAirportId, destinationAirportId);
        return routes.stream()
                .map(route -> {
                    RouteResponse response = routeMapper.toResponse(route);
                    enrichRouteResponse(response, route);
                    return response;
                })
                .toList();
    }

    /**
     * Gets direct routes between airports
     */
    public List<RouteResponse> getDirectRoutes(Long originAirportId, Long destinationAirportId) {
        log.debug("Retrieving direct routes between airports {} and {}", originAirportId, destinationAirportId);

        var proxy = getProxy(); // ✅ ApplicationContext'ten proxy al
        return proxy.getRoutesBetweenAirports(originAirportId, destinationAirportId) // Cache çalışır
                .stream()
                .filter(route -> isDirectRoute(route.getViaAirportIds()))
                .toList();
    }

    /**
     * Gets connecting routes between airports
     */
    public List<RouteResponse> getConnectingRoutes(Long originAirportId, Long destinationAirportId) {
        log.debug("Retrieving connecting routes between airports {} and {}", originAirportId, destinationAirportId);

        var proxy = getProxy(); // ✅ ApplicationContext'ten proxy al
        return proxy.getRoutesBetweenAirports(originAirportId, destinationAirportId) // Cache çalışır
                .stream()
                .filter(route -> !isDirectRoute(route.getViaAirportIds()))
                .toList();
    }

    /**
     * Searches routes by name
     */
    @Cacheable(value = CacheConfig.ROUTES_CACHE, key = "'search:' + #keyword + ':' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public Page<RouteResponse> searchRoutes(String keyword, Pageable pageable) {
        log.debug("Searching routes with keyword: {}", keyword);

        // Database level search - much more efficient
        Page<Route> routes = routeRepository.findByActiveAndNameContainingIgnoreCase(keyword, pageable);

        return routes.map(route -> {
            RouteResponse response = routeMapper.toResponse(route);
            enrichRouteResponse(response, route);
            return response;
        });
    }

    /**
     * Gets most popular routes by flight count
     */
    @Cacheable(value = CacheConfig.ROUTES_CACHE, key = "'popular:' + #limit")
    public List<RouteResponse> getMostPopularRoutes(int limit) {
        log.debug("Retrieving {} most popular routes", limit);

        List<Route> routes = routeRepository.findByActiveTrue();

        return routes.stream()
                .map(route -> {
                    RouteResponse response = routeMapper.toResponse(route);
                    enrichRouteResponse(response, route);
                    return response;
                })
                .sorted((r1, r2) -> Long.compare(r2.getFlightCount(), r1.getFlightCount()))
                .limit(limit)
                .toList();
    }

    /**
     * Checks if route exists between airports
     */
    public boolean routeExists(Long originAirportId, Long destinationAirportId) {
        return routeRepository.existsByOriginAirportIdAndDestinationAirportIdAndActiveTrue(
                originAirportId, destinationAirportId);
    }

    // ===================== BUSINESS LOGIC METHODS =====================

    /**
     * Checks if route is direct (moved from entity)
     */
    public boolean isDirectRoute(List<Long> viaAirportIds) {
        return viaAirportIds == null || viaAirportIds.isEmpty();
    }

    /**
     * Gets all airport IDs in route order (moved from entity)
     */
    public List<Long> getAllAirportIdsInOrder(Route route) {
        List<Long> allAirports = new java.util.ArrayList<>();
        allAirports.add(route.getOriginAirportId());
        if (route.getViaAirportIds() != null) {
            allAirports.addAll(route.getViaAirportIds());
        }
        allAirports.add(route.getDestinationAirportId());
        return allAirports;
    }

    /**
     * Gets route segment count (moved from entity)
     */
    public int getSegmentCount(Route route) {
        return (route.getViaAirportIds() != null ? route.getViaAirportIds().size() : 0) + 1;
    }

    // ===================== PRIVATE HELPER METHODS =====================

    private Route findRouteById(Long id) {
        return routeRepository.findById(id)
                .filter(Route::getActive)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found with ID: " + id));
    }

    /**
     * Validates route business rules (IATA codes format, via airports logic, etc.)
     */
    private void validateRouteBusinessRules(RouteRequest request) {
        // Via airports business rule validation (IATA kodları ile)
        if (request.getViaAirportIatas() != null) {
            if (request.getViaAirportIatas().contains(request.getOriginAirportIata()) ||
                request.getViaAirportIatas().contains(request.getDestinationAirportIata())) {
                throw new IllegalArgumentException("Via airports cannot include origin or destination");
            }
        }

        // Direct flight consistency validation
        if (Boolean.TRUE.equals(request.getIsDirectFlight()) && 
            request.getViaAirportIatas() != null && !request.getViaAirportIatas().isEmpty()) {
            throw new IllegalArgumentException("Direct flights cannot have via airports");
        }

        // Built-in validation
        if (!request.isValid()) {
            throw new IllegalArgumentException("Invalid route configuration");
        }
    }

    private void enrichRouteResponse(RouteResponse response, Route route) {
        // Set computed fields
        response.setIsDirectRoute(isDirectRoute(route.getViaAirportIds()));
        response.setSegmentCount(getSegmentCount(route));
        response.setAllAirportIds(getAllAirportIdsInOrder(route));
        response.setFlightCount((long) route.getFlights().size());
        // Airport bilgilerini doldur
        response.setOriginAirport(
                referenceServiceClient.getAirportById(route.getOriginAirportId()).orElse(null)
        );
        response.setDestinationAirport(
                referenceServiceClient.getAirportById(route.getDestinationAirportId()).orElse(null)
        );
        if (route.getViaAirportIds() != null && !route.getViaAirportIds().isEmpty()) {
            List<AirportDto> viaAirportDtos = route.getViaAirportIds().stream()
                    .map(id -> referenceServiceClient.getAirportById(id).orElse(null))
                    .toList();
            response.setViaAirports(viaAirportDtos);
        } else {
            response.setViaAirports(List.of());
        }
    }

    private RouteRequest enrichWithAirportIds(RouteRequest request) {
        // Origin airport ID'sini al
        var originAirport = referenceServiceClient.getAirportByIata(request.getOriginAirportIata())
                .orElseThrow(() -> new IllegalArgumentException("Origin airport not found: " + request.getOriginAirportIata()));

        // Destination airport ID'sini al
        var destinationAirport = referenceServiceClient.getAirportByIata(request.getDestinationAirportIata())
                .orElseThrow(() -> new IllegalArgumentException("Destination airport not found: " + request.getDestinationAirportIata()));

        // Via airport ID'lerini al (eğer varsa)
        List<Long> viaAirportIds = null;
        if (Boolean.FALSE.equals(request.getIsDirectFlight()) && request.getViaAirportIatas() != null) {
            viaAirportIds = request.getViaAirportIatas().stream()
                    .map(iata -> referenceServiceClient.getAirportByIata(iata)
                            .orElseThrow(() -> new IllegalArgumentException("Via airport not found: " + iata)))
                    .map(AirportDto::getId)
                    .toList();
        }

        // ID'leri request'e set et
        request.setOriginAirportId(originAirport.getId());
        request.setDestinationAirportId(destinationAirport.getId());
        request.setViaAirportIds(viaAirportIds);

        return request;
    }

    /**
     * Intelligently evicts route caches after route operations
     */
    private void evictRouteCaches() {
        try {
            var cache = cacheManager.getCache(CacheConfig.ROUTES_CACHE);
            if (cache != null) {
                // Clear all route caches - similar approach to FlightService
                // In production, you might want to implement pattern-based eviction
                cache.clear();
                log.debug("Evicted route caches after route operation");
            }
        } catch (Exception e) {
            log.warn("Failed to evict route caches: {}", e.getMessage());
        }
    }

    // ===================== CACHE WARMING =====================

    /**
     * Warms up route caches proactively for better frontend performance
     * Call this method when user navigates to routes page
     */
    public void warmUpRouteCaches() {
        log.debug("Warming up route caches...");
        try {
            var defaultPageable = PageRequest.of(0, 20);
            var page2 = PageRequest.of(1, 20);
            var page3 = PageRequest.of(2, 20);

            CompletableFuture.runAsync(() -> {
                try {
                    var proxy = getProxy();
                    proxy.getAllRoutes(defaultPageable);
                    proxy.getAllRoutes(page2);
                    proxy.getAllRoutes(page3);
                    log.debug("Route pagination cache warmed up successfully");
                } catch (Exception e) {
                    log.warn("Failed to warm up route pagination cache: {}", e.getMessage());
                }
            });

            CompletableFuture.runAsync(() -> {
                try {
                    var proxy = getProxy();
                    proxy.getMostPopularRoutes(10);
                    log.debug("Popular routes cache warmed up successfully");
                } catch (Exception e) {
                    log.warn("Failed to warm up popular routes cache: {}", e.getMessage());
                }
            });

        } catch (Exception e) {
            log.error("Failed to initiate route cache warming: {}", e.getMessage());
        }
    }

    /**
     * Warms up route caches for specific airport pairs
     * Useful for route search queries
     */
    public void warmUpRouteCachesForAirports(List<Long> popularAirportIds) {
        log.debug("Warming up route caches for popular airports");

        CompletableFuture.runAsync(() -> {
            try {
                var proxy = getProxy();

                // Warm up popular airport pair combinations
                for (int i = 0; i < Math.min(popularAirportIds.size(), 5); i++) {
                    for (int j = i + 1; j < Math.min(popularAirportIds.size(), 5); j++) {
                        Long originId = popularAirportIds.get(i);
                        Long destId = popularAirportIds.get(j);

                        proxy.getRoutesBetweenAirports(originId, destId);
                        proxy.getDirectRoutes(originId, destId);
                        proxy.getConnectingRoutes(originId, destId);
                    }
                }

                log.debug("Route airport pair caches warmed up successfully");
            } catch (Exception e) {
                log.warn("Failed to warm up route airport pair caches: {}", e.getMessage());
            }
        });
    }

    // ===================== ASYNC EVENT PUBLISHING =====================

    private void publishRouteCreatedAsync(Route route) {
        // Will be called after transaction commit
        eventPublisher.publishRouteCreated(route);
    }

    private RouteService getProxy() {
        return applicationContext.getBean(RouteService.class);
    }

    private void publishRouteUpdatedAsync(Route route) {
        eventPublisher.publishRouteUpdated(route);
    }

    private void publishRouteDeletedAsync(Route route) {
        eventPublisher.publishRouteDeleted(route);
    }
}