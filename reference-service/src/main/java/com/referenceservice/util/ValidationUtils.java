package com.referenceservice.util;

import com.referenceservice.exception.DuplicateResourceException;
import com.referenceservice.repository.AircraftRepository;
import com.referenceservice.repository.AirlineRepository;
import com.referenceservice.repository.AirportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Validation utilities for common business validation rules.
 * Centralizes validation logic following reference-service patterns.
 * Ensures consistency across all services and reduces code duplication.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ValidationUtils {

    private final AirlineRepository airlineRepository;
    private final AirportRepository airportRepository;
    private final AircraftRepository aircraftRepository;

    // IATA code pattern: 2-3 uppercase letters
    private static final Pattern IATA_PATTERN = Pattern.compile("^[A-Z]{2,3}$");
    
    // ICAO airline code pattern: 3 uppercase letters (airport ICAO is 4, handled separately)
    private static final Pattern ICAO_PATTERN = Pattern.compile("^[A-Z]{3}$");
    
    // Aircraft registration pattern: varies by country, but generally alphanumeric
    private static final Pattern REGISTRATION_PATTERN = Pattern.compile("^[A-Z0-9-]{3,10}$");

    /**
     * Validates IATA code format
     *
     * @param iataCode the IATA code to validate
     * @throws IllegalArgumentException if format is invalid
     */
    public void validateIataFormat(String iataCode) {
        if (iataCode == null || iataCode.trim().isEmpty()) {
            throw new IllegalArgumentException("IATA code cannot be null or empty");
        }
        
        if (!IATA_PATTERN.matcher(iataCode.trim()).matches()) {
            throw new IllegalArgumentException("IATA code must be 2-3 uppercase letters: " + iataCode);
        }
    }

    /**
     * Validates ICAO code format
     *
     * @param icaoCode the ICAO code to validate
     * @throws IllegalArgumentException if format is invalid
     */
    public void validateIcaoFormat(String icaoCode) {
        if (icaoCode == null || icaoCode.trim().isEmpty()) {
            throw new IllegalArgumentException("ICAO code cannot be null or empty");
        }
        
        if (!ICAO_PATTERN.matcher(icaoCode.trim()).matches()) {
            throw new IllegalArgumentException("ICAO code must be 3 uppercase letters: " + icaoCode);
        }
    }

    /**
     * Validates aircraft registration format
     *
     * @param registrationNumber the registration number to validate
     * @throws IllegalArgumentException if format is invalid
     */
    public void validateRegistrationFormat(String registrationNumber) {
        if (registrationNumber == null || registrationNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Registration number cannot be null or empty");
        }
        
        if (!REGISTRATION_PATTERN.matcher(registrationNumber.trim()).matches()) {
            throw new IllegalArgumentException("Invalid registration number format: " + registrationNumber);
        }
    }

    /**
     * Validates airline IATA code uniqueness for creation
     *
     * @param iataCode the IATA code to check
     * @throws DuplicateResourceException if IATA code already exists
     */
    public void validateAirlineIataUniqueness(String iataCode) {
        log.debug("Validating airline IATA code uniqueness: {}", iataCode);
        
        validateIataFormat(iataCode);
        
        if (airlineRepository.existsByIataIgnoreCase(iataCode)) {
            throw new DuplicateResourceException("Airline with IATA code '" + iataCode + "' already exists");
        }
    }

    /**
     * Validates airline ICAO code uniqueness for creation
     *
     * @param icaoCode the ICAO code to check
     * @throws DuplicateResourceException if ICAO code already exists
     */
    public void validateAirlineIcaoUniqueness(String icaoCode) {
        log.debug("Validating airline ICAO code uniqueness: {}", icaoCode);
        
        validateIcaoFormat(icaoCode);
        
        if (airlineRepository.existsByIcaoIgnoreCase(icaoCode)) {
            throw new DuplicateResourceException("Airline with ICAO code '" + icaoCode + "' already exists");
        }
    }

    /**
     * Validates airline IATA code uniqueness for updates (excludes current entity)
     *
     * @param iataCode the IATA code to check
     * @param excludeId the ID to exclude from the check
     * @throws DuplicateResourceException if IATA code already exists
     */
    public void validateAirlineIataUniquenessForUpdate(String iataCode, Long excludeId) {
        log.debug("Validating airline IATA code uniqueness for update: {} (excluding ID: {})", iataCode, excludeId);
        
        validateIataFormat(iataCode);
        
        if (airlineRepository.existsByIataIgnoreCaseAndIdNot(iataCode, excludeId)) {
            throw new DuplicateResourceException("Another airline with IATA code '" + iataCode + "' already exists");
        }
    }

    /**
     * Validates airline ICAO code uniqueness for updates (excludes current entity)
     *
     * @param icaoCode the ICAO code to check
     * @param excludeId the ID to exclude from the check
     * @throws DuplicateResourceException if ICAO code already exists
     */
    public void validateAirlineIcaoUniquenessForUpdate(String icaoCode, Long excludeId) {
        log.debug("Validating airline ICAO code uniqueness for update: {} (excluding ID: {})", icaoCode, excludeId);
        
        validateIcaoFormat(icaoCode);
        
        if (airlineRepository.existsByIcaoIgnoreCaseAndIdNot(icaoCode, excludeId)) {
            throw new DuplicateResourceException("Another airline with ICAO code '" + icaoCode + "' already exists");
        }
    }

    /**
     * Validates airport IATA code uniqueness for creation
     *
     * @param iataCode the IATA code to check
     * @throws DuplicateResourceException if IATA code already exists
     */
    public void validateAirportIataUniqueness(String iataCode) {
        log.debug("Validating airport IATA code uniqueness: {}", iataCode);
        
        validateIataFormat(iataCode);
        
        if (airportRepository.existsByIataIgnoreCase(iataCode)) {
            throw new DuplicateResourceException("Airport with IATA code '" + iataCode + "' already exists");
        }
    }

    /**
     * Validates airport IATA code uniqueness for updates (excludes current entity)
     *
     * @param iataCode the IATA code to check
     * @param excludeId the ID to exclude from the check
     * @throws DuplicateResourceException if IATA code already exists
     */
    public void validateAirportIataUniquenessForUpdate(String iataCode, Long excludeId) {
        log.debug("Validating airport IATA code uniqueness for update: {} (excluding ID: {})", iataCode, excludeId);
        
        validateIataFormat(iataCode);
        
        if (airportRepository.existsByIataIgnoreCaseAndIdNot(iataCode, excludeId)) {
            throw new DuplicateResourceException("Another airport with IATA code '" + iataCode + "' already exists");
        }
    }

    /**
     * Validates aircraft registration uniqueness for creation
     *
     * @param registrationNumber the registration number to check
     * @throws DuplicateResourceException if registration already exists
     */
    public void validateAircraftRegistrationUniqueness(String registrationNumber) {
        log.debug("Validating aircraft registration uniqueness: {}", registrationNumber);
        
        validateRegistrationFormat(registrationNumber);
        
        if (aircraftRepository.existsByRegistrationNumberIgnoreCase(registrationNumber)) {
            throw new DuplicateResourceException("Aircraft with registration '" + registrationNumber + "' already exists");
        }
    }

    /**
     * Validates aircraft registration uniqueness for updates (excludes current entity)
     *
     * @param registrationNumber the registration number to check
     * @param excludeId the ID to exclude from the check
     * @throws DuplicateResourceException if registration already exists
     */
    public void validateAircraftRegistrationUniquenessForUpdate(String registrationNumber, Long excludeId) {
        log.debug("Validating aircraft registration uniqueness for update: {} (excluding ID: {})", registrationNumber, excludeId);
        
        validateRegistrationFormat(registrationNumber);
        
        if (aircraftRepository.existsByRegistrationNumberIgnoreCaseAndIdNot(registrationNumber, excludeId)) {
            throw new DuplicateResourceException("Another aircraft with registration '" + registrationNumber + "' already exists");
        }
    }

    /**
     * Validates airline existence by ID
     *
     * @param airlineId the airline ID to check
     * @throws IllegalArgumentException if airline does not exist
     */
    public void validateAirlineExists(Long airlineId) {
        log.debug("Validating airline existence: {}", airlineId);
        
        if (airlineId == null) {
            throw new IllegalArgumentException("Airline ID cannot be null");
        }
        
        if (!airlineRepository.existsById(airlineId)) {
            throw new IllegalArgumentException("Airline with ID '" + airlineId + "' does not exist");
        }
    }
}