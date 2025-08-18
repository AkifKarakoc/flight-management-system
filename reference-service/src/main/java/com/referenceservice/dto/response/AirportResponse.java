package com.referenceservice.dto.response;

import com.referenceservice.entity.enums.AirportType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;


import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Airport response data.
 * Contains all airport information returned to clients.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AirportResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier for the airport
     */
    private Long id;

    /**
     * IATA 3-letter airport code (e.g., IST, JFK, LHR)
     */
    private String iata;

    /**
     * ICAO 4-letter airport code (e.g., LTFM, KJFK, EGLL)
     */
    private String icao;

    /**
     * Full name of the airport
     */
    private String name;

    /**
     * City where the airport is located
     */
    private String city;

    /**
     * Country where the airport is located
     */
    private String country;

    /**
     * Type/category of the airport
     */
    private AirportType type;

    /**
     * Indicates if the airport is currently active/operational
     */
    private Boolean active;

    /**
     * Timestamp when the airport record was created
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
    private LocalDateTime createdAt;

    /**
     * Timestamp when the airport record was last updated
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
    private LocalDateTime updatedAt;
}