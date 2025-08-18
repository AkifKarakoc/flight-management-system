package com.referenceservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Airline create and update requests.
 * Contains validation rules for airline operations.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AirlineRequest {

    /**
     * IATA 2-letter airline code (e.g., TK, LH, BA)
     */
    @NotBlank(message = "IATA code is required")
    @Size(min = 2, max = 2, message = "IATA code must be exactly 2 characters")
    private String iata;

    /**
     * ICAO 3-letter airline code (e.g., THY, DLH, BAW)
     */
    @NotBlank(message = "ICAO code is required")
    @Size(min = 3, max = 3, message = "ICAO code must be exactly 3 characters")
    private String icao;

    /**
     * Full name of the airline
     */
    @NotBlank(message = "Airline name is required")
    @Size(max = 200, message = "Airline name cannot exceed 200 characters")
    private String name;

    /**
     * Airline logo (URL or base64 encoded image)
     * Optional field
     */
    private String logo;

    /**
     * Country where the airline is headquartered
     */
    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country name cannot exceed 100 characters")
    private String country;

    /**
     * Indicates if the airline is currently active/operational
     * Inactive airlines cannot create new flights
     */
    @NotNull(message = "Active status is required")
    private Boolean active;
}