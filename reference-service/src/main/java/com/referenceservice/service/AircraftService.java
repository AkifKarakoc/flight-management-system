package com.referenceservice.service;

import com.referenceservice.config.CacheConfig;
import com.referenceservice.dto.request.AircraftRequest;
import com.referenceservice.dto.response.AircraftResponse;
import com.referenceservice.dto.response.AirlineResponse;
import com.referenceservice.entity.Aircraft;
import com.referenceservice.entity.Airline;
import com.referenceservice.entity.enums.AircraftModel;
import com.referenceservice.exception.BusinessException;
import com.referenceservice.mapper.AircraftMapper;
import com.referenceservice.repository.AircraftRepository;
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
import java.util.stream.Collectors;

/**
 * Service class for managing Aircraft entities and business operations.
 * Provides CRUD operations, validation, and business logic for aircraft.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AircraftService {

    private final AircraftRepository aircraftRepository;
    private final AirlineRepository airlineRepository;
    private final AircraftMapper aircraftMapper;
    private final EventPublisherService eventPublisherService;
    private final AirlineService airlineService;

    /**
     * Creates a new aircraft with validation
     *
     * @param request the aircraft creation request containing aircraft details
     * @return created aircraft response DTO
     * @throws IllegalArgumentException if registration number already exists or airline not found/inactive
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN, condition = "#result.active")
    })
    public AircraftResponse createAircraft(AircraftRequest request) {
        log.info("Creating new aircraft with registration: {}", request.getRegistrationNumber());

        try {
            Aircraft aircraft = aircraftMapper.toEntity(request);
            Aircraft savedAircraft = aircraftRepository.save(aircraft);

            eventPublisherService.publishAircraftCreated(savedAircraft);

            log.info("Successfully created aircraft with ID: {} and registration: {}, cache evicted",
                    savedAircraft.getId(), savedAircraft.getRegistrationNumber());

            return aircraftMapper.toResponse(savedAircraft);
        } catch (DataIntegrityViolationException e) {
            log.warn("Data integrity violation while creating aircraft: {}", e.getMessage());

            if(e.getMessage().contains("idx_aircraft_registration")) {
                throw new DuplicateResourceException("Aircraft with registration '" + request.getRegistrationNumber() + "' already exists.");
            }
            else if(e.getMessage().contains("fk_aircraft_airline")) {
                throw new ResourceNotFoundException("Airline with ID '" + request.getAirlineId() + "' does not exist.");
            }

            throw new BusinessException("An error occurred while creating aircraft.");
        }
    }

    /**
     * Updates an existing aircraft with validation
     *
     * @param id the ID of the aircraft to update
     * @param request the aircraft update request containing new values
     * @return updated aircraft response DTO
     * @throws RuntimeException if aircraft not found
     * @throws IllegalArgumentException if registration conflicts or airline invalid
     */
    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = "#id"),
                    @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = "'registration:' + #request.registrationNumber"),
                    @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
                    @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
            },
            put = @CachePut(value = CacheConfig.AIRCRAFT_CACHE, key = "#id")
    )
    public AircraftResponse updateAircraft(Long id, AircraftRequest request) {
        log.info("Updating aircraft with ID: {}", id);

        try {
            Aircraft existingAircraft = aircraftRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Aircraft not found with ID: " + id));

            validateAirlineIsActive(request.getAirlineId());

            aircraftMapper.updateEntity(request, existingAircraft);
            Aircraft updatedAircraft = aircraftRepository.save(existingAircraft);

            eventPublisherService.publishAircraftUpdated(updatedAircraft);

            log.info("Successfully updated aircraft with ID: {}, cache updated", id);

            return aircraftMapper.toResponse(updatedAircraft);
        } catch (DataIntegrityViolationException e) {
            log.warn("Data integrity violation while updating aircraft: {}", e.getMessage());

            if(e.getMessage().contains("idx_aircraft_registration")) {
                throw new DuplicateResourceException("Aircraft with registration '" + request.getRegistrationNumber() + "' already exists.");
            }
            else if(e.getMessage().contains("fk_aircraft_airline")) {
                throw new ResourceNotFoundException("Airline with ID '" + request.getAirlineId() + "' does not exist.");
            }

            throw new BusinessException("An error occurred while updating aircraft.");
        }
    }

    /**
     * Retrieves an aircraft by its ID
     *
     * @param id the ID of the aircraft to retrieve
     * @return aircraft response DTO
     * @throws RuntimeException if aircraft not found
     */
    @Cacheable(value = CacheConfig.AIRCRAFT_CACHE, key = "#id")
    public AircraftResponse getAircraftById(Long id) {
        log.debug("Retrieving aircraft with ID: {} (checking cache first)", id);

        Aircraft aircraft = aircraftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft not found with ID: " + id));

        return enrichWithAirlineInfo(aircraft); // Airline bilgisiyle birlikte dön
    }

    /**
     * Retrieves an aircraft by its registration number
     *
     * @param registrationNumber the registration number of the aircraft to retrieve
     * @return aircraft response DTO
     * @throws RuntimeException if aircraft not found
     */
    @Cacheable(value = CacheConfig.AIRCRAFT_CACHE, key = "'registration:' + #registrationNumber")
    public AircraftResponse getAircraftByRegistration(String registrationNumber) {
        log.debug("Retrieving aircraft with registration: {} (checking cache first)", registrationNumber);

        Aircraft aircraft = aircraftRepository.findByRegistrationNumberIgnoreCase(registrationNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft not found with registration: " + registrationNumber));

        return enrichWithAirlineInfo(aircraft); // Airline bilgisiyle birlikte dön
    }

    /**
     * Retrieves all active aircraft with pagination
     *
     * @param pageable pagination information
     * @return page of aircraft response DTOs
     */
    public Page<AircraftResponse> getAllActiveAircraft(Pageable pageable) {
        log.debug("Retrieving all active aircraft with pagination");

        Page<Aircraft> aircraft = aircraftRepository.findByActiveTrue(pageable);
        return aircraft.map(aircraftMapper::toResponse);
    }

    /**
     * Retrieves all active aircraft without pagination
     *
     * @return list of all active aircraft response DTOs
     */
    public List<AircraftResponse> getAllActiveAircraft() {
        log.debug("Retrieving all active aircraft");

        List<Aircraft> aircraft = aircraftRepository.findByActiveOrderByRegistrationNumber(true);
        return enrichWithAirlineInfo(aircraft); // Airline bilgisiyle birlikte dön
    }

    /**
     * Retrieves aircraft by airline ID
     *
     * @param airlineId the airline ID to filter by
     * @param active the active status to filter by
     * @return list of aircraft response DTOs for the specified airline
     */
    public List<AircraftResponse> getAircraftByAirline(Long airlineId, Boolean active) {
        log.debug("Retrieving aircraft by airline ID: {} and active: {}", airlineId, active);

        List<Aircraft> aircraft = aircraftRepository.findByAirlineIdAndActive(airlineId, active);
        return enrichWithAirlineInfo(aircraft); // Airline bilgisiyle birlikte dön
    }

    /**
     * Retrieves aircraft by model and active status
     *
     * @param model the aircraft model to filter by
     * @param active the active status to filter by
     * @return list of aircraft response DTOs with the specified model
     */
    public List<AircraftResponse> getAircraftByModel(AircraftModel model, Boolean active) {
        log.debug("Retrieving aircraft by model: {} and active: {}", model, active);

        List<Aircraft> aircraft = aircraftRepository.findByModelAndActive(model, active);
        return aircraftMapper.toResponse(aircraft);
    }

    /**
     * Retrieves aircraft by capacity range
     *
     * @param minCapacity minimum capacity (inclusive)
     * @param maxCapacity maximum capacity (inclusive)
     * @param active the active status to filter by
     * @return list of aircraft response DTOs within the capacity range
     */
    public List<AircraftResponse> getAircraftByCapacityRange(Integer minCapacity, Integer maxCapacity, Boolean active) {
        log.debug("Retrieving aircraft by capacity range: {}-{} and active: {}", minCapacity, maxCapacity, active);

        List<Aircraft> aircraft = aircraftRepository.findByCapacityRangeAndActive(minCapacity, maxCapacity, active);
        return aircraftMapper.toResponse(aircraft);
    }

    /**
     * Retrieves aircraft ordered by registration for dropdown purposes
     *
     * @return list of active aircraft ordered by registration number
     */
    public List<AircraftResponse> getAircraftForDropdown() {
        log.debug("Retrieving aircraft for dropdown");

        List<Aircraft> aircraft = aircraftRepository.findByActiveOrderByRegistrationNumber(true);
        return aircraftMapper.toResponse(aircraft);
    }

    /**
     * Deactivates an aircraft by setting active status to false
     * Deactivated aircraft cannot be used for new flights
     *
     * @param id the ID of the aircraft to deactivate
     * @throws RuntimeException if aircraft not found
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = "'registration:' + #request.registrationNumber"),
            @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
    })
    public void deactivateAircraft(Long id) {
        log.info("Deactivating aircraft with ID: {}", id);

        Aircraft aircraft = aircraftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft not found with ID: " + id));

        aircraft.setActive(false);
        aircraftRepository.save(aircraft);

        eventPublisherService.publishAircraftDeactivated(aircraft);

        log.info("Successfully deactivated aircraft with ID: {}, cache evicted", id);
    }

    /**
     * Permanently deletes an aircraft from the database
     * This is a hard delete operation and cannot be undone
     *
     * @param id the ID of the aircraft to delete permanently
     * @throws RuntimeException if aircraft not found
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = "'registration:' + #request.registrationNumber"),
            @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = CacheConfig.CACHE_KEY_ACTIVE_ALL),
            @CacheEvict(value = CacheConfig.AIRCRAFT_CACHE, key = CacheConfig.CACHE_KEY_DROPDOWN)
    })
    public void deleteAircraft(Long id) {
        log.info("Permanently deleting aircraft with ID: {}", id);

        Aircraft aircraft = aircraftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft not found with ID: " + id));

        aircraftRepository.delete(aircraft);

        eventPublisherService.publishAircraftDeleted(aircraft);

        log.info("Successfully deleted aircraft with ID: {}, cache evicted", id);
    }

    /**
     * Enriches aircraft response with airline information
     */
    private AircraftResponse enrichWithAirlineInfo(Aircraft aircraft) {
        AircraftResponse response = aircraftMapper.toResponse(aircraft);

        // Airline bilgisini cache'den al ve set et
        try {
            AirlineResponse airline = airlineService.getAirlineById(aircraft.getAirlineId());
            response.setAirline(AircraftResponse.AirlineInfo.builder()
                    .id(airline.getId())
                    .iata(airline.getIata())
                    .icao(airline.getIcao())
                    .name(airline.getName())
                    .build());
        } catch (Exception e) {
            log.warn("Could not load airline info for aircraft {}: {}", aircraft.getId(), e.getMessage());
            // Airline bilgisi null kalır
        }

        return response;
    }

    /**
     * Enriches list of aircraft responses with airline information
     */
    private List<AircraftResponse> enrichWithAirlineInfo(List<Aircraft> aircraftList) {
        return aircraftList.stream()
                .map(this::enrichWithAirlineInfo)
                .collect(Collectors.toList());
    }

    private void validateAirlineIsActive(Long airlineId) {
        Airline airline = airlineRepository.findById(airlineId)
                .orElseThrow(() -> new ResourceNotFoundException("Airline not found with ID: " + airlineId));

        if (!airline.getActive()) {
            throw new BusinessException("Cannot assign aircraft to inactive airline with ID: " + airlineId);
        }
    }
}