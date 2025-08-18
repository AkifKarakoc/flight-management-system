package com.referenceservice.dto.request;

import com.referenceservice.entity.enums.AircraftModel;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Aircraft create and update requests.
 * Contains validation rules for aircraft operations.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AircraftRequest {

    /**
     * Aircraft registration number (e.g., TC-JRO, N123AA, G-ABCD)
     */
    @NotBlank(message = "Registration number is required")
    @Size(max = 20, message = "Registration number cannot exceed 20 characters")
    private String registrationNumber;

    /**
     * Aircraft model/type
     */
    @NotNull(message = "Aircraft model is required")
    private AircraftModel model;

    /**
     * Passenger capacity of the aircraft
     */
    @NotNull(message = "Aircraft capacity is required")
    @Min(value = 1, message = "Aircraft capacity must be at least 1")
    private Integer capacity;

    /**
     * ID of the airline that owns this aircraft
     */
    @NotNull(message = "Airline ID is required")
    private Long airlineId;

    /**
     * Indicates if the aircraft is currently active/operational
     * Inactive aircraft cannot be used for new flights
     */
    @NotNull(message = "Active status is required")
    private Boolean active;
}