package com.flightservice.service;

import com.flightservice.client.ReferenceServiceClient;
import com.flightservice.dto.external.AircraftDto;
import com.flightservice.dto.external.AirlineDto;
import com.flightservice.dto.external.AirportDto;
import com.flightservice.dto.request.FlightExcelImportRequest;
import com.flightservice.dto.request.FlightRequest;
import com.flightservice.dto.response.PreviewRow;
import com.flightservice.dto.response.RouteResponse;
import com.flightservice.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Excel Import Validation Service
 * Handles validation and conversion of user-friendly Excel data to internal format
 *
 * @author FMS Team
 * @version 2.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExcelImportValidationService {

    private final ReferenceServiceClient referenceServiceClient;
    private final RouteService routeService;
    private final FlightRepository flightRepository;

    /**
     * Validates and converts Excel import request to FlightRequest
     */
    public PreviewRow validateAndConvert(FlightExcelImportRequest excelRequest) {
        log.debug("Validating Excel row {}: {}", excelRequest.getRowNumber(), excelRequest.getFlightNumber());
        
        PreviewRow previewRow = PreviewRow.builder()
                .rowNumber(excelRequest.getRowNumber())
                .originalData(excelRequest)
                .isValid(true)
                .build();

        try {
            // Basic field validation
            validateBasicFields(excelRequest, previewRow);
            if (!previewRow.isValid()) {
                return previewRow;
            }

            // Business rule validation
            validateBusinessRules(excelRequest, previewRow);
            if (!previewRow.isValid()) {
                return previewRow;
            }

            // Reference resolution and validation
            FlightRequest resolvedRequest = resolveReferences(excelRequest, previewRow);
            if (!previewRow.isValid()) {
                return previewRow;
            }

            // Flight uniqueness validation
            validateFlightUniqueness(resolvedRequest, previewRow);
            if (!previewRow.isValid()) {
                return previewRow;
            }

            previewRow.setValidWithResolvedData(resolvedRequest);
            log.debug("Row {} validation successful", excelRequest.getRowNumber());

        } catch (Exception e) {
            log.warn("Unexpected error validating row {}: {}", excelRequest.getRowNumber(), e.getMessage());
            previewRow.addError("Unexpected validation error: " + e.getMessage());
        }

        return previewRow;
    }

    /**
     * Validates basic field requirements and formats
     */
    private void validateBasicFields(FlightExcelImportRequest request, PreviewRow previewRow) {
        // Flight number validation
        if (request.getFlightNumber() == null || request.getFlightNumber().trim().isEmpty()) {
            previewRow.addError("flightNumber", "Flight number is required");
        } else if (!request.getFlightNumber().matches("^[A-Z0-9]{2,8}$")) {
            previewRow.addError("flightNumber", "Flight number must be 2-8 alphanumeric characters");
        }

        // Airline IATA validation
        if (request.getAirlineIata() == null || request.getAirlineIata().trim().isEmpty()) {
            previewRow.addError("airlineIata", "Airline IATA code is required");
        } else if (!request.getAirlineIata().matches("^[A-Z]{2}$")) {
            previewRow.addError("airlineIata", "Airline IATA must be 2 letters");
        }

        // Aircraft registration validation
        if (request.getAircraftRegistration() == null || request.getAircraftRegistration().trim().isEmpty()) {
            previewRow.addError("aircraftRegistration", "Aircraft registration is required");
        } else if (!request.getAircraftRegistration().matches("^[A-Z0-9-]{4,10}$")) {
            previewRow.addError("aircraftRegistration", "Invalid aircraft registration format");
        }

        // Airport IATA validations
        if (request.getOriginAirportIata() == null || !request.getOriginAirportIata().matches("^[A-Z]{3}$")) {
            previewRow.addError("originAirportIata", "Origin airport IATA must be 3 letters");
        }
        if (request.getDestinationAirportIata() == null || !request.getDestinationAirportIata().matches("^[A-Z]{3}$")) {
            previewRow.addError("destinationAirportIata", "Destination airport IATA must be 3 letters");
        }

        // DateTime validation
        if (request.getScheduledDeparture() == null) {
            previewRow.addError("scheduledDeparture", "Scheduled departure is required");
        }
        if (request.getScheduledArrival() == null) {
            previewRow.addError("scheduledArrival", "Scheduled arrival is required");
        }
    }

    /**
     * Validates business rules
     */
    private void validateBusinessRules(FlightExcelImportRequest request, PreviewRow previewRow) {
        // Time sequence validation
        if (!request.isValidTimeSequence()) {
            previewRow.addError("Arrival time must be after departure time");
        }

        // Route validation
        if (!request.isValidRoute()) {
            previewRow.addError("Origin and destination airports must be different");
        }

        // Via airports validation
        if (!request.isValidViaAirports()) {
            previewRow.addError("Via airports cannot include origin or destination");
        }

        // Past date validation
        LocalDate flightDate = request.getFlightDate();
        if (flightDate != null && flightDate.isBefore(LocalDate.now())) {
            previewRow.addError("scheduledDeparture", "Flight date cannot be in the past");
        }
    }

    /**
     * Resolves IATA codes to internal IDs and validates references
     */
    private FlightRequest resolveReferences(FlightExcelImportRequest request, PreviewRow previewRow) {
        FlightRequest.FlightRequestBuilder builder = FlightRequest.builder()
                .flightNumber(request.getFlightNumber().trim())
                .scheduledDeparture(request.getScheduledDeparture())
                .scheduledArrival(request.getScheduledArrival())
                .status(request.getFlightStatus());

        // Resolve airline
        Optional<AirlineDto> airline = referenceServiceClient.getAirlineByIata(request.getAirlineIata());
        if (airline.isEmpty()) {
            previewRow.addError("airlineIata", "Airline with IATA '" + request.getAirlineIata() + "' not found");
            return null;
        }
        builder.airlineId(airline.get().getId());

        // Resolve aircraft
        Optional<AircraftDto> aircraft = referenceServiceClient.getAircraftByRegistration(request.getAircraftRegistration());
        if (aircraft.isEmpty()) {
            previewRow.addError("aircraftRegistration", "Aircraft with registration '" + request.getAircraftRegistration() + "' not found");
            return null;
        }
        builder.aircraftId(aircraft.get().getId());

        // Resolve airports
        Optional<AirportDto> originAirport = referenceServiceClient.getAirportByIata(request.getOriginAirportIata());
        if (originAirport.isEmpty()) {
            previewRow.addError("originAirportIata", "Origin airport '" + request.getOriginAirportIata() + "' not found");
            return null;
        }

        Optional<AirportDto> destinationAirport = referenceServiceClient.getAirportByIata(request.getDestinationAirportIata());
        if (destinationAirport.isEmpty()) {
            previewRow.addError("destinationAirportIata", "Destination airport '" + request.getDestinationAirportIata() + "' not found");
            return null;
        }

        // Resolve via airports if present
        List<Long> viaAirportIds = null;
        if (request.getViaAirportIatas() != null && !request.getViaAirportIatas().isEmpty()) {
            viaAirportIds = new ArrayList<>();
            for (String viaIata : request.getViaAirportIatas()) {
                Optional<AirportDto> viaAirport = referenceServiceClient.getAirportByIata(viaIata.trim());
                if (viaAirport.isEmpty()) {
                    previewRow.addError("viaAirportIatas", "Via airport '" + viaIata + "' not found");
                    return null;
                }
                viaAirportIds.add(viaAirport.get().getId());
            }
        }

        // Find or create route
        Long routeId = findOrCreateRoute(originAirport.get().getId(), destinationAirport.get().getId(), 
                                       viaAirportIds, previewRow);
        if (routeId == null) {
            return null;
        }
        builder.routeId(routeId);

        return builder.build();
    }

    /**
     * Finds existing route or creates new one
     */
    private Long findOrCreateRoute(Long originId, Long destinationId, List<Long> viaAirportIds, PreviewRow previewRow) {
        try {
            // Try to find existing route
            List<RouteResponse> existingRoutes = routeService.getRoutesBetweenAirports(originId, destinationId);
            
            for (RouteResponse route : existingRoutes) {
                if (isRouteMatching(route, viaAirportIds)) {
                    return route.getId();
                }
            }

            // Route doesn't exist, mark for warning
            previewRow.addWarning("New route will be created: " + getRouteDescription(originId, destinationId, viaAirportIds));
            
            // Return a placeholder - actual route creation happens during import
            return -1L; // Special value indicating route needs creation
            
        } catch (Exception e) {
            previewRow.addError("route", "Error processing route: " + e.getMessage());
            return null;
        }
    }

    /**
     * Checks if route matches via airports
     */
    private boolean isRouteMatching(RouteResponse route, List<Long> viaAirportIds) {
        List<Long> routeViaIds = route.getViaAirports() != null 
            ? route.getViaAirports().stream().map(AirportDto::getId).collect(Collectors.toList())
            : new ArrayList<>();

        List<Long> requestViaIds = viaAirportIds != null ? viaAirportIds : new ArrayList<>();
        
        return routeViaIds.equals(requestViaIds);
    }

    /**
     * Validates flight uniqueness
     */
    private void validateFlightUniqueness(FlightRequest request, PreviewRow previewRow) {
        LocalDate flightDate = request.getScheduledDeparture().toLocalDate();
        boolean exists = flightRepository.existsByFlightNumberAndDate(request.getFlightNumber(), flightDate);
        
        if (exists) {
            previewRow.addError("flightNumber", 
                "Flight " + request.getFlightNumber() + " already exists for date " + flightDate);
        }
    }

    /**
     * Gets route description for warnings
     */
    private String getRouteDescription(Long originId, Long destinationId, List<Long> viaAirportIds) {
        // This is a simplified description - in production you might want to resolve airport names
        StringBuilder desc = new StringBuilder("Route ");
        desc.append(originId);
        if (viaAirportIds != null && !viaAirportIds.isEmpty()) {
            desc.append(" via ").append(viaAirportIds.stream().map(Object::toString).collect(Collectors.joining(",")));
        }
        desc.append(" to ").append(destinationId);
        return desc.toString();
    }
}