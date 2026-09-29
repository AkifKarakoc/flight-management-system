package com.flightservice.client;

import com.flightservice.dto.external.AircraftDto;
import com.flightservice.dto.external.AirlineDto;
import com.flightservice.dto.external.AirportDto;
import com.flightservice.exception.ExternalServiceException;
import com.flightservice.service.cache.ReferenceDataCacheService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

/**
 * Reference Service Client
 * Communicates with reference-service using both external and internal endpoints.
 * Uses internal endpoints for efficient service-to-service communication.
 *
 * @author FMS Team
 * @version 2.0.0
 */
@Service
public class ReferenceServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(ReferenceServiceClient.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final ReferenceDataCacheService cacheService;

    public ReferenceServiceClient(RestTemplate restTemplate,
                                  @Value("${external.reference-service.base-url}") String baseUrl,
                                  ReferenceDataCacheService cacheService) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.cacheService = cacheService;
    }

    // ===================== BULK VALIDATION (CRITICAL FOR FLIGHT SERVICE) =====================


    // ===================== INTERNAL ENDPOINTS (EFFICIENT) =====================

    /**
     * Gets airline by ID using internal endpoint
     *
     * @param airlineId airline ID
     * @return Optional containing airline if found
     */
    @Retry(name = "referenceService")
    @CircuitBreaker(name = "referenceService")
    public Optional<AirlineDto> getAirlineById(Long airlineId) {
        Optional<AirlineDto> cached = cacheService.getAirline(airlineId);
        if (cached.isPresent()) {
            return cached;
        }
        try {
            String url = baseUrl + "/airlines/" + airlineId;
            ResponseEntity<AirlineDto> response = restTemplate.getForEntity(url, AirlineDto.class);
            AirlineDto airline = response.getBody();

            if (airline != null && airline.getActive()) {
                cacheService.putAirline(airlineId, airline);
                return Optional.of(airline);
            } else {
                return Optional.empty();
            }
        } catch (HttpClientErrorException.NotFound e) {
            logger.debug("Airline not found by ID: {}", airlineId);
            return Optional.empty();
        } catch (RestClientException e) {
            logger.error("Failed to fetch airline by ID {}: {}", airlineId, e.getMessage());
            throw new ExternalServiceException("Reference service is unavailable", e);
        }
    }

    /**
     * Gets airline by IATA code using internal endpoint
     *
     * @param iataCode IATA code (2 letters)
     * @return Optional containing airline if found
     */
    @Retry(name = "referenceService")
    @CircuitBreaker(name = "referenceService")
    public Optional<AirlineDto> getAirlineByIata(String iataCode) {
        try {
            String url = baseUrl + "/airlines/iata/" + iataCode;
            logger.debug("Fetching airline by IATA from internal endpoint: {}", iataCode);

            ResponseEntity<AirlineDto> response = restTemplate.getForEntity(url, AirlineDto.class);
            AirlineDto airline = response.getBody();

            if (airline != null && airline.getActive()) {
                logger.debug("Successfully fetched airline: {}", airline.getName());
                return Optional.of(airline);
            } else {
                logger.debug("Airline not found or inactive: {}", iataCode);
                return Optional.empty();
            }

        } catch (HttpClientErrorException.NotFound e) {
            logger.debug("Airline not found by IATA: {}", iataCode);
            return Optional.empty();
        } catch (RestClientException e) {
            logger.error("Failed to fetch airline by IATA {}: {}", iataCode, e.getMessage());
            throw new ExternalServiceException("Reference service is unavailable", e);
        }
    }

    /**
     * Gets airport by IATA code using internal endpoint
     *
     * @param iataCode IATA code (3 letters)
     * @return Optional containing airport if found
     */
    @Retry(name = "referenceService")
    @CircuitBreaker(name = "referenceService")
    public Optional<AirportDto> getAirportByIata(String iataCode) {
        try {
            String url = baseUrl + "/airports/iata/" + iataCode;
            logger.debug("Fetching airport by IATA from internal endpoint: {}", iataCode);

            ResponseEntity<AirportDto> response = restTemplate.getForEntity(url, AirportDto.class);
            AirportDto airport = response.getBody();

            if (airport != null && airport.getActive()) {
                logger.debug("Successfully fetched airport: {}", airport.getName());
                return Optional.of(airport);
            } else {
                logger.debug("Airport not found or inactive: {}", iataCode);
                return Optional.empty();
            }

        } catch (HttpClientErrorException.NotFound e) {
            logger.debug("Airport not found by IATA: {}", iataCode);
            return Optional.empty();
        } catch (RestClientException e) {
            logger.error("Failed to fetch airport by IATA {}: {}", iataCode, e.getMessage());
            throw new ExternalServiceException("Reference service is unavailable", e);
        }
    }

    /**
     * Gets airport by ID using internal endpoint
     *
     * @param airportId airport ID
     * @return Optional containing airport if found
     */
    @Retry(name = "referenceService")
    @CircuitBreaker(name = "referenceService")
    public Optional<AirportDto> getAirportById(Long airportId) {
        Optional<AirportDto> cached = cacheService.getAirport(airportId);
        if (cached.isPresent()) {
            return cached;
        }
        try {
            String url = baseUrl + "/airports/" + airportId;
            ResponseEntity<AirportDto> response = restTemplate.getForEntity(url, AirportDto.class);
            AirportDto airport = response.getBody();

            if (airport != null && airport.getActive()) {
                cacheService.putAirport(airportId, airport);
                return Optional.of(airport);
            } else {
                return Optional.empty();
            }
        } catch (HttpClientErrorException.NotFound e) {
            logger.debug("Airport not found by ID: {}", airportId);
            return Optional.empty();
        } catch (RestClientException e) {
            logger.error("Failed to fetch airport by ID {}: {}", airportId, e.getMessage());
            throw new ExternalServiceException("Reference service is unavailable", e);
        }
    }

    /**
     * Gets aircraft by ID using internal endpoint
     *
     * @param aircraftId aircraft ID
     * @return Optional containing aircraft if found
     */
    @Retry(name = "referenceService")
    @CircuitBreaker(name = "referenceService")
    public Optional<AircraftDto> getAircraftById(Long aircraftId) {
        Optional<AircraftDto> cached = cacheService.getAircraft(aircraftId);
        if (cached.isPresent()) {
            return cached;
        }
        try {
            String url = baseUrl + "/aircraft/" + aircraftId;
            ResponseEntity<AircraftDto> response = restTemplate.getForEntity(url, AircraftDto.class);
            AircraftDto aircraft = response.getBody();

            if (aircraft != null && aircraft.getActive()) {
                cacheService.putAircraft(aircraftId, aircraft);
                return Optional.of(aircraft);
            } else {
                return Optional.empty();
            }
        } catch (HttpClientErrorException.NotFound e) {
            logger.debug("Aircraft not found by ID: {}", aircraftId);
            return Optional.empty();
        } catch (RestClientException e) {
            logger.error("Failed to fetch aircraft by ID {}: {}", aircraftId, e.getMessage());
            throw new ExternalServiceException("Reference service is unavailable", e);
        }
    }

    /**
     * Gets aircraft by registration number using internal endpoint
     *
     * @param registrationNumber aircraft registration
     * @return Optional containing aircraft if found
     */
    @Retry(name = "referenceService")
    @CircuitBreaker(name = "referenceService")
    public Optional<AircraftDto> getAircraftByRegistration(String registrationNumber) {
        try {
            String url = baseUrl + "/aircraft/registration/" + registrationNumber;
            logger.debug("Fetching aircraft by registration from internal endpoint: {}", registrationNumber);

            ResponseEntity<AircraftDto> response = restTemplate.getForEntity(url, AircraftDto.class);
            AircraftDto aircraft = response.getBody();

            if (aircraft != null && aircraft.getActive()) {
                logger.debug("Successfully fetched aircraft: {}", aircraft.getRegistrationNumber());
                return Optional.of(aircraft);
            } else {
                logger.debug("Aircraft not found or inactive: {}", registrationNumber);
                return Optional.empty();
            }

        } catch (HttpClientErrorException.NotFound e) {
            logger.debug("Aircraft not found by registration: {}", registrationNumber);
            return Optional.empty();
        } catch (RestClientException e) {
            logger.error("Failed to fetch aircraft by registration {}: {}", registrationNumber, e.getMessage());
            throw new ExternalServiceException("Reference service is unavailable", e);
        }
    }
}