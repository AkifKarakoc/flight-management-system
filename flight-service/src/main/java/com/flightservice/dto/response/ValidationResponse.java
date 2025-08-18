package com.flightservice.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.flightservice.dto.external.AircraftDto;
import com.flightservice.dto.external.AirlineDto;
import com.flightservice.dto.external.AirportDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Validation Response DTO from reference-service bulk validation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Bulk validation response from reference service")
public class ValidationResponse {

    @JsonProperty("valid")
    @Schema(description = "Whether all entities are valid", example = "true")
    private boolean valid;

    @JsonProperty("airline")
    @Schema(description = "Validated airline details")
    private AirlineDto airline;

    @JsonProperty("aircraft")
    @Schema(description = "Validated aircraft details")
    private AircraftDto aircraft;

    @JsonProperty("origin")
    @Schema(description = "Validated origin airport details")
    private AirportDto origin;

    @JsonProperty("destination")
    @Schema(description = "Validated destination airport details")
    private AirportDto destination;

    @JsonProperty("viaAirports")
    @Schema(description = "Validated via airports details")
    private List<AirportDto> viaAirports;

    // Factory methods
    public static ValidationResponse valid(AirlineDto airline, AircraftDto aircraft,
                                           AirportDto origin, AirportDto destination) {
        return ValidationResponse.builder()
                .valid(true)
                .airline(airline)
                .aircraft(aircraft)
                .origin(origin)
                .destination(destination)
                .build();
    }

    public static ValidationResponse invalid() {
        return ValidationResponse.builder().valid(false).build();
    }

    // Business methods
    public boolean hasAirline() {
        return airline != null && airline.getActive();
    }

    public boolean hasAircraft() {
        return aircraft != null && aircraft.getActive();
    }

    public boolean hasOrigin() {
        return origin != null && origin.getActive();
    }

    public boolean hasDestination() {
        return destination != null && destination.getActive();
    }

    public boolean hasViaAirports() {
        return viaAirports != null && !viaAirports.isEmpty();
    }
}