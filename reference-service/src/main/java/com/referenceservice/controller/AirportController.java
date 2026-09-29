package com.referenceservice.controller;

import com.referenceservice.dto.request.AirportRequest;
import com.referenceservice.dto.response.AirportResponse;
import com.referenceservice.entity.enums.AirportType;
import com.referenceservice.service.AirportService;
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
 * REST Controller for Airport management operations.
 * Provides endpoints for CRUD operations, search, and filtering of airports.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/airports")
@RequiredArgsConstructor
@Slf4j
public class AirportController {

    private final AirportService airportService;

    /**
     * Creates a new airport
     *
     * @param request the airport creation request
     * @return created airport response with HTTP 201 status
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AirportResponse> createAirport(@Valid @RequestBody AirportRequest request) {
        log.info("Received request to create airport with IATA: {}", request.getIata());

        AirportResponse response = airportService.createAirport(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Updates an existing airport
     *
     * @param id the ID of the airport to update
     * @param request the airport update request
     * @return updated airport response with HTTP 200 status
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AirportResponse> updateAirport(
            @PathVariable Long id,
            @Valid @RequestBody AirportRequest request) {

        log.info("Received request to update airport with ID: {}", id);

        AirportResponse response = airportService.updateAirport(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves an airport by its ID
     *
     * @param id the ID of the airport to retrieve
     * @return airport response with HTTP 200 status
     */
    @GetMapping("/{id}")
    public ResponseEntity<AirportResponse> getAirportById(@PathVariable Long id) {
        log.debug("Received request to get airport with ID: {}", id);

        AirportResponse response = airportService.getAirportById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves an airport by its IATA code
     *
     * @param iata the IATA code of the airport to retrieve
     * @return airport response with HTTP 200 status
     */
    @GetMapping("/iata/{iata}")
    public ResponseEntity<AirportResponse> getAirportByIata(@PathVariable String iata) {
        log.debug("Received request to get airport with IATA: {}", iata);

        AirportResponse response = airportService.getAirportByIata(iata);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all airports (active + inactive) with pagination
     *
     * @param pageable pagination parameters (page, size, sort)
     * @return page of airport responses with HTTP 200 status
     */
    @GetMapping
    public ResponseEntity<Page<AirportResponse>> getAllAirports(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        log.debug("Received request to get all airports (active + inactive) with pagination");

        Page<AirportResponse> response = airportService.getAllAirports(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all active airports with pagination
     *
     * @param pageable pagination parameters (page, size, sort)
     * @return page of airport responses with HTTP 200 status
     */
    @GetMapping("/active")
    public ResponseEntity<Page<AirportResponse>> getAllActiveAirports(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        log.debug("Received request to get all active airports with pagination");

        Page<AirportResponse> response = airportService.getAllActiveAirports(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all active airports without pagination
     *
     * @return list of all active airport responses with HTTP 200 status
     */
    @GetMapping("/all")
    public ResponseEntity<List<AirportResponse>> getAllActiveAirportsNoPagination() {
        log.debug("Received request to get all active airports without pagination");

        List<AirportResponse> response = airportService.getAllActiveAirports();
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves airports filtered by type and active status
     *
     * @param type the airport type to filter by
     * @param active the active status to filter by (optional, defaults to true)
     * @return list of filtered airport responses with HTTP 200 status
     */
    @GetMapping("/filter")
    public ResponseEntity<List<AirportResponse>> getAirportsByTypeAndActive(
            @RequestParam AirportType type,
            @RequestParam(defaultValue = "true") Boolean active) {

        log.debug("Received request to filter airports by type: {} and active: {}", type, active);

        List<AirportResponse> response = airportService.getAirportsByTypeAndActive(type, active);
        return ResponseEntity.ok(response);
    }

    /**
     * Searches airports by name or city
     *
     * @param q the search term to look for in airport name or city
     * @return list of airport responses matching the search criteria with HTTP 200 status
     */
    @GetMapping("/search")
    public ResponseEntity<List<AirportResponse>> searchAirports(@RequestParam String q) {
        log.debug("Received request to search airports with term: {}", q);

        List<AirportResponse> response = airportService.searchAirports(q);
        return ResponseEntity.ok(response);
    }

    /**
     * Deactivates an airport (sets active = false)
     * Deactivated airports cannot be used for new flight creation
     *
     * @param id the ID of the airport to deactivate
     * @return HTTP 204 No Content status
     */
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateAirport(@PathVariable Long id) {
        log.info("Received request to deactivate airport with ID: {}", id);

        airportService.deactivateAirport(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Permanently deletes an airport from the database
     * This is a hard delete operation and cannot be undone
     *
     * @param id the ID of the airport to delete permanently
     * @return HTTP 204 No Content status
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAirport(@PathVariable Long id) {
        log.info("Received request to permanently delete airport with ID: {}", id);

        airportService.deleteAirport(id);
        return ResponseEntity.noContent().build();
    }
}