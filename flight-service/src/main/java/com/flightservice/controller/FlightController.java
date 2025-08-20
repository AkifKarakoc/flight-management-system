package com.flightservice.controller;

import com.flightservice.dto.external.AircraftDto;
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
import org.springframework.web.bind.annotation.*;
import com.flightservice.client.ReferenceServiceClient;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Flight Controller - REST API for flight operations
 *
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
    private final ReferenceServiceClient referenceServiceClient;
    long id = 1;

    // ===================== CREATE OPERATIONS =====================
    /**
     * Creates a new flight
     */
    @PostMapping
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
    public ResponseEntity<Void> deleteFlight(@PathVariable Long id) {
        log.info("Received request to delete flight with ID: {}", id);

        flightService.deleteFlight(id);
        return ResponseEntity.noContent().build();
    }
}