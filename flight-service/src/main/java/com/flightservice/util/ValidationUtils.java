package com.flightservice.util;

import com.flightservice.client.ReferenceServiceClient;
import com.flightservice.exception.DuplicateResourceException;
import com.flightservice.exception.ExternalServiceException;
import com.flightservice.exception.ResourceNotFoundException;
import com.flightservice.repository.FlightRepository;
import com.flightservice.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Validation utilities for flight service business validation rules.
 * Centralizes validation logic following reference-service patterns.
 * Ensures consistency across flight and route services and reduces code duplication.
 *
 * @author Flight Service Team
 * @version 1.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ValidationUtils {

    private final FlightRepository flightRepository;
    private final RouteRepository routeRepository;
    private final ReferenceServiceClient referenceServiceClient;

    // Flight number pattern: Usually airline code (2-3 letters) + numbers
    private static final Pattern FLIGHT_NUMBER_PATTERN = Pattern.compile("^[A-Z]{2,3}[0-9]{1,4}$");

    /**
     * Validates flight number format
     *
     * @param flightNumber the flight number to validate
     * @throws IllegalArgumentException if format is invalid
     */
    public void validateFlightNumberFormat(String flightNumber) {
        if (flightNumber == null || flightNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Flight number cannot be null or empty");
        }
        
        if (!FLIGHT_NUMBER_PATTERN.matcher(flightNumber.trim()).matches()) {
            throw new IllegalArgumentException("Invalid flight number format. Expected format: XX123 (airline code + numbers): " + flightNumber);
        }
    }

    /**
     * Validates route name format
     *
     * @param routeName the route name to validate
     * @throws IllegalArgumentException if format is invalid
     */
    public void validateRouteNameFormat(String routeName) {
        if (routeName == null || routeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Route name cannot be null or empty");
        }

        if (routeName.trim().length() > 100) {
            throw new IllegalArgumentException("Route name cannot exceed 100 characters");
        }
    }

    /**
     * Validates flight number uniqueness for the same date (creation)
     *
     * @param flightNumber the flight number to check
     * @param scheduledDate the scheduled departure date
     * @throws DuplicateResourceException if flight already exists for that date
     */
    public void validateFlightNumberUniqueness(String flightNumber, LocalDate scheduledDate) {
        log.debug("Validating flight number uniqueness: {} for date: {}", flightNumber, scheduledDate);
        
        validateFlightNumberFormat(flightNumber);
        
        if (flightRepository.existsByFlightNumberAndDate(flightNumber, scheduledDate)) {
            throw new DuplicateResourceException("Flight with number '" + flightNumber + "' already exists for date " + scheduledDate);
        }
    }

    /**
     * Validates flight number uniqueness for updates (excludes current flight)
     * This method would need to be enhanced when we add update functionality
     *
     * @param flightNumber the flight number to check
     * @param scheduledDate the scheduled departure date
     * @param excludeId the flight ID to exclude from the check
     * @throws DuplicateResourceException if another flight with same number exists for that date
     */
    public void validateFlightNumberUniquenessForUpdate(String flightNumber, LocalDate scheduledDate, Long excludeId) {
        log.debug("Validating flight number uniqueness for update: {} for date: {} (excluding ID: {})", 
                flightNumber, scheduledDate, excludeId);
        
        validateFlightNumberFormat(flightNumber);
        
        // For now, using basic check - this would need repository method enhancement
        if (flightRepository.existsByFlightNumberAndDate(flightNumber, scheduledDate)) {
            // Additional check needed to verify it's not the same flight
            var existingFlight = flightRepository.findByFlightNumberAndDate(flightNumber, scheduledDate);
            if (existingFlight.isPresent() && !existingFlight.get().getId().equals(excludeId)) {
                throw new DuplicateResourceException("Another flight with number '" + flightNumber + 
                        "' already exists for date " + scheduledDate);
            }
        }
    }

    /**
     * Validates route name uniqueness for creation
     *
     * @param routeName the route name to check
     * @throws DuplicateResourceException if route name already exists
     */
    public void validateRouteNameUniqueness(String routeName) {
        log.debug("Validating route name uniqueness: {}", routeName);
        
        validateRouteNameFormat(routeName);
        
        if (routeRepository.findByNameIgnoreCaseAndActiveTrue(routeName).isPresent()) {
            throw new DuplicateResourceException("Route with name '" + routeName + "' already exists");
        }
    }

    /**
     * Validates route name uniqueness for updates (excludes current route)
     *
     * @param routeName the route name to check
     * @param excludeId the route ID to exclude from the check
     * @throws DuplicateResourceException if another route with same name exists
     */
    public void validateRouteNameUniquenessForUpdate(String routeName, Long excludeId) {
        log.debug("Validating route name uniqueness for update: {} (excluding ID: {})", routeName, excludeId);
        
        validateRouteNameFormat(routeName);
        
        var existingRoute = routeRepository.findByNameIgnoreCaseAndActiveTrue(routeName);
        if (existingRoute.isPresent() && !existingRoute.get().getId().equals(excludeId)) {
            throw new DuplicateResourceException("Another route with name '" + routeName + "' already exists");
        }
    }

    /**
     * Validates route existence by ID
     *
     * @param routeId the route ID to check
     * @throws ResourceNotFoundException if route does not exist
     */
    public void validateRouteExists(Long routeId) {
        log.debug("Validating route existence: {}", routeId);
        
        if (routeId == null) {
            throw new IllegalArgumentException("Route ID cannot be null");
        }
        
        if (!routeRepository.existsById(routeId)) {
            throw new ResourceNotFoundException("Route with ID '" + routeId + "' does not exist");
        }
    }

    /**
     * Validates that route is active
     *
     * @param routeId the route ID to check
     * @throws IllegalArgumentException if route is not active
     */
    public void validateRouteIsActive(Long routeId) {
        log.debug("Validating route is active: {}", routeId);
        
        var route = routeRepository.findById(routeId)
                .orElseThrow(() -> new ResourceNotFoundException("Route with ID '" + routeId + "' does not exist"));
                
        if (!route.getActive()) {
            throw new IllegalArgumentException("Route with ID '" + routeId + "' is not active");
        }
    }

    /**
     * Validates airline exists via reference service
     *
     * @param airlineId the airline ID to check
     * @throws ResourceNotFoundException if airline does not exist
     */
    public void validateAirlineExists(Long airlineId) {
        log.debug("Validating airline existence via reference service: {}", airlineId);
        
        if (airlineId == null) {
            throw new IllegalArgumentException("Airline ID cannot be null");
        }
        
        try {
            referenceServiceClient.getAirlineById(airlineId);
        } catch (ExternalServiceException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Airline validation failed for ID {}: {}", airlineId, e.getMessage());
            throw new ResourceNotFoundException("Airline with ID '" + airlineId + "' does not exist or is not accessible");
        }
    }

    /**
     * Validates aircraft exists via reference service
     *
     * @param aircraftId the aircraft ID to check
     * @throws ResourceNotFoundException if aircraft does not exist
     */
    public void validateAircraftExists(Long aircraftId) {
        log.debug("Validating aircraft existence via reference service: {}", aircraftId);
        
        if (aircraftId == null) {
            throw new IllegalArgumentException("Aircraft ID cannot be null");
        }
        
        try {
            referenceServiceClient.getAircraftById(aircraftId);
        } catch (ExternalServiceException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Aircraft validation failed for ID {}: {}", aircraftId, e.getMessage());
            throw new ResourceNotFoundException("Aircraft with ID '" + aircraftId + "' does not exist or is not accessible");
        }
    }

    /**
     * Validates airport exists via reference service
     *
     * @param airportId the airport ID to check
     * @throws ResourceNotFoundException if airport does not exist
     */
    public void validateAirportExists(Long airportId) {
        log.debug("Validating airport existence via reference service: {}", airportId);
        
        if (airportId == null) {
            throw new IllegalArgumentException("Airport ID cannot be null");
        }
        
        try {
            referenceServiceClient.getAirportById(airportId);
        } catch (ExternalServiceException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Airport validation failed for ID {}: {}", airportId, e.getMessage());
            throw new ResourceNotFoundException("Airport with ID '" + airportId + "' does not exist or is not accessible");
        }
    }

    /**
     * Validates route airports are different
     *
     * @param originAirportId the origin airport ID
     * @param destinationAirportId the destination airport ID
     * @throws IllegalArgumentException if airports are the same
     */
    public void validateRouteAirportsAreDifferent(Long originAirportId, Long destinationAirportId) {
        if (originAirportId.equals(destinationAirportId)) {
            throw new IllegalArgumentException("Origin and destination airports cannot be the same");
        }
    }

    /**
     * Validates route uniqueness (same origin-destination pair)
     *
     * @param originAirportId the origin airport ID
     * @param destinationAirportId the destination airport ID
     * @throws DuplicateResourceException if route already exists
     */
    public void validateRouteUniqueness(Long originAirportId, Long destinationAirportId) {
        log.debug("Validating route uniqueness: {} -> {}", originAirportId, destinationAirportId);
        
        if (routeRepository.existsByOriginAirportIdAndDestinationAirportIdAndActiveTrue(originAirportId, destinationAirportId)) {
            throw new DuplicateResourceException("Route from airport " + originAirportId + " to airport " + destinationAirportId + " already exists");
        }
    }
}