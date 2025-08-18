package com.flightservice.mapper;

import com.flightservice.dto.request.FlightRequest;
import com.flightservice.dto.response.FlightResponse;
import com.flightservice.entity.Flight;
import org.mapstruct.*;

import java.util.List;

/**
 * Flight MapStruct Mapper - Simple mapping without expressions
 *
 * Follows reference service pattern:
 * - No business logic in mapper
 * - Simple field mapping only
 * - Computed fields set in service layer
 *
 * @author FMS Team
 * @version 2.0.0
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface FlightMapper {

    /**
     * Maps Flight entity to FlightResponse DTO
     * Computed fields will be set in service layer
     */
    FlightResponse toResponse(Flight flight);

    /**
     * Maps list of Flight entities to list of FlightResponse DTOs
     */
    List<FlightResponse> toResponse(List<Flight> flights);

    /**
     * Maps FlightRequest DTO to Flight entity for creation
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "route", ignore = true) // Set in service layer
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Flight toEntity(FlightRequest request);

    /**
     * Updates existing Flight entity with FlightRequest data
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "route", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(FlightRequest request, @MappingTarget Flight flight);

    /**
     * Maps Flight entity to FlightRequest DTO (for editing)
     */
    @Mapping(target = "routeId", source = "route.id")
    FlightRequest toRequest(Flight flight);
}