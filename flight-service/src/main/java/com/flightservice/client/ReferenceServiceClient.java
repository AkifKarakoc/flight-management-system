package com.flightservice.client;

import com.flightservice.dto.external.AircraftDto;
import com.flightservice.dto.external.AirlineDto;
import com.flightservice.dto.external.AirportDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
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

    public ReferenceServiceClient(RestTemplate restTemplate,
                                  @Value("${external.reference-service.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    // ===================== BULK VALIDATION (CRITICAL FOR FLIGHT SERVICE) =====================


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
     * Gets airline by IATA code using internal endpoint
     *
     * @param iataCode IATA code (2 letters)
     * @return Optional containing airline if found
     */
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

        } catch (RestClientException e) {
            logger.error("Failed to fetch airline by IATA {}: {}", iataCode, e.getMessage());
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
}