package com.referenceservice.controller;

import com.referenceservice.dto.request.AircraftRequest;
import com.referenceservice.dto.response.AircraftResponse;
import com.referenceservice.entity.enums.AircraftModel;
import com.referenceservice.service.AircraftService;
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
 * REST Controller for Aircraft management operations.
 * Provides endpoints for CRUD operations, search, and filtering of aircraft.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/aircraft")
@RequiredArgsConstructor
@Slf4j
public class AircraftController {

    private final AircraftService aircraftService;

    /**
     * Creates a new aircraft
     *
     * @param request the aircraft creation request
     * @return created aircraft response with HTTP 201 status
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AircraftResponse> createAircraft(@Valid @RequestBody AircraftRequest request) {
        log.info("Received request to create aircraft with registration: {}", request.getRegistrationNumber());

        AircraftResponse response = aircraftService.createAircraft(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Updates an existing aircraft
     *
     * @param id the ID of the aircraft to update
     * @param request the aircraft update request
     * @return updated aircraft response with HTTP 200 status
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AircraftResponse> updateAircraft(
            @PathVariable Long id,
            @Valid @RequestBody AircraftRequest request) {

        log.info("Received request to update aircraft with ID: {}", id);

        AircraftResponse response = aircraftService.updateAircraft(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves an aircraft by its ID
     *
     * @param id the ID of the aircraft to retrieve
     * @return aircraft response with HTTP 200 status
     */
    @GetMapping("/{id}")
    public ResponseEntity<AircraftResponse> getAircraftById(@PathVariable Long id) {
        log.debug("Received request to get aircraft with ID: {}", id);

        AircraftResponse response = aircraftService.getAircraftById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves an aircraft by its registration number
     *
     * @param registration the registration number of the aircraft to retrieve
     * @return aircraft response with HTTP 200 status
     */
    @GetMapping("/registration/{registration}")
    public ResponseEntity<AircraftResponse> getAircraftByRegistration(@PathVariable String registration) {
        log.debug("Received request to get aircraft with registration: {}", registration);

        AircraftResponse response = aircraftService.getAircraftByRegistration(registration);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all aircraft with pagination (active + inactive)
     *
     * @param pageable pagination parameters (page, size, sort)
     * @return page of aircraft responses with HTTP 200 status
     */
    @GetMapping
    public ResponseEntity<Page<AircraftResponse>> getAllAircraft(
            @PageableDefault(size = 20, sort = "registrationNumber") Pageable pageable) {

        log.debug("Received request to get all aircraft (active + inactive) with pagination");

        Page<AircraftResponse> response = aircraftService.getAllAircraft(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all active aircraft with pagination
     *
     * @param pageable pagination parameters (page, size, sort)
     * @return page of aircraft responses with HTTP 200 status
     */
    @GetMapping("/active")
    public ResponseEntity<Page<AircraftResponse>> getAllActiveAircraft(
            @PageableDefault(size = 20, sort = "registrationNumber") Pageable pageable) {

        log.debug("Received request to get all active aircraft with pagination");

        Page<AircraftResponse> response = aircraftService.getAllActiveAircraft(pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all active aircraft without pagination
     *
     * @return list of all active aircraft responses with HTTP 200 status
     */
    @GetMapping("/all")
    public ResponseEntity<List<AircraftResponse>> getAllActiveAircraftNoPagination() {
        log.debug("Received request to get all active aircraft without pagination");

        List<AircraftResponse> response = aircraftService.getAllActiveAircraft();
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all active aircraft ordered by registration for dropdown purposes
     *
     * @return list of active aircraft ordered by registration number with HTTP 200 status
     */
    @GetMapping("/dropdown")
    public ResponseEntity<List<AircraftResponse>> getAircraftForDropdown() {
        log.debug("Received request to get aircraft for dropdown");

        List<AircraftResponse> response = aircraftService.getAircraftForDropdown();
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves aircraft filtered by airline
     *
     * @param airlineId the airline ID to filter by
     * @param active the active status to filter by (optional, defaults to true)
     * @return list of filtered aircraft responses with HTTP 200 status
     */
    @GetMapping("/airline/{airlineId}")
    public ResponseEntity<List<AircraftResponse>> getAircraftByAirline(
            @PathVariable Long airlineId,
            @RequestParam(defaultValue = "true") Boolean active) {

        log.debug("Received request to filter aircraft by airline ID: {} and active: {}", airlineId, active);

        List<AircraftResponse> response = aircraftService.getAircraftByAirline(airlineId, active);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves aircraft filtered by model
     *
     * @param model the aircraft model to filter by
     * @param active the active status to filter by (optional, defaults to true)
     * @return list of filtered aircraft responses with HTTP 200 status
     */
    @GetMapping("/model/{model}")
    public ResponseEntity<List<AircraftResponse>> getAircraftByModel(
            @PathVariable AircraftModel model,
            @RequestParam(defaultValue = "true") Boolean active) {

        log.debug("Received request to filter aircraft by model: {} and active: {}", model, active);

        List<AircraftResponse> response = aircraftService.getAircraftByModel(model, active);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves aircraft filtered by capacity range
     *
     * @param minCapacity minimum capacity (inclusive)
     * @param maxCapacity maximum capacity (inclusive)
     * @param active the active status to filter by (optional, defaults to true)
     * @return list of filtered aircraft responses with HTTP 200 status
     */
    @GetMapping("/capacity")
    public ResponseEntity<List<AircraftResponse>> getAircraftByCapacityRange(
            @RequestParam Integer minCapacity,
            @RequestParam Integer maxCapacity,
            @RequestParam(defaultValue = "true") Boolean active) {

        log.debug("Received request to filter aircraft by capacity range: {}-{} and active: {}",
                minCapacity, maxCapacity, active);

        List<AircraftResponse> response = aircraftService.getAircraftByCapacityRange(minCapacity, maxCapacity, active);
        return ResponseEntity.ok(response);
    }

    /**
     * Deactivates an aircraft (sets active = false)
     * Deactivated aircraft cannot be used for new flights
     *
     * @param id the ID of the aircraft to deactivate
     * @return HTTP 204 No Content status
     */
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateAircraft(@PathVariable Long id) {
        log.info("Received request to deactivate aircraft with ID: {}", id);

        aircraftService.deactivateAircraft(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Permanently deletes an aircraft from the database
     * This is a hard delete operation and cannot be undone
     *
     * @param id the ID of the aircraft to delete permanently
     * @return HTTP 204 No Content status
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAircraft(@PathVariable Long id) {
        log.info("Received request to permanently delete aircraft with ID: {}", id);

        aircraftService.deleteAircraft(id);
        return ResponseEntity.noContent().build();
    }
}