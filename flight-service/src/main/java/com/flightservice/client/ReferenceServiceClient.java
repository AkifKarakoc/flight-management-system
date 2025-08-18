package com.flightservice.client;

import com.flightservice.dto.external.AircraftDto;
import com.flightservice.dto.external.AirlineDto;
import com.flightservice.dto.external.AirportDto;
import com.flightservice.dto.request.ValidationRequest;
import com.flightservice.dto.response.ValidationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Reference Service Client
 *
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

    public ReferenceServiceClient(RestTemplate restTemplate,
                                  @Value("${external.reference-service.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    // ===================== BULK VALIDATION (CRITICAL FOR FLIGHT SERVICE) =====================

    /**
     * Validates all flight entities in one call (most efficient)
     *
     * @param request Validation request with all entity IDs
     * @return Validation response with entity details
     */
    public ValidationResponse validateFlightEntities(ValidationRequest request) {
        try {
            String url = baseUrl + "/validate-flight-entities";
            logger.debug("Validating flight entities: {}", request);

            ResponseEntity<ValidationResponse> response = restTemplate.postForEntity(
                    url, request, ValidationResponse.class);

            ValidationResponse validation = response.getBody();
            if (validation != null && validation.isValid()) {
                logger.debug("Flight entities validation successful");
            } else {
                logger.warn("Flight entities validation failed");
            }

            return validation != null ? validation : ValidationResponse.invalid();

        } catch (RestClientException e) {
            logger.error("Failed to validate flight entities: {}", e.getMessage());
            return ValidationResponse.invalid();
        }
    }

    // ===================== INTERNAL ENDPOINTS (EFFICIENT) =====================

    /**
     * Gets airline by ID using internal endpoint
     *
     * @param airlineId airline ID
     * @return Optional containing airline if found
     */
    public Optional<AirlineDto> getAirlineById(Long airlineId) {
        try {
            String url = baseUrl + "/airlines/" + airlineId;
            logger.debug("Fetching airline by ID from internal endpoint: {}", airlineId);

            ResponseEntity<AirlineDto> response = restTemplate.getForEntity(url, AirlineDto.class);
            AirlineDto airline = response.getBody();

            if (airline != null && airline.getActive()) {
                logger.debug("Successfully fetched airline: {}", airline.getName());
                return Optional.of(airline);
            } else {
                logger.debug("Airline not found or inactive: {}", airlineId);
                return Optional.empty();
            }

        } catch (RestClientException e) {
            logger.error("Failed to fetch airline by ID {}: {}", airlineId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Gets airport by IATA code using internal endpoint
     *
     * @param iataCode IATA code (3 letters)
     * @return Optional containing airport if found
     */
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

        } catch (RestClientException e) {
            logger.error("Failed to fetch airport by IATA {}: {}", iataCode, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Gets airport by ID using internal endpoint
     *
     * @param airportId airport ID
     * @return Optional containing airport if found
     */
    public Optional<AirportDto> getAirportById(Long airportId) {
        try {
            String url = baseUrl + "/airports/" + airportId;
            logger.debug("Fetching airport by ID from internal endpoint: {}", airportId);

            ResponseEntity<AirportDto> response = restTemplate.getForEntity(url, AirportDto.class);
            AirportDto airport = response.getBody();

            if (airport != null && airport.getActive()) {
                logger.debug("Successfully fetched airport: {}", airport.getName());
                return Optional.of(airport);
            } else {
                logger.debug("Airport not found or inactive: {}", airportId);
                return Optional.empty();
            }

        } catch (RestClientException e) {
            logger.error("Failed to fetch airport by ID {}: {}", airportId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Gets aircraft by ID using internal endpoint
     *
     * @param aircraftId aircraft ID
     * @return Optional containing aircraft if found
     */
    public Optional<AircraftDto> getAircraftById(Long aircraftId) {
        try {
            String url = baseUrl + "/aircraft/" + aircraftId;
            logger.debug("Fetching aircraft by ID from internal endpoint: {}", aircraftId);

            ResponseEntity<AircraftDto> response = restTemplate.getForEntity(url, AircraftDto.class);
            AircraftDto aircraft = response.getBody();

            if (aircraft != null && aircraft.getActive()) {
                logger.debug("Successfully fetched aircraft: {}", aircraft.getRegistrationNumber());
                return Optional.of(aircraft);
            } else {
                logger.debug("Aircraft not found or inactive: {}", aircraftId);
                return Optional.empty();
            }

        } catch (RestClientException e) {
            logger.error("Failed to fetch aircraft by ID {}: {}", aircraftId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Gets aircraft by registration number using internal endpoint
     *
     * @param registrationNumber aircraft registration
     * @return Optional containing aircraft if found
     */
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

        } catch (RestClientException e) {
            logger.error("Failed to fetch aircraft by registration {}: {}", registrationNumber, e.getMessage());
            return Optional.empty();
        }
    }

    // ===================== EXTERNAL ENDPOINTS (FOR DROPDOWN/UI) =====================

    /**
     * Gets all active airlines for dropdown (external endpoint)
     *
     * @return List of active airlines ordered by name
     */
    public List<AirlineDto> getAirlinesForDropdown() {
        try {
            String url = baseUrl + "/dropdown";
            logger.debug("Fetching airlines for dropdown");

            ResponseEntity<List<AirlineDto>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null, new ParameterizedTypeReference<List<AirlineDto>>() {});

            List<AirlineDto> airlines = response.getBody();
            logger.debug("Successfully fetched {} airlines for dropdown",
                    airlines != null ? airlines.size() : 0);
            return airlines != null ? airlines : Collections.emptyList();

        } catch (RestClientException e) {
            logger.error("Failed to fetch airlines for dropdown: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Gets all active airports for dropdown (external endpoint)
     *
     * @return List of active airports
     */
    public List<AirportDto> getAirportsForDropdown() {
        try {
            String url = baseUrl + "/all";
            logger.debug("Fetching airports for dropdown");

            ResponseEntity<List<AirportDto>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null, new ParameterizedTypeReference<List<AirportDto>>() {});

            List<AirportDto> airports = response.getBody();
            logger.debug("Successfully fetched {} airports for dropdown",
                    airports != null ? airports.size() : 0);
            return airports != null ? airports : Collections.emptyList();

        } catch (RestClientException e) {
            logger.error("Failed to fetch airports for dropdown: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Gets aircraft by airline for dropdown (external endpoint)
     *
     * @param airlineId airline ID
     * @return List of aircraft for the airline
     */
    public List<AircraftDto> getAircraftByAirlineId(Long airlineId) {
        try {
            String url = baseUrl + "/aircraft/airline/" + airlineId + "?active=true";
            logger.debug("Fetching aircraft by airline for dropdown: {}", airlineId);

            ResponseEntity<List<AircraftDto>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null, new ParameterizedTypeReference<List<AircraftDto>>() {});

            List<AircraftDto> aircraft = response.getBody();
            logger.debug("Successfully fetched {} aircraft for airline {}",
                    aircraft != null ? aircraft.size() : 0, airlineId);
            return aircraft != null ? aircraft : Collections.emptyList();

        } catch (RestClientException e) {
            logger.error("Failed to fetch aircraft by airline ID {}: {}", airlineId, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Searches airports by query for autocomplete
     *
     * @param query search query
     * @return List of matching airports
     */
    public List<AirportDto> searchAirports(String query) {
        try {
            String url = baseUrl + "/airports/search?q=" + query;
            logger.debug("Searching airports with query: {}", query);

            ResponseEntity<List<AirportDto>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null, new ParameterizedTypeReference<List<AirportDto>>() {});

            List<AirportDto> airports = response.getBody();
            logger.debug("Found {} airports matching query: {}",
                    airports != null ? airports.size() : 0, query);
            return airports != null ? airports : Collections.emptyList();

        } catch (RestClientException e) {
            logger.error("Failed to search airports with query {}: {}", query, e.getMessage());
            return Collections.emptyList();
        }
    }

    // ===================== HEALTH CHECK =====================

    /**
     * Health check for reference-service availability
     *
     * @return true if reference-service is available and responding
     */
    public boolean isServiceAvailable() {
        try {
            String url = baseUrl.replace("/api/v1", "") + "/actuator/health";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            boolean available = response.getStatusCode().is2xxSuccessful();
            logger.debug("Reference service health check: {}", available);
            return available;

        } catch (RestClientException e) {
            logger.warn("Reference service is not available: {}", e.getMessage());
            return false;
        }
    }
}