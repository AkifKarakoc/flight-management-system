package com.referenceservice.mapper;

import com.referenceservice.dto.request.AirportRequest;
import com.referenceservice.dto.response.AirportResponse;
import com.referenceservice.entity.Airport;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper interface for converting between Airport entity and DTOs.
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
public interface AirportMapper {

    /**
     * Converts Airport entity to AirportResponse DTO
     *
     * @param airport the airport entity to convert
     * @return converted AirportResponse DTO
     */
    AirportResponse toResponse(Airport airport);

    /**
     * Converts list of Airport entities to list of AirportResponse DTOs
     *
     * @param airports the list of airport entities to convert
     * @return converted list of AirportResponse DTOs
     */
    List<AirportResponse> toResponse(List<Airport> airports);

    /**
     * Converts AirportRequest DTO to Airport entity for creation
     * Ignores id, createdAt, updatedAt fields as they are managed by JPA
     *
     * @param request the airport request DTO
     * @return converted Airport entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Airport toEntity(AirportRequest request);

    /**
     * Updates existing Airport entity with values from AirportRequest DTO
     * Preserves id, createdAt, updatedAt fields from the existing entity
     *
     * @param request the airport request DTO with updated values
     * @param existingAirport the existing airport entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(AirportRequest request, @MappingTarget Airport existingAirport);
}