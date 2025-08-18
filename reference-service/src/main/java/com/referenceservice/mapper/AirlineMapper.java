package com.referenceservice.mapper;

import com.referenceservice.dto.request.AirlineRequest;
import com.referenceservice.dto.response.AirlineResponse;
import com.referenceservice.entity.Airline;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper interface for converting between Airline entity and DTOs.
 * Automatically generates implementation classes for object mapping operations.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface AirlineMapper {

    /**
     * Converts Airline entity to AirlineResponse DTO
     *
     * @param airline the airline entity to convert
     * @return converted AirlineResponse DTO
     */
    AirlineResponse toResponse(Airline airline);

    /**
     * Converts list of Airline entities to list of AirlineResponse DTOs
     *
     * @param airlines the list of airline entities to convert
     * @return converted list of AirlineResponse DTOs
     */
    List<AirlineResponse> toResponse(List<Airline> airlines);

    /**
     * Converts AirlineRequest DTO to Airline entity for creation
     * Ignores id, createdAt, updatedAt fields as they are managed by JPA
     *
     * @param request the airline request DTO
     * @return converted Airline entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Airline toEntity(AirlineRequest request);

    /**
     * Updates existing Airline entity with values from AirlineRequest DTO
     * Preserves id, createdAt, updatedAt fields from the existing entity
     *
     * @param request the airline request DTO with updated values
     * @param existingAirline the existing airline entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(AirlineRequest request, @MappingTarget Airline existingAirline);
}