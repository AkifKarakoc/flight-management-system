package com.referenceservice.dto.request;

import com.referenceservice.entity.enums.AirportType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Airport create and update requests.
 * Contains validation rules for airport operations.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AirportRequest {

    /**
     * IATA 3-letter airport code (e.g., IST, JFK, LHR)
     */
    @NotBlank(message = "IATA code is required")
    @Size(min = 3, max = 3, message = "IATA code must be exactly 3 characters")
    private String iata;

    /**
     * ICAO 4-letter airport code (e.g., LTFM, KJFK, EGLL)
     */
    @NotBlank(message = "ICAO code is required")
    @Size(min = 4, max = 4, message = "ICAO code must be exactly 4 characters")
    private String icao;

    /**
     * Full name of the airport
     */
    @NotBlank(message = "Airport name is required")
    @Size(max = 200, message = "Airport name cannot exceed 200 characters")
    private String name;

    /**
     * City where the airport is located
     */
    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City name cannot exceed 100 characters")
    private String city;

    /**
     * Country where the airport is located
     */
    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country name cannot exceed 100 characters")
    private String country;

    /**
     * Type/category of the airport
     */
    @NotNull(message = "Airport type is required")
    private AirportType type;

    /**
     * Indicates if the airport is currently active/operational
     * Used for soft delete and deactivation functionality
     */
    @NotNull(message = "Active status is required")
    private Boolean active;
}