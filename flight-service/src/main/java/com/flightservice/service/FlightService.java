package com.flightservice.service;

import com.flightservice.client.ReferenceServiceClient;
import com.flightservice.dto.request.FlightRequest;
import com.flightservice.dto.response.FlightResponse;
import com.flightservice.dto.response.RouteResponse;
import com.flightservice.entity.Flight;
import com.flightservice.entity.Route;
import com.flightservice.enums.FlightStatus;
import com.flightservice.event.FlightEventPublisher;
import com.flightservice.exception.BusinessException;
import com.flightservice.exception.ResourceNotFoundException;
import com.flightservice.mapper.FlightMapper;
import com.flightservice.repository.FlightRepository;
import com.flightservice.repository.RouteRepository;
import com.flightservice.util.ValidationUtils;
import com.flightservice.config.CacheConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;


/**
 * Flight Service - Business logic for flight operations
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
    private final ValidationUtils validationUtils;
    private final CacheManager cacheManager;
    private final ApplicationContext applicationContext;

    // ===================== CREATE OPERATIONS =====================

    /**
     * Creates a new flight with simplified validation
     */



    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.FLIGHTS_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.FLIGHTS_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
    })
    public FlightResponse createFlight(FlightRequest request) {
        log.info("Creating flight: {}", request.getFlightNumber());

        // Validate using centralized validation utilities
        LocalDate flightDate = getFlightDate(request.getScheduledDeparture());
        validationUtils.validateFlightNumberUniqueness(request.getFlightNumber(), flightDate);
        validationUtils.validateRouteExists(request.getRouteId());
        validationUtils.validateRouteIsActive(request.getRouteId());
        validationUtils.validateAirlineExists(request.getAirlineId());
        validationUtils.validateAircraftExists(request.getAircraftId());
        
        // Basic business logic validation
        validateFlightBusinessRules(request);
        
        Route route = findRouteById(request.getRouteId());
        Flight flight = flightMapper.toEntity(request);
        flight.setRoute(route);
        Flight savedFlight = flightRepository.save(flight);

        // Publish event outside transaction
        publishFlightCreatedAsync(savedFlight);

        // Clear pagination caches after transaction
        evictPaginationCaches();

        FlightResponse response = flightMapper.toResponse(savedFlight);
        enrichFlightResponse(response, savedFlight);

        log.info("Successfully created flight with ID: {} and flight number: {}", savedFlight.getId(), savedFlight.getFlightNumber());
        return response;
    }

    // ===================== UPDATE OPERATIONS =====================

    /**
     * Updates an existing flight
     */
    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = CacheConfig.FLIGHTS_CACHE, key = "#id"),
                    @CacheEvict(value = CacheConfig.FLIGHTS_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
                    @CacheEvict(value = CacheConfig.FLIGHTS_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
            },
            put = @CachePut(value = CacheConfig.FLIGHTS_CACHE, key = "#id")
    )
    public FlightResponse updateFlight(Long id, FlightRequest request) {
        log.info("Updating flight: {}", id);

        Flight existingFlight = findFlightById(id);
        
        // Validate using centralized validation utilities for updates
        LocalDate flightDate = getFlightDate(request.getScheduledDeparture());
        validationUtils.validateFlightNumberUniquenessForUpdate(request.getFlightNumber(), flightDate, id);
        
        // Basic business logic validation
        validateFlightBusinessRules(request);

        // Only validate references if they changed
        if (hasReferenceChanges(request, existingFlight)) {
            if (request.getRouteId() != null && !request.getRouteId().equals(existingFlight.getRoute().getId())) {
                validationUtils.validateRouteExists(request.getRouteId());
                validationUtils.validateRouteIsActive(request.getRouteId());
                Route newRoute = findRouteById(request.getRouteId());
                existingFlight.setRoute(newRoute);
            }
            if (request.getAirlineId() != null && !request.getAirlineId().equals(existingFlight.getAirlineId())) {
                validationUtils.validateAirlineExists(request.getAirlineId());
            }
            if (request.getAircraftId() != null && !request.getAircraftId().equals(existingFlight.getAircraftId())) {
                validationUtils.validateAircraftExists(request.getAircraftId());
            }
        }

        flightMapper.updateEntity(request, existingFlight);
        Flight updatedFlight = flightRepository.save(existingFlight);

        publishFlightUpdatedAsync(updatedFlight);

        // Clear pagination caches after transaction
        evictPaginationCaches();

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

        // Clear pagination caches after transaction  
        evictPaginationCaches();

        FlightResponse response = flightMapper.toResponse(updatedFlight);
        enrichFlightResponse(response, updatedFlight);

        return response;
    }

    /**
     * Soft deletes a flight
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.FLIGHTS_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.FLIGHTS_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.FLIGHTS_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
    })
    public void deleteFlight(Long id) {
        log.info("Deleting flight: {}", id);

        Flight flight = findFlightById(id);

        if (flight.getStatus() == FlightStatus.EN_ROUTE) {
            throw new BusinessException("Cannot delete flight that is currently en route");
        }

        flight.setActive(false);
        flightRepository.save(flight);

        publishFlightDeletedAsync(flight);

        // Clear pagination caches after transaction
        evictPaginationCaches();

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
     * Strategic caching: Cache flight entities, enrich after cache retrieval
     */
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.FLIGHTS_CACHE, key = "'all:' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public Page<FlightResponse> getAllFlights(Pageable pageable) {
        log.debug("Retrieving all active flights with pagination");

        Page<Flight> flights = flightRepository.findByActiveTrue(pageable);
        return flights.map(flight -> {
            FlightResponse response = flightMapper.toResponse(flight);
            enrichFlightResponse(response, flight);
            return response;
        });
    }

    /**
     * Gets flights by date
     * Strategic caching: Cache flight entities, enrich after cache retrieval
     */
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.FLIGHTS_CACHE, key = "'date:' + #date + ':' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public Page<FlightResponse> getFlightsByDate(LocalDate date, Pageable pageable) {
        log.debug("Retrieving flights for date: {}", date);

        Page<Flight> flights = flightRepository.findFlightsByDate(date, pageable);
        return flights.map(flight -> {
            FlightResponse response = flightMapper.toResponse(flight);
            enrichFlightResponse(response, flight);
            return response;
        });
    }

    /**
     * Gets flights by date range with optional airline filter
     */
    @Transactional(readOnly = true)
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
    @Transactional(readOnly = true)
    public Page<FlightResponse> getFlightsByStatus(FlightStatus status, Pageable pageable) {
        log.debug("Retrieving flights with status: {}", status);

        Page<Flight> flights = flightRepository.findByStatusAndActiveTrue(status, pageable);
        return flights.map(flight -> {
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

    /**
     * Validates flight business rules (time sequence, date constraints, etc.)
     */
    private void validateFlightBusinessRules(FlightRequest request) {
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
    }

    private boolean hasReferenceChanges(FlightRequest request, Flight existingFlight) {
        return (request.getAirlineId() != null && !request.getAirlineId().equals(existingFlight.getAirlineId())) ||
                (request.getAircraftId() != null && !request.getAircraftId().equals(existingFlight.getAircraftId())) ||
                (request.getRouteId() != null && !request.getRouteId().equals(existingFlight.getRoute().getId()));
    }

    private void enrichFlightResponse(FlightResponse response, Flight flight) {
        // Hesaplanan alanlar
        response.setFlightDate(getFlightDate(flight.getScheduledDeparture()));
        response.setIsOvernightFlight(isOvernightFlight(flight.getScheduledDeparture(), flight.getScheduledArrival()));
        response.setScheduledDurationMinutes(calculateDurationMinutes(flight.getScheduledDeparture(), flight.getScheduledArrival()));
        response.setActualDurationMinutes(calculateDurationMinutes(flight.getActualDeparture(), flight.getActualArrival()));
        response.setIsDelayed(isFlightDelayed(flight.getScheduledDeparture(), flight.getActualDeparture()));
        // Airline ve Aircraft bilgilerini doldur
        response.setAirline(
            referenceServiceClient.getAirlineById(flight.getAirlineId()).orElse(null)
        );

        response.setAircraft(
            referenceServiceClient.getAircraftById(flight.getAircraftId()).orElse(null)
        );

        // Route bilgilerini RouteService mantığıyla doldur
        enrichRouteInFlightResponse(response.getRoute(), flight.getRoute());
    }

    /**
     * Route içindeki tüm bilgileri doldurur (RouteService mantığıyla aynı)
     */
    private void enrichRouteInFlightResponse(RouteResponse response, Route route) {
        if (response == null || route == null) return;

        // Route'un hesaplanan alanlarını doldur
        response.setIsDirectRoute(route.getViaAirportIds() == null || route.getViaAirportIds().isEmpty());
        response.setSegmentCount((route.getViaAirportIds() != null ? route.getViaAirportIds().size() : 0) + 1);
        response.setFlightCount((long) route.getFlights().size());

        // All airport IDs listesini oluştur
        List<Long> allAirportIds = new java.util.ArrayList<>();
        allAirportIds.add(route.getOriginAirportId());
        if (route.getViaAirportIds() != null) {
            allAirportIds.addAll(route.getViaAirportIds());
        }
        allAirportIds.add(route.getDestinationAirportId());
        response.setAllAirportIds(allAirportIds);

        // Airport detaylarını parallel olarak al
        var originFuture = CompletableFuture.supplyAsync(() ->
            referenceServiceClient.getAirportById(route.getOriginAirportId()).orElse(null));
        var destinationFuture = CompletableFuture.supplyAsync(() ->
            referenceServiceClient.getAirportById(route.getDestinationAirportId()).orElse(null));

        response.setOriginAirport(originFuture.join());
        response.setDestinationAirport(destinationFuture.join());

        // Via airports varsa onları da doldur
        if (route.getViaAirportIds() != null && !route.getViaAirportIds().isEmpty()) {
            var viaAirportsFutures = route.getViaAirportIds().stream()
                .map(id -> CompletableFuture.supplyAsync(() ->
                    referenceServiceClient.getAirportById(id).orElse(null)))
                .toList();

            var viaAirports = viaAirportsFutures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .toList();

            response.setViaAirports(viaAirports);
        } else {
            response.setViaAirports(List.of());
        }
    }

    /**
     * Intelligently evicts pagination caches after flight operations
     */
    private void evictPaginationCaches() {
        try {
            var cache = cacheManager.getCache(CacheConfig.FLIGHTS_CACHE);
            if (cache != null) {
                // Instead of clearing all caches, we clear cache entries that match pagination patterns
                // This is a simplified approach - in a real production system, you might use a more
                // sophisticated pattern-based cache eviction using Redis patterns
                cache.clear();
                log.debug("Evicted pagination caches after flight operation");
            }
        } catch (Exception e) {
            log.warn("Failed to evict pagination caches: {}", e.getMessage());
        }
    }

    // ===================== CACHE WARMING =====================

    /**
     * Warms up flight caches proactively for better frontend performance
     * Call this method when user navigates to flights page
     */
    public void warmUpFlightCaches() {
        log.debug("Warming up flight caches...");
        try {
            var defaultPageable = PageRequest.of(0, 20);
            var page2 = PageRequest.of(1, 20);
            var page3 = PageRequest.of(2, 20);

            CompletableFuture.runAsync(() -> {
                try {
                    var proxy = getProxy();
                    proxy.getAllFlights(defaultPageable); // self proxy kullanımı
                    proxy.getAllFlights(page2);
                    proxy.getAllFlights(page3);
                    log.debug("Flight pagination cache warmed up successfully");
                } catch (Exception e) {
                    log.warn("Failed to warm up flight pagination cache: {}", e.getMessage());
                }
            });

            CompletableFuture.runAsync(() -> {
                try {
                    var proxy = getProxy();
                    proxy.getFlightsByDate(LocalDate.now(), defaultPageable); // self proxy kullanımı
                    log.debug("Today's flights cache warmed up successfully");
                } catch (Exception e) {
                    log.warn("Failed to warm up today's flights cache: {}", e.getMessage());
                }
            });

        } catch (Exception e) {
            log.error("Failed to initiate flight cache warming: {}", e.getMessage());
        }
    }

    /**
     * Warms up flight caches for a specific date range
     * Useful for date-based flight queries
     */
    public void warmUpFlightCachesForDateRange(LocalDate startDate, LocalDate endDate) {
        log.debug("Warming up flight caches for date range: {} to {}", startDate, endDate);

        CompletableFuture.runAsync(() -> {
            try {
                var defaultPageable = PageRequest.of(0, 20);
                var proxy = getProxy();
                // Warm up date range queries
                proxy.getFlightsByDateRange(startDate, endDate, null, defaultPageable);

                // Warm up individual date queries for each day in range
                LocalDate currentDate = startDate;
                while (!currentDate.isAfter(endDate) && currentDate.isBefore(startDate.plusDays(7))) { // Limit to 1 week
                    proxy.getFlightsByDate(currentDate, defaultPageable);
                    currentDate = currentDate.plusDays(1);
                }

                log.debug("Flight date range caches warmed up successfully");
            } catch (Exception e) {
                log.warn("Failed to warm up flight date range caches: {}", e.getMessage());
            }
        });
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

    private FlightService getProxy() {
        return applicationContext.getBean(FlightService.class);
    }
}