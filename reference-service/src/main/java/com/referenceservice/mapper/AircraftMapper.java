package com.referenceservice.mapper;

import com.referenceservice.dto.request.AircraftRequest;
import com.referenceservice.dto.response.AircraftResponse;
import com.referenceservice.entity.Aircraft;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper interface for converting between Aircraft entity and DTOs.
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
public interface AircraftMapper {

    /**
     * Converts Aircraft entity to AircraftResponse DTO
     * Airline bilgisi service layer'da set edilecek
     */
    @Mapping(target = "airline", ignore = true) // Airline'ı ignore et, service'te set edeceğiz
    AircraftResponse toResponse(Aircraft aircraft);

    /**
     * Converts list of Aircraft entities to list of AircraftResponse DTOs
     */
    List<AircraftResponse> toResponse(List<Aircraft> aircraft);

    // Diğer metodlar aynı kalır...
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Aircraft toEntity(AircraftRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(AircraftRequest request, @MappingTarget Aircraft existingAircraft);
}