package com.flightservice.dto.external;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Airline Data Transfer Object for external service communication
 * Represents airline data received from reference-service.
 * Used for caching and validation purposes in flight operations.
 *
 * @author FMS Team
 * @version 1.1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AirlineDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String iata;
    private String icao;
    private String name;
    private String logo;
    private String country;
    private Boolean active;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
    private LocalDateTime updatedAt;
}