package com.flightservice.service;

import com.flightservice.client.ReferenceServiceClient;
import com.flightservice.dto.request.RouteRequest;
import com.flightservice.dto.response.RouteResponse;
import com.flightservice.entity.Route;
import com.flightservice.event.RouteEventPublisher;
import com.flightservice.exception.BusinessException;
import com.flightservice.exception.DuplicateResourceException;
import com.flightservice.exception.ResourceNotFoundException;
import com.flightservice.mapper.RouteMapper;
import com.flightservice.repository.RouteRepository;
import com.flightservice.service.cache.ReferenceDataCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Route Service - Business logic for route operations
 *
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
    private final ReferenceDataCacheService cacheService;

    // ===================== CREATE OPERATIONS =====================

    /**
     * Creates a new route with validation
     */
    @Transactional
    @CacheEvict(value = "routes", allEntries = true)
    public RouteResponse createRoute(RouteRequest request) {
        log.info("Creating route: {}", request.getName());

        validateRouteRequest(request);
        validateAirportReferences(request);

        try {
            Route route = routeMapper.toEntity(request);
            Route savedRoute = routeRepository.save(route);

            // Publish event outside transaction
            publishRouteCreatedAsync(savedRoute);

            RouteResponse response = routeMapper.toResponse(savedRoute);
            enrichRouteResponse(response, savedRoute);

            log.info("Successfully created route with ID: {}", savedRoute.getId());
            return response;

        } catch (DataIntegrityViolationException e) {
            log.warn("Data integrity violation while creating route: {}", e.getMessage());

            if (e.getMessage().contains("name") || e.getMessage().contains("idx_route_name")) {
                throw new DuplicateResourceException("Route with name '" + request.getName() + "' already exists");
            }

            throw new BusinessException("An error occurred while creating route");
        }
    }

    // ===================== UPDATE OPERATIONS =====================

    /**
     * Updates an existing route
     */
    @Transactional
    @CacheEvict(value = "routes", allEntries = true)
    public RouteResponse updateRoute(Long id, RouteRequest request) {
        log.info("Updating route with ID: {}", id);

        Route existingRoute = findRouteById(id);
        validateRouteRequest(request);

        // Only validate airports if they changed
        if (hasAirportChanges(request, existingRoute)) {
            validateAirportReferences(request);
        }

        try {
            routeMapper.updateEntity(request, existingRoute);
            Route updatedRoute = routeRepository.save(existingRoute);

            // Publish event outside transaction
            publishRouteUpdatedAsync(updatedRoute);

            RouteResponse response = routeMapper.toResponse(updatedRoute);
            enrichRouteResponse(response, updatedRoute);

            log.info("Successfully updated route with ID: {}", id);
            return response;

        } catch (DataIntegrityViolationException e) {
            log.warn("Data integrity violation while updating route: {}", e.getMessage());

            if (e.getMessage().contains("name") || e.getMessage().contains("idx_route_name")) {
                throw new DuplicateResourceException("Route with name '" + request.getName() + "' already exists");
            }

            throw new BusinessException("An error occurred while updating route");
        }
    }

    /**
     * Soft deletes a route
     */
    @Transactional
    @CacheEvict(value = "routes", allEntries = true)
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

        log.info("Successfully deleted route with ID: {}", id);
    }

    // ===================== READ OPERATIONS =====================

    /**
     * Gets route by ID with computed fields
     */
    public RouteResponse getRouteById(Long id) {
        log.debug("Retrieving route with ID: {}", id);

        Route route = findRouteById(id);
        RouteResponse response = routeMapper.toResponse(route);
        enrichRouteResponse(response, route);

        return response;
    }

    /**
     * Gets all active routes with pagination
     */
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
     */
    @Cacheable(value = "routes", key = "'between:' + #originAirportId + ':' + #destinationAirportId")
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

        return getRoutesBetweenAirports(originAirportId, destinationAirportId)
                .stream()
                .filter(route -> isDirectRoute(route.getViaAirportIds()))
                .toList();
    }

    /**
     * Gets connecting routes between airports
     */
    public List<RouteResponse> getConnectingRoutes(Long originAirportId, Long destinationAirportId) {
        log.debug("Retrieving connecting routes between airports {} and {}", originAirportId, destinationAirportId);

        return getRoutesBetweenAirports(originAirportId, destinationAirportId)
                .stream()
                .filter(route -> !isDirectRoute(route.getViaAirportIds()))
                .toList();
    }

    /**
     * Searches routes by name
     */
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

    private void validateRouteRequest(RouteRequest request) {
        if (request.getOriginAirportId() != null &&
                request.getOriginAirportId().equals(request.getDestinationAirportId())) {
            throw new IllegalArgumentException("Origin and destination airports cannot be the same");
        }

        if (request.getViaAirportIds() != null) {
            if (request.getViaAirportIds().contains(request.getOriginAirportId()) ||
                    request.getViaAirportIds().contains(request.getDestinationAirportId())) {
                throw new IllegalArgumentException("Via airports cannot include origin or destination");
            }
        }
    }

    private void validateAirportReferences(RouteRequest request) {
        // Simple existence check - detailed validation in background
        try {
            // Check origin airport
            var origin = referenceServiceClient.getAirportById(request.getOriginAirportId());
            if (origin.isEmpty()) {
                throw new IllegalArgumentException("Origin airport not found: " + request.getOriginAirportId());
            }

            // Check destination airport
            var destination = referenceServiceClient.getAirportById(request.getDestinationAirportId());
            if (destination.isEmpty()) {
                throw new IllegalArgumentException("Destination airport not found: " + request.getDestinationAirportId());
            }

            // Check via airports if present
            if (request.getViaAirportIds() != null) {
                for (Long viaAirportId : request.getViaAirportIds()) {
                    var viaAirport = referenceServiceClient.getAirportById(viaAirportId);
                    if (viaAirport.isEmpty()) {
                        throw new IllegalArgumentException("Via airport not found: " + viaAirportId);
                    }
                }
            }

        } catch (Exception e) {
            log.warn("Airport validation failed: {}", e.getMessage());
            throw new IllegalArgumentException("Airport validation failed: " + e.getMessage());
        }
    }

    private boolean hasAirportChanges(RouteRequest request, Route existingRoute) {
        return !request.getOriginAirportId().equals(existingRoute.getOriginAirportId()) ||
                !request.getDestinationAirportId().equals(existingRoute.getDestinationAirportId()) ||
                !java.util.Objects.equals(request.getViaAirportIds(), existingRoute.getViaAirportIds());
    }

    private void enrichRouteResponse(RouteResponse response, Route route) {
        // Set computed fields
        response.setIsDirectRoute(isDirectRoute(route.getViaAirportIds()));
        response.setSegmentCount(getSegmentCount(route));
        response.setAllAirportIds(getAllAirportIdsInOrder(route));
        response.setFlightCount((long) route.getFlights().size());
    }

    // ===================== ASYNC EVENT PUBLISHING =====================

    private void publishRouteCreatedAsync(Route route) {
        // Will be called after transaction commit
        eventPublisher.publishRouteCreated(route);
    }

    private void publishRouteUpdatedAsync(Route route) {
        eventPublisher.publishRouteUpdated(route);
    }

    private void publishRouteDeletedAsync(Route route) {
        eventPublisher.publishRouteDeleted(route);
    }
}