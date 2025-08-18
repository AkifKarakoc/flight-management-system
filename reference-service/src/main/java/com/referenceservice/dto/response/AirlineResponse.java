package com.referenceservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Airline response data.
 * Contains all airline information returned to clients.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AirlineResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier for the airline
     */
    private Long id;

    /**
     * IATA 2-letter airline code (e.g., TK, LH, BA)
     */
    private String iata;

    /**
     * ICAO 3-letter airline code (e.g., THY, DLH, BAW)
     */
    private String icao;

    /**
     * Full name of the airline
     */
    private String name;

    /**
     * Airline logo (URL or base64 encoded image)
     */
    private String logo;

    /**
     * Country where the airline is headquartered
     */
    private String country;

    /**
     * Indicates if the airline is currently active/operational
     */
    private Boolean active;

    /**
     * Timestamp when the airline record was created
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
    private LocalDateTime createdAt;

    /**
     * Timestamp when the airline record was last updated
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
    private LocalDateTime updatedAt;
}