package com.referenceservice.controller;

import com.referenceservice.dto.request.AirlineRequest;
import com.referenceservice.dto.response.AirlineResponse;
import com.referenceservice.service.AirlineService;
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
 * REST Controller for Airline management operations.
 * Provides endpoints for CRUD operations, search, and filtering of airlines.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/airlines")
@RequiredArgsConstructor
@Slf4j
public class AirlineController {

    private final AirlineService airlineService;

    /**
     * Creates a new airline
     *
     * @param request the airline creation request
     * @return created airline response with HTTP 201 status
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AirlineResponse> createAirline(@Valid @RequestBody AirlineRequest request) {
        log.info("Received request to create airline with IATA: {}", request.getIata());

        AirlineResponse response = airlineService.createAirline(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Updates an existing airline
     *
     * @param id the ID of the airline to update
     * @param request the airline update request
     * @return updated airline response with HTTP 200 status
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AirlineResponse> updateAirline(
            @PathVariable Long id,
            @Valid @RequestBody AirlineRequest request) {

        log.info("Received request to update airline with ID: {}", id);

        AirlineResponse response = airlineService.updateAirline(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves an airline by its ID
     *
     * @param id the ID of the airline to retrieve
     * @return airline response with HTTP 200 status
     */
    @GetMapping("/{id}")
    public ResponseEntity<AirlineResponse> getAirlineById(@PathVariable Long id) {
        log.debug("Received request to get airline with ID: {}", id);

        AirlineResponse response = airlineService.getAirlineById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves an airline by its IATA code
     *
     * @param iata the IATA code of the airline to retrieve
     * @return airline response with HTTP 200 status
     */
    @GetMapping("/iata/{iata}")
    public ResponseEntity<AirlineResponse> getAirlineByIata(@PathVariable String iata) {
        log.debug("Received request to get airline with IATA: {}", iata);

        AirlineResponse response = airlineService.getAirlineByIata(iata);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all airlines (active + inactive) with pagination
     *
     * @param pageable pagination parameters (page, size, sort)
     * @return page of airline responses with HTTP 200 status
     */
    @GetMapping
    public ResponseEntity<Page<AirlineResponse>> getAllAirlines(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        log.debug("Received request to get all airlines (active + inactive) with pagination");

        Page<AirlineResponse> response = airlineService.getAllAirlines(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all active airlines with pagination
     *
     * @param pageable pagination parameters (page, size, sort)
     * @return page of airline responses with HTTP 200 status
     */
    @GetMapping("/active")
    public ResponseEntity<Page<AirlineResponse>> getAllActiveAirlines(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        log.debug("Received request to get all active airlines with pagination");

        Page<AirlineResponse> response = airlineService.getAllActiveAirlines(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all active airlines without pagination
     *
     * @return list of all active airline responses with HTTP 200 status
     */
    @GetMapping("/all")
    public ResponseEntity<List<AirlineResponse>> getAllActiveAirlinesNoPagination() {
        log.debug("Received request to get all active airlines without pagination");

        List<AirlineResponse> response = airlineService.getAllActiveAirlines();
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all active airlines ordered by name for dropdown purposes
     *
     * @return list of active airlines ordered by name with HTTP 200 status
     */
    @GetMapping("/dropdown")
    public ResponseEntity<List<AirlineResponse>> getAirlinesForDropdown() {
        log.debug("Received request to get airlines for dropdown");

        List<AirlineResponse> response = airlineService.getAllActiveAirlinesOrderedByName();
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves airlines filtered by country and active status
     *
     * @param country the country to filter by
     * @param active the active status to filter by (optional, defaults to true)
     * @return list of filtered airline responses with HTTP 200 status
     */
    @GetMapping("/filter")
    public ResponseEntity<List<AirlineResponse>> getAirlinesByCountryAndActive(
            @RequestParam String country,
            @RequestParam(defaultValue = "true") Boolean active) {

        log.debug("Received request to filter airlines by country: {} and active: {}", country, active);

        List<AirlineResponse> response = airlineService.getAirlinesByCountryAndActive(country, active);
        return ResponseEntity.ok(response);
    }

    /**
     * Searches airlines by name
     *
     * @param q the search term to look for in airline name
     * @return list of airline responses matching the search criteria with HTTP 200 status
     */
    @GetMapping("/search")
    public ResponseEntity<List<AirlineResponse>> searchAirlines(@RequestParam String q) {
        log.debug("Received request to search airlines with term: {}", q);

        List<AirlineResponse> response = airlineService.searchAirlines(q);
        return ResponseEntity.ok(response);
    }

    /**
     * Deactivates an airline (sets active = false)
     * Deactivated airlines cannot create new flights
     *
     * @param id the ID of the airline to deactivate
     * @return HTTP 204 No Content status
     */
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateAirline(@PathVariable Long id) {
        log.info("Received request to deactivate airline with ID: {}", id);

        airlineService.deactivateAirline(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Permanently deletes an airline from the database
     * This is a hard delete operation and cannot be undone
     *
     * @param id the ID of the airline to delete permanently
     * @return HTTP 204 No Content status
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAirline(@PathVariable Long id) {
        log.info("Received request to permanently delete airline with ID: {}", id);

        airlineService.deleteAirline(id);
        return ResponseEntity.noContent().build();
    }
}