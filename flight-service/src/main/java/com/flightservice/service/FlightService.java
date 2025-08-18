package com.flightservice.service;

import com.flightservice.client.ReferenceServiceClient;
import com.flightservice.dto.request.FlightRequest;
import com.flightservice.dto.response.FlightResponse;
import com.flightservice.entity.Flight;
import com.flightservice.entity.Route;
import com.flightservice.enums.FlightStatus;
import com.flightservice.event.FlightEventPublisher;
import com.flightservice.exception.BusinessException;
import com.flightservice.exception.ResourceNotFoundException;
import com.flightservice.mapper.FlightMapper;
import com.flightservice.repository.FlightRepository;
import com.flightservice.repository.RouteRepository;
import com.flightservice.service.cache.ReferenceDataCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Flight Service - Business logic for flight operations
 *
 * Follows reference service pattern:
 * - Simplified validation (cache-friendly)
 * - Business logic in service layer
 * - Minimal external service calls
 * - Event publishing outside transactions
 *
 * @author FMS Team
 * @version 2.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class FlightService {

    private final FlightRepository flightRepository;
    private final RouteRepository routeRepository;
    private final FlightMapper flightMapper;
    private final ReferenceServiceClient referenceServiceClient;
    private final FlightEventPublisher eventPublisher;
    private final ReferenceDataCacheService cacheService;

    // ===================== CREATE OPERATIONS =====================

    /**
     * Creates a new flight with simplified validation
     */
    @Transactional
    @CacheEvict(value = "flights", allEntries = true)
    public FlightResponse createFlight(FlightRequest request) {
        log.info("Creating flight: {}", request.getFlightNumber());

        validateFlightRequest(request);
        Route route = findRouteById(request.getRouteId());

        // Simple validation - detailed validation in background
        validateBasicReferences(request);

        Flight flight = flightMapper.toEntity(request);
        flight.setRoute(route);
        Flight savedFlight = flightRepository.save(flight);

        // Publish event outside transaction
        publishFlightCreatedAsync(savedFlight);

        FlightResponse response = flightMapper.toResponse(savedFlight);
        enrichFlightResponse(response, savedFlight);

        log.info("Successfully created flight with ID: {}", savedFlight.getId());
        return response;
    }

    // ===================== UPDATE OPERATIONS =====================

    /**
     * Updates an existing flight
     */
    @Transactional
    @CacheEvict(value = "flights", allEntries = true)
    public FlightResponse updateFlight(Long id, FlightRequest request) {
        log.info("Updating flight: {}", id);

        Flight existingFlight = findFlightById(id);
        validateFlightRequest(request);

        // Handle route change
        if (request.getRouteId() != null && !request.getRouteId().equals(existingFlight.getRoute().getId())) {
            Route newRoute = findRouteById(request.getRouteId());
            existingFlight.setRoute(newRoute);
        }

        // Only validate references if they changed
        if (hasReferenceChanges(request, existingFlight)) {
            validateBasicReferences(request);
        }

        flightMapper.updateEntity(request, existingFlight);
        Flight updatedFlight = flightRepository.save(existingFlight);

        publishFlightUpdatedAsync(updatedFlight);

        FlightResponse response = flightMapper.toResponse(updatedFlight);
        enrichFlightResponse(response, updatedFlight);

        log.info("Successfully updated flight with ID: {}", id);
        return response;
    }

    /**
     * Updates flight status with business rules
     */
    @Transactional
    public FlightResponse updateFlightStatus(Long id, FlightStatus newStatus) {
        log.info("Updating status for flight {}: {}", id, newStatus);

        Flight flight = findFlightById(id);
        FlightStatus previousStatus = flight.getStatus();

        // Validate status transition
        if (!flight.getStatus().canTransitionTo(newStatus)) {
            throw new BusinessException("Invalid status transition from " + flight.getStatus() + " to " + newStatus);
        }

        // Set actual times based on status
        LocalDateTime now = LocalDateTime.now();
        if (newStatus.requiresActualDeparture() && flight.getActualDeparture() == null) {
            flight.setActualDeparture(now);
        }
        if (newStatus.requiresActualArrival() && flight.getActualArrival() == null) {
            flight.setActualArrival(now);
        }

        flight.setStatus(newStatus);
        Flight updatedFlight = flightRepository.save(flight);

        publishStatusChangedAsync(updatedFlight, previousStatus.toString());

        FlightResponse response = flightMapper.toResponse(updatedFlight);
        enrichFlightResponse(response, updatedFlight);

        return response;
    }

    /**
     * Soft deletes a flight
     */
    @Transactional
    @CacheEvict(value = "flights", allEntries = true)
    public void deleteFlight(Long id) {
        log.info("Deleting flight: {}", id);

        Flight flight = findFlightById(id);

        if (flight.getStatus() == FlightStatus.EN_ROUTE) {
            throw new BusinessException("Cannot delete flight that is currently en route");
        }

        flight.setActive(false);
        flightRepository.save(flight);

        publishFlightDeletedAsync(flight);

        log.info("Successfully deleted flight with ID: {}", id);
    }

    // ===================== READ OPERATIONS =====================

    /**
     * Gets flight by ID with computed fields
     */
    public FlightResponse getFlightById(Long id) {
        log.debug("Retrieving flight with ID: {}", id);

        Flight flight = findFlightById(id);
        FlightResponse response = flightMapper.toResponse(flight);
        enrichFlightResponse(response, flight);

        return response;
    }

    /**
     * Gets all active flights with pagination
     */
    @Cacheable(value = "flights", key = "'all:' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public Page<FlightResponse> getAllFlights(Pageable pageable) {
        log.debug("Retrieving all active flights with pagination");

        return flightRepository.findByActiveTrue(pageable)
                .map(flight -> {
                    FlightResponse response = flightMapper.toResponse(flight);
                    enrichFlightResponse(response, flight);
                    return response;
                });
    }

    /**
     * Gets flights by date
     */
    @Cacheable(value = "flights", key = "'date:' + #date")
    public Page<FlightResponse> getFlightsByDate(LocalDate date, Pageable pageable) {
        log.debug("Retrieving flights for date: {}", date);

        return flightRepository.findFlightsByDate(date, pageable)
                .map(flight -> {
                    FlightResponse response = flightMapper.toResponse(flight);
                    enrichFlightResponse(response, flight);
                    return response;
                });
    }

    /**
     * Gets flights by date range with optional airline filter
     */
    public Page<FlightResponse> getFlightsByDateRange(LocalDate startDate, LocalDate endDate,
                                                      Long airlineId, Pageable pageable) {
        log.debug("Retrieving flights between {} and {} for airline {}", startDate, endDate, airlineId);

        Page<Flight> flights = (airlineId != null)
                ? flightRepository.findFlightsByAirlineAndDateRange(airlineId, startDate, endDate, pageable)
                : flightRepository.findFlightsByDateRange(startDate, endDate, pageable);

        return flights.map(flight -> {
            FlightResponse response = flightMapper.toResponse(flight);
            enrichFlightResponse(response, flight);
            return response;
        });
    }

    /**
     * Gets flights by status
     */
    public Page<FlightResponse> getFlightsByStatus(FlightStatus status, Pageable pageable) {
        log.debug("Retrieving flights with status: {}", status);

        return flightRepository.findByStatusAndActiveTrue(status, pageable)
                .map(flight -> {
                    FlightResponse response = flightMapper.toResponse(flight);
                    enrichFlightResponse(response, flight);
                    return response;
                });
    }

    /**
     * Checks if flight exists
     */
    public boolean flightExists(String flightNumber, LocalDate date) {
        return flightRepository.existsByFlightNumberAndDate(flightNumber, date);
    }

    // ===================== BUSINESS LOGIC METHODS =====================

    /**
     * Calculates flight date from scheduled departure
     */
    public LocalDate getFlightDate(LocalDateTime scheduledDeparture) {
        return scheduledDeparture != null ? scheduledDeparture.toLocalDate() : null;
    }

    /**
     * Checks if flight is overnight
     */
    public boolean isOvernightFlight(LocalDateTime departure, LocalDateTime arrival) {
        if (departure == null || arrival == null) {
            return false;
        }
        return !departure.toLocalDate().equals(arrival.toLocalDate());
    }

    /**
     * Calculates flight duration in minutes
     */
    public Long calculateDurationMinutes(LocalDateTime departure, LocalDateTime arrival) {
        if (departure == null || arrival == null) {
            return null;
        }
        return java.time.Duration.between(departure, arrival).toMinutes();
    }

    /**
     * Checks if flight is delayed
     */
    public boolean isFlightDelayed(LocalDateTime scheduledDeparture, LocalDateTime actualDeparture) {
        return actualDeparture != null && actualDeparture.isAfter(scheduledDeparture);
    }

    // ===================== PRIVATE HELPER METHODS =====================

    private Flight findFlightById(Long id) {
        return flightRepository.findById(id)
                .filter(Flight::getActive)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with ID: " + id));
    }

    private Route findRouteById(Long id) {
        return routeRepository.findById(id)
                .filter(Route::getActive)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found with ID: " + id));
    }

    private void validateFlightRequest(FlightRequest request) {
        // Basic time sequence validation
        if (request.getScheduledDeparture() != null && request.getScheduledArrival() != null) {
            if (!request.getScheduledArrival().isAfter(request.getScheduledDeparture())) {
                throw new IllegalArgumentException("Arrival time must be after departure time");
            }
        }

        // Past date validation
        LocalDate flightDate = getFlightDate(request.getScheduledDeparture());
        if (flightDate != null && flightDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Flight date cannot be in the past");
        }

        // Duplicate flight validation
        if (request.getFlightNumber() != null && flightDate != null) {
            if (flightRepository.existsByFlightNumberAndDate(request.getFlightNumber(), flightDate)) {
                throw new BusinessException("Flight " + request.getFlightNumber() + " already exists for " + flightDate);
            }
        }
    }

    private void validateBasicReferences(FlightRequest request) {
        // Simple existence check - cache-friendly
        try {
            // Check airline exists and active
            if (request.getAirlineId() != null) {
                var airline = referenceServiceClient.getAirlineById(request.getAirlineId());
                if (airline.isEmpty() || !airline.get().getActive()) {
                    throw new IllegalArgumentException("Airline not found or inactive: " + request.getAirlineId());
                }
            }

            // Check aircraft exists and active
            if (request.getAircraftId() != null) {
                var aircraft = referenceServiceClient.getAircraftById(request.getAircraftId());
                if (aircraft.isEmpty() || !aircraft.get().getActive()) {
                    throw new IllegalArgumentException("Aircraft not found or inactive: " + request.getAircraftId());
                }
            }

        } catch (Exception e) {
            log.warn("Reference validation failed: {}", e.getMessage());
            throw new IllegalArgumentException("Reference validation failed: " + e.getMessage());
        }
    }

    private boolean hasReferenceChanges(FlightRequest request, Flight existingFlight) {
        return (request.getAirlineId() != null && !request.getAirlineId().equals(existingFlight.getAirlineId())) ||
                (request.getAircraftId() != null && !request.getAircraftId().equals(existingFlight.getAircraftId())) ||
                (request.getRouteId() != null && !request.getRouteId().equals(existingFlight.getRoute().getId()));
    }

    private void enrichFlightResponse(FlightResponse response, Flight flight) {
        // Set computed fields
        response.setFlightDate(getFlightDate(flight.getScheduledDeparture()));
        response.setIsOvernightFlight(isOvernightFlight(flight.getScheduledDeparture(), flight.getScheduledArrival()));
        response.setScheduledDurationMinutes(calculateDurationMinutes(flight.getScheduledDeparture(), flight.getScheduledArrival()));
        response.setActualDurationMinutes(calculateDurationMinutes(flight.getActualDeparture(), flight.getActualArrival()));
        response.setIsDelayed(isFlightDelayed(flight.getScheduledDeparture(), flight.getActualDeparture()));
    }

    // ===================== ASYNC EVENT PUBLISHING =====================

    private void publishFlightCreatedAsync(Flight flight) {
        eventPublisher.publishFlightCreated(flight);
    }

    private void publishFlightUpdatedAsync(Flight flight) {
        eventPublisher.publishFlightUpdated(flight);
    }

    private void publishStatusChangedAsync(Flight flight, String previousStatus) {
        eventPublisher.publishStatusChanged(flight, previousStatus);
    }

    private void publishFlightDeletedAsync(Flight flight) {
        eventPublisher.publishFlightDeleted(flight);
    }
}