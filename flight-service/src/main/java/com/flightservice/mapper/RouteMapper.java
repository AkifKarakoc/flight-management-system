package com.flightservice.mapper;

import com.flightservice.dto.request.RouteRequest;
import com.flightservice.dto.response.RouteResponse;
import com.flightservice.entity.Route;
import org.mapstruct.*;

import java.util.List;

/**
 * Route MapStruct Mapper - Simple mapping without expressions
 *
 * Follows reference service pattern:
 * - No business logic in mapper
 * - Simple field mapping only
 * - Complex calculations done in service layer
 *
 * @author FMS Team
 * @version 2.0.0
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RouteMapper {

    /**
     * Maps Route entity to RouteResponse DTO
     * Computed fields will be set in service layer
     */
    RouteResponse toResponse(Route route);

    /**
     * Maps list of Route entities to list of RouteResponse DTOs
     */
    List<RouteResponse> toResponse(List<Route> routes);

    /**
     * Maps RouteRequest DTO to Route entity for creation
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "flights", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Route toEntity(RouteRequest request);

    /**
     * Updates existing Route entity with RouteRequest data
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "flights", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(RouteRequest request, @MappingTarget Route route);

    /**
     * Maps Route entity to RouteRequest DTO (for editing)
     */
    RouteRequest toRequest(Route route);
}