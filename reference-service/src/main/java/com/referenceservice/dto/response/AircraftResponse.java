package com.referenceservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.referenceservice.entity.enums.AircraftModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Aircraft response data.
 * Contains all aircraft information returned to clients.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AircraftResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier for the aircraft
     */
    private Long id;

    /**
     * Aircraft registration number (e.g., TC-JRO, N123AA, G-ABCD)
     */
    private String registrationNumber;

    /**
     * Aircraft model/type
     */
    private AircraftModel model;

    /**
     * Passenger capacity of the aircraft
     */
    private Integer capacity;

    /**
     * ID of the airline that owns this aircraft
     */
    private Long airlineId;

    /**
     * Airline information (nested object for convenience)
     */
    private AirlineInfo airline;

    /**
     * Indicates if the aircraft is currently active/operational
     */
    private Boolean active;

    /**
     * Timestamp when the aircraft record was created
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
    private LocalDateTime createdAt;

    /**
     * Timestamp when the aircraft record was last updated
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
    private LocalDateTime updatedAt;

    /**
     * Nested class for airline information in aircraft response
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AirlineInfo implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long id;
        private String iata;
        private String icao;
        private String name;
    }
}