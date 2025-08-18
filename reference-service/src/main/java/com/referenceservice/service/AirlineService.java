package com.referenceservice.service;

import com.referenceservice.config.CacheConfig;
import com.referenceservice.dto.request.AirlineRequest;
import com.referenceservice.dto.response.AirlineResponse;
import com.referenceservice.entity.Airline;
import com.referenceservice.exception.BusinessException;
import com.referenceservice.mapper.AirlineMapper;
import com.referenceservice.repository.AirlineRepository;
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
import com.referenceservice.exception.ResourceNotFoundException;
import com.referenceservice.exception.DuplicateResourceException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

/**
 * Service class for managing Airline entities and business operations.
 * Provides CRUD operations, validation, and business logic for airlines.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AirlineService {

    private final AirlineRepository airlineRepository;
    private final AirlineMapper airlineMapper;
    private final EventPublisherService eventPublisherService;

    /**
     * Creates a new airline with validation
     *
     * @param request the airline creation request containing airline details
     * @return created airline response DTO
     * @throws IllegalArgumentException if IATA or ICAO code already exists
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN, condition = "#result.active")
    })
    public AirlineResponse createAirline(AirlineRequest request) {
        log.info("Creating new airline with IATA code: {}", request.getIata());

        try {
            Airline airline = airlineMapper.toEntity(request);
            Airline savedAirline = airlineRepository.save(airline);

            eventPublisherService.publishAirlineCreated(savedAirline);

            log.info("Successfully created airline with ID: {} and IATA code: {}, cache evicted",
                    savedAirline.getId(), savedAirline.getIata());

            return airlineMapper.toResponse(savedAirline);
        } catch (DataIntegrityViolationException e) {
            log.warn("Data integrity violation occurred while creating airline: {}", e.getMessage());

            if(e.getMessage().contains("idx_airline_iata") || e.getMessage().contains("iata")) {
                throw new DuplicateResourceException("Airline with IATA code '" + request.getIata() + "' already exists."); // IllegalArgumentException değil
            } else if (e.getMessage().contains("idx_airline_icao") || e.getMessage().contains("icao")) {
                throw new DuplicateResourceException("Airline with ICAO code '" + request.getIcao() + "' already exists."); // IllegalArgumentException değil
            }

            throw new BusinessException("An error occurred while creating airline."); // "Airport" değil, "Airline"
        }
    }

    /**
     * Updates an existing airline with validation
     *
     * @param id the ID of the airline to update
     * @param request the airline update request containing new values
     * @return updated airline response DTO
     * @throws RuntimeException if airline not found
     * @throws IllegalArgumentException if IATA or ICAO code conflicts with another airline
     */
    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = "#id"),
                    @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = "'iata:' + #request.iata"),
                    @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
                    @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
            },
            put = @CachePut(value = CacheConfig.AIRLINES_CACHE, key = "#id")
    )
    public AirlineResponse updateAirline(Long id, AirlineRequest request) {
        log.info("Updating airline with ID: {}", id);

        try {
            Airline existingAirline = airlineRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Airline not found with ID: " + id));

            airlineMapper.updateEntity(request, existingAirline);
            Airline updatedAirline = airlineRepository.save(existingAirline);

            eventPublisherService.publishAirlineUpdated(updatedAirline);

            log.info("Successfully updated airline with ID: {}, cache updated", id);

            return airlineMapper.toResponse(updatedAirline);
        } catch (DataIntegrityViolationException e) {
            log.warn("Data integrity violation occurred while updating airline: {}", e.getMessage());

            if(e.getMessage().contains("idx_airline_iata") || e.getMessage().contains("iata")) {
                throw new DuplicateResourceException("Airline with IATA code '" + request.getIata() + "' already exists."); // IllegalArgumentException değil
            }
            else if (e.getMessage().contains("idx_airline_icao") || e.getMessage().contains("icao")) {
                throw new DuplicateResourceException("Airline with ICAO code '" + request.getIcao() + "' already exists."); // IllegalArgumentException değil
            }

            throw new BusinessException("An error occurred while updating airline."); // "Airport" değil, "Airline"
        }
    }

    /**
     * Retrieves an airline by its ID
     *
     * @param id the ID of the airline to retrieve
     * @return airline response DTO
     * @throws RuntimeException if airline not found
     */
    @Cacheable(value = CacheConfig.AIRLINES_CACHE, key = "#id")
    public AirlineResponse getAirlineById(Long id) {
        log.debug("Retrieving airline with ID: {} (checking cache first)", id);

        Airline airline = airlineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airline not found with ID: " + id));

        return airlineMapper.toResponse(airline);
    }

    /**
     * Retrieves an airline by its IATA code
     *
     * @param iata the IATA code of the airline to retrieve
     * @return airline response DTO
     * @throws RuntimeException if airline not found
     */
    @Cacheable(value = CacheConfig.AIRLINES_CACHE, key = "'iata:' + #iata")
    public AirlineResponse getAirlineByIata(String iata) {
        log.debug("Retrieving airline with IATA code: {} (checking cache first)", iata);

        Airline airline = airlineRepository.findByIataIgnoreCase(iata)
                .orElseThrow(() -> new ResourceNotFoundException("Airline not found with IATA code: " + iata));

        return airlineMapper.toResponse(airline);
    }

    /**
     * Retrieves all active airlines with pagination
     *
     * @param pageable pagination information
     * @return page of airline response DTOs
     */
    public Page<AirlineResponse> getAllActiveAirlines(Pageable pageable) {
        log.debug("Retrieving all active airlines with pagination");

        Page<Airline> airlines = airlineRepository.findByActiveTrue(pageable);
        return airlines.map(airlineMapper::toResponse);
    }

    /**
     * Retrieves all active airlines without pagination
     *
     * @return list of all active airline response DTOs
     */
    @Cacheable(value = CacheConfig.AIRLINES_CACHE, key = "'active:true'")
    public List<AirlineResponse> getAllActiveAirlines() {
        log.debug("Retrieving all active airlines (checking cache first)");

        List<Airline> airlines = airlineRepository.findByActiveTrue();
        return airlineMapper.toResponse(airlines);
    }

    /**
     * Retrieves all active airlines ordered by name for dropdown purposes
     *
     * @return list of active airlines ordered by name
     */
    @Cacheable(value = CacheConfig.AIRLINES_CACHE, key = "'dropdown'")
    public List<AirlineResponse> getAllActiveAirlinesOrderedByName() {
        log.debug("Retrieving all active airlines ordered by name (checking cache first)");

        List<Airline> airlines = airlineRepository.findByActiveOrderByName(true);
        return airlineMapper.toResponse(airlines);
    }

    /**
     * Retrieves airlines by country and active status
     *
     * @param country the country to filter by
     * @param active the active status to filter by
     * @return list of airline response DTOs matching the criteria
     */
    public List<AirlineResponse> getAirlinesByCountryAndActive(String country, Boolean active) {
        log.debug("Retrieving airlines by country: {} and active: {}", country, active);

        List<Airline> airlines = airlineRepository.findByCountryIgnoreCaseAndActive(country, active);
        return airlineMapper.toResponse(airlines);
    }

    /**
     * Searches airlines by name
     *
     * @param searchTerm the term to search for in airline name
     * @return list of airline response DTOs matching the search criteria
     */
    public List<AirlineResponse> searchAirlines(String searchTerm) {
        log.debug("Searching airlines with term: {}", searchTerm);

        List<Airline> airlines = airlineRepository.searchByName(searchTerm);
        return airlineMapper.toResponse(airlines);
    }

    /**
     * Deactivates an airline by setting active status to false
     * Deactivated airlines cannot create new flights
     *
     * @param id the ID of the airline to deactivate
     * @throws RuntimeException if airline not found
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = "'iata:' + #request.iata"),
            @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
    })
    public void deactivateAirline(Long id) {
        log.info("Deactivating airline with ID: {}", id);

        Airline airline = airlineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airline not found with ID: " + id));

        airline.setActive(false);
        airlineRepository.save(airline);

        eventPublisherService.publishAirlineDeactivated(airline);

        log.info("Successfully deactivated airline with ID: {}, cache evicted", id);
    }

    /**
     * Permanently deletes an airline from the database
     * This is a hard delete operation and cannot be undone
     *
     * @param id the ID of the airline to delete permanently
     * @throws RuntimeException if airline not found
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = "'iata:' + #request.iata"),
            @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.AIRLINES_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
    })
    public void deleteAirline(Long id) {
        log.info("Permanently deleting airline with ID: {}", id);

        Airline airline = airlineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airline not found with ID: " + id));

        airlineRepository.delete(airline);

        eventPublisherService.publishAirlineDeleted(airline);

        log.info("Successfully deleted airline with ID: {}, cache evicted", id);
    }
}