package com.flightservice.controller;

import com.flightservice.dto.request.FlightRequest;
import com.flightservice.dto.response.FlightResponse;
import com.flightservice.enums.FlightStatus;
import com.flightservice.service.FlightService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Flight Controller - REST API for flight operations
 * Follows reference service pattern:
 * - Simple endpoint logic
 * - Validation handled by @Valid + service layer
 * - Clean response handling
 * - Proper HTTP status codes
 *
 * @author FMS Team
 * @version 2.0.0
 */
@RestController
@RequestMapping("/api/v1/flights")
@RequiredArgsConstructor
@Slf4j
public class FlightController {

    private final FlightService flightService;

    // ===================== CREATE OPERATIONS =====================
    /**
     * Creates a new flight
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<FlightResponse> createFlight(@Valid @RequestBody FlightRequest request) {
        log.info("Received request to create flight: {}", request.getFlightNumber());

        FlightResponse response = flightService.createFlight(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ===================== UPDATE OPERATIONS =====================

    /**
     * Updates an existing flight
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<FlightResponse> updateFlight(
            @PathVariable Long id,
            @Valid @RequestBody FlightRequest request) {

        log.info("Received request to update flight with ID: {}", id);

        FlightResponse response = flightService.updateFlight(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Updates flight status
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<FlightResponse> updateFlightStatus(
            @PathVariable Long id,
            @RequestParam FlightStatus status) {

        log.info("Received request to update flight status for ID: {} to {}", id, status);

        FlightResponse response = flightService.updateFlightStatus(id, status);
        return ResponseEntity.ok(response);
    }

    // ===================== READ OPERATIONS =====================

    /**
     * Gets flight by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<FlightResponse> getFlightById(@PathVariable Long id) {
        log.debug("Received request to get flight with ID: {}", id);

        FlightResponse response = flightService.getFlightById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets all flights with pagination
     */
    @GetMapping
    public ResponseEntity<Page<FlightResponse>> getAllFlights(
            @PageableDefault(size = 20, sort = "scheduledDeparture") Pageable pageable) {

        log.debug("Received request to get all flights with pagination");

        Page<FlightResponse> response = flightService.getAllFlights(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets flights by date
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<Page<FlightResponse>> getFlightsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @PageableDefault(size = 20, sort = "scheduledDeparture") Pageable pageable) {

        log.debug("Received request to get flights for date: {}", date);

        Page<FlightResponse> response = flightService.getFlightsByDate(date, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets flights by date range with optional airline filter
     */
    @GetMapping("/date-range")
    public ResponseEntity<Page<FlightResponse>> getFlightsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long airlineId,
            @PageableDefault(size = 20, sort = "scheduledDeparture") Pageable pageable) {

        log.debug("Received request to get flights between {} and {} for airline {}",
                startDate, endDate, airlineId);

        Page<FlightResponse> response = flightService.getFlightsByDateRange(
                startDate, endDate, airlineId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets flights by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<FlightResponse>> getFlightsByStatus(
            @PathVariable FlightStatus status,
            @PageableDefault(size = 20, sort = "scheduledDeparture") Pageable pageable) {

        log.debug("Received request to get flights with status: {}", status);

        Page<FlightResponse> response = flightService.getFlightsByStatus(status, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Checks if flight exists
     */
    @GetMapping("/exists")
    public ResponseEntity<Boolean> flightExists(
            @RequestParam String flightNumber,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        log.debug("Received request to check if flight {} exists for date {}", flightNumber, date);

        boolean exists = flightService.flightExists(flightNumber, date);
        return ResponseEntity.ok(exists);
    }

    // ===================== DELETE OPERATIONS =====================

    /**
     * Soft deletes a flight
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<Void> deleteFlight(@PathVariable Long id) {
        log.info("Received request to delete flight with ID: {}", id);

        flightService.deleteFlight(id);
        return ResponseEntity.noContent().build();
    }

    // ===================== CACHE OPERATIONS =====================

    /**
     * Warms up flight caches for better frontend performance
     * Call this endpoint when user navigates to flights page
     */
    @PostMapping("/cache/warm-up")
    public ResponseEntity<String> warmUpCaches() {
        log.info("Received request to warm up flight caches");
        
        try {
            flightService.warmUpFlightCaches();
            return ResponseEntity.ok("Flight caches warming initiated successfully");
        } catch (Exception e) {
            log.error("Failed to initiate flight cache warming: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Failed to initiate cache warming");
        }
    }

    /**
     * Warms up flight caches for specific date range
     */
    @PostMapping("/cache/warm-up/date-range")
    public ResponseEntity<String> warmUpCachesForDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Received request to warm up flight caches for date range: {} to {}", startDate, endDate);
        
        try {
            flightService.warmUpFlightCachesForDateRange(startDate, endDate);
            return ResponseEntity.ok("Flight date range caches warming initiated successfully");
        } catch (Exception e) {
            log.error("Failed to initiate flight date range cache warming: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Failed to initiate date range cache warming");
        }
    }
}