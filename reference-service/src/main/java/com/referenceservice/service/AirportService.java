package com.referenceservice.service;

import com.referenceservice.config.CacheConfig;
import com.referenceservice.dto.request.AirportRequest;
import com.referenceservice.dto.response.AirportResponse;
import com.referenceservice.entity.Airport;
import com.referenceservice.entity.enums.AirportType;
import com.referenceservice.exception.ResourceNotFoundException;
import com.referenceservice.mapper.AirportMapper;
import com.referenceservice.repository.AirportRepository;
import com.referenceservice.util.ValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for managing Airport entities and business operations.
 * Provides CRUD operations, validation, and business logic for airports.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AirportService {

    private final AirportRepository airportRepository;
    private final AirportMapper airportMapper;
    private final EventPublisherService eventPublisherService;
    private final ValidationUtils validationUtils;

    /**
     * Creates a new airport with validation
     * @param request the airport creation request containing airport details
     * @return created airport response DTO
     * @throws IllegalArgumentException if IATA or ICAO code already exists
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN, condition = "#result.active")
    })
    public AirportResponse createAirport(AirportRequest request) {
        log.info("Creating new airport with IATA code: {}", request.getIata());

        // Validate using centralized validation utilities
        validationUtils.validateAirportIataUniqueness(request.getIata());

        Airport airport = airportMapper.toEntity(request);
        Airport savedAirport = airportRepository.save(airport);

        eventPublisherService.publishAirportCreated(savedAirport);

        log.info("Successfully created airport with ID: {} and IATA code: {}, cache evicted",
                savedAirport.getId(), savedAirport.getIata());

        return airportMapper.toResponse(savedAirport);
    }

    /**
     * Updates an existing airport with validation
     *
     * @param id the ID of the airport to update
     * @param request the airport update request containing new values
     * @return updated airport response DTO
     * @throws RuntimeException if airport not found
     * @throws IllegalArgumentException if IATA or ICAO code conflicts with another airport
     */
    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = "#id"),
                    @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = "'iata:' + #request.iata"),
                    @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
                    @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
            },
            put = @CachePut(value = CacheConfig.AIRPORTS_CACHE, key = "#id")
    )
    public AirportResponse updateAirport(Long id, AirportRequest request) {
        log.info("Updating airport with ID: {}", id);

        Airport existingAirport = airportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airport not found with ID: " + id));

        // Validate using centralized validation utilities for updates
        validationUtils.validateAirportIataUniquenessForUpdate(request.getIata(), id);

        airportMapper.updateEntity(request, existingAirport);
        Airport updatedAirport = airportRepository.save(existingAirport);

        eventPublisherService.publishAirportUpdated(updatedAirport);

        log.info("Successfully updated airport with ID: {}", id);

        return airportMapper.toResponse(updatedAirport);
    }

    /**
     * Retrieves an airport by its ID
     *
     * @param id the ID of the airport to retrieve
     * @return airport response DTO
     * @throws RuntimeException if airport not found
     */
    @Cacheable(value = CacheConfig.AIRPORTS_CACHE, key = "#id")
    public AirportResponse getAirportById(Long id) {
        log.debug("Retrieving airport with ID: {} (checking cache first)", id);

        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airport not found with ID: " + id));

        return airportMapper.toResponse(airport);
    }

    /**
     * Retrieves an airport by its IATA code
     *
     * @param iata the IATA code of the airport to retrieve
     * @return airport response DTO
     * @throws RuntimeException if airport not found
     */
    @Cacheable(value = CacheConfig.AIRPORTS_CACHE, key = "'iata:' + #iata")
    public AirportResponse getAirportByIata(String iata) {
        log.debug("Retrieving airport with IATA code: {} (checking cache first)", iata);

        Airport airport = airportRepository.findByIataIgnoreCase(iata)
                .orElseThrow(() -> new ResourceNotFoundException("Airport not found with IATA code: " + iata));

        return airportMapper.toResponse(airport);
    }

    /**
     * Retrieves all airports (active + inactive) with pagination
     *
     * @param pageable pagination information
     * @return page of airport response DTOs
     */
    public Page<AirportResponse> getAllAirports(Pageable pageable) {
        log.debug("Retrieving all airports (active + inactive) with pagination");

        Page<Airport> airports = airportRepository.findAll(pageable);
        return airports.map(airportMapper::toResponse);
    }

    /**
     * Retrieves all active airports with pagination
     *
     * @param pageable pagination information
     * @return page of airport response DTOs
     */
    public Page<AirportResponse> getAllActiveAirports(Pageable pageable) {
        log.debug("Retrieving all active airports with pagination");

        Page<Airport> airports = airportRepository.findByActiveTrue(pageable);
        return airports.map(airportMapper::toResponse);
    }

    /**
     * Retrieves all active airports without pagination
     *
     * @return list of all active airport response DTOs
     */
    @Cacheable(value = CacheConfig.AIRPORTS_CACHE, key = "'active:true'")
    public List<AirportResponse> getAllActiveAirports() {
        log.debug("Retrieving all active airports (checking cache first)");

        List<Airport> airports = airportRepository.findByActiveTrue();
        return airportMapper.toResponse(airports);
    }

    /**
     * Retrieves airports by type and active status
     *
     * @param type the airport type to filter by
     * @param active the active status to filter by
     * @return list of airport response DTOs matching the criteria
     */
    public List<AirportResponse> getAirportsByTypeAndActive(AirportType type, Boolean active) {
        log.debug("Retrieving airports by type: {} and active: {}", type, active);

        List<Airport> airports = airportRepository.findByTypeAndActive(type, active);
        return airportMapper.toResponse(airports);
    }

    /**
     * Searches airports by name or city
     *
     * @param searchTerm the term to search for in airport name or city
     * @return list of airport response DTOs matching the search criteria
     */
    public List<AirportResponse> searchAirports(String searchTerm) {
        log.debug("Searching airports with term: {}", searchTerm);

        List<Airport> airports = airportRepository.searchByNameOrCity(searchTerm);
        return airportMapper.toResponse(airports);
    }

    /**
     * Deactivates an airport by setting active status to false
     * Deactivated airports cannot be used for new flight creation
     *
     * @param id the ID of the airport to deactivate
     * @throws RuntimeException if airport not found
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
    })
    public void deactivateAirport(Long id) {
        log.info("Deactivating airport with ID: {}", id);

        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airport not found with ID: " + id));

        airport.setActive(false);
        airportRepository.save(airport);

        // Event publishing transaction içinde
        eventPublisherService.publishAirportDeactivated(airport);

        log.info("Successfully deactivated airport with ID: {}", id);
    }

    /**
     * Permanently deletes an airport from the database
     * This is a hard delete operation and cannot be undone
     *
     * @param id the ID of the airport to delete permanently
     * @throws RuntimeException if airport not found
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.AIRPORTS_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
    })
    public void deleteAirport(Long id) {
        log.info("Permanently deleting airport with ID: {}", id);

        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airport not found with ID: " + id));

        // Event'i önce publish et (çünkü delete'ten sonra entity yok olacak)
        eventPublisherService.publishAirportDeleted(airport);

        airportRepository.delete(airport);

        log.info("Successfully deleted airport with ID: {}", id);
    }
}