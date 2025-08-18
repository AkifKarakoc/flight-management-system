package com.flightservice.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Validation Request DTO for bulk validation with reference-service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Bulk validation request for flight entities")
public class ValidationRequest {

    @JsonProperty("airlineId")
    @Schema(description = "Airline ID to validate", example = "1")
    private Long airlineId;

    @JsonProperty("aircraftId")
    @Schema(description = "Aircraft ID to validate", example = "2")
    private Long aircraftId;

    @JsonProperty("originIata")
    @Schema(description = "Origin airport IATA code", example = "IST")
    private String originIata;

    @JsonProperty("destinationIata")
    @Schema(description = "Destination airport IATA code", example = "ESB")
    private String destinationIata;

    @JsonProperty("viaAirports")
    @Schema(description = "Via airport IATA codes", example = "[\"ADN\", \"ADB\"]")
    private List<String> viaAirports;

    // Factory methods
    public static ValidationRequest forFlight(Long airlineId, Long aircraftId,
                                              String originIata, String destinationIata) {
        return ValidationRequest.builder()
                .airlineId(airlineId)
                .aircraftId(aircraftId)
                .originIata(originIata)
                .destinationIata(destinationIata)
                .build();
    }

    public static ValidationRequest forRoute(String originIata, String destinationIata,
                                             List<String> viaAirports) {
        return ValidationRequest.builder()
                .originIata(originIata)
                .destinationIata(destinationIata)
                .viaAirports(viaAirports)
                .build();
    }
}