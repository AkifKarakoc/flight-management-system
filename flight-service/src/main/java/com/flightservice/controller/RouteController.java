package com.flightservice.controller;

import com.flightservice.dto.request.RouteRequest;
import com.flightservice.dto.response.RouteResponse;
import com.flightservice.service.RouteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Route Controller - REST API for route operations
 * Follows reference service pattern:
 * - Clean endpoint design
 * - Proper HTTP methods and status codes
 * - Validation via @Valid
 * - Consistent logging
 *
 * @author FMS Team
 * @version 2.0.0
 */
@RestController
@RequestMapping("/api/v1/routes")
@RequiredArgsConstructor
@Slf4j
public class RouteController {

    private final RouteService routeService;

    // ===================== CREATE OPERATIONS =====================

    /**
     * Creates a new route
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<RouteResponse> createRoute(@Valid @RequestBody RouteRequest request) {
        log.info("Received request to create route: {}", request.getName());

        RouteResponse response = routeService.createRoute(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ===================== UPDATE OPERATIONS =====================

    /**
     * Updates an existing route
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<RouteResponse> updateRoute(
            @PathVariable Long id,
            @Valid @RequestBody RouteRequest request) {

        log.info("Received request to update route with ID: {}", id);

        RouteResponse response = routeService.updateRoute(id, request);
        return ResponseEntity.ok(response);
    }

    // ===================== READ OPERATIONS =====================

    /**
     * Gets route by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<RouteResponse> getRouteById(@PathVariable Long id) {
        log.debug("Received request to get route with ID: {}", id);

        RouteResponse response = routeService.getRouteById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets all routes with pagination
     */
    @GetMapping
    public ResponseEntity<Page<RouteResponse>> getAllRoutes(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        log.debug("Received request to get all routes with pagination");

        Page<RouteResponse> response = routeService.getAllRoutes(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Searches routes by keyword
     */
    @GetMapping("/search")
    public ResponseEntity<Page<RouteResponse>> searchRoutes(
            @RequestParam String q,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        log.debug("Received request to search routes with keyword: {}", q);

        Page<RouteResponse> response = routeService.searchRoutes(q, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets routes between specific airports
     */
    @GetMapping("/between-airports")
    public ResponseEntity<List<RouteResponse>> getRoutesBetweenAirports(
            @RequestParam Long originAirportId,
            @RequestParam Long destinationAirportId) {

        log.debug("Received request to get routes between airports {} and {}",
                originAirportId, destinationAirportId);

        List<RouteResponse> response = routeService.getRoutesBetweenAirports(
                originAirportId, destinationAirportId);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets direct routes between airports
     */
    @GetMapping("/direct")
    public ResponseEntity<List<RouteResponse>> getDirectRoutes(
            @RequestParam Long originAirportId,
            @RequestParam Long destinationAirportId) {

        log.debug("Received request to get direct routes between airports {} and {}",
                originAirportId, destinationAirportId);

        List<RouteResponse> response = routeService.getDirectRoutes(
                originAirportId, destinationAirportId);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets connecting routes between airports
     */
    @GetMapping("/connecting")
    public ResponseEntity<List<RouteResponse>> getConnectingRoutes(
            @RequestParam Long originAirportId,
            @RequestParam Long destinationAirportId) {

        log.debug("Received request to get connecting routes between airports {} and {}",
                originAirportId, destinationAirportId);

        List<RouteResponse> response = routeService.getConnectingRoutes(
                originAirportId, destinationAirportId);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets most popular routes
     */
    @GetMapping("/popular")
    public ResponseEntity<List<RouteResponse>> getMostPopularRoutes(
            @RequestParam(defaultValue = "10") int limit) {

        log.debug("Received request to get {} most popular routes", limit);

        List<RouteResponse> response = routeService.getMostPopularRoutes(limit);
        return ResponseEntity.ok(response);
    }

    /**
     * Checks if route exists between airports
     */
    @GetMapping("/exists")
    public ResponseEntity<Boolean> routeExists(
            @RequestParam Long originAirportId,
            @RequestParam Long destinationAirportId) {

        log.debug("Received request to check if route exists between airports {} and {}",
                originAirportId, destinationAirportId);

        boolean exists = routeService.routeExists(originAirportId, destinationAirportId);
        return ResponseEntity.ok(exists);
    }

    // ===================== DELETE OPERATIONS =====================

    /**
     * Soft deletes a route
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<Void> deleteRoute(@PathVariable Long id) {
        log.info("Received request to delete route with ID: {}", id);

        routeService.deleteRoute(id);
        return ResponseEntity.noContent().build();
    }

    // ===================== CACHE OPERATIONS =====================

    /**
     * Warms up route caches for better frontend performance
     * Call this endpoint when user navigates to routes page
     */
    @PostMapping("/cache/warm-up")
    public ResponseEntity<String> warmUpCaches() {
        log.info("Received request to warm up route caches");
        
        try {
            routeService.warmUpRouteCaches();
            return ResponseEntity.ok("Route caches warming initiated successfully");
        } catch (Exception e) {
            log.error("Failed to initiate route cache warming: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Failed to initiate cache warming");
        }
    }

    /**
     * Warms up route caches for specific airport pairs
     */
    @PostMapping("/cache/warm-up/airports")
    public ResponseEntity<String> warmUpCachesForAirports(
            @RequestBody List<Long> popularAirportIds) {

        log.info("Received request to warm up route caches for {} airports", popularAirportIds.size());
        
        try {
            routeService.warmUpRouteCachesForAirports(popularAirportIds);
            return ResponseEntity.ok("Route airport pair caches warming initiated successfully");
        } catch (Exception e) {
            log.error("Failed to initiate route airport cache warming: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Failed to initiate airport cache warming");
        }
    }
}