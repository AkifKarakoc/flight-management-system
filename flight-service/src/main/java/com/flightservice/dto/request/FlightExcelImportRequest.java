package com.flightservice.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.flightservice.enums.FlightStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Flight Excel Import Request DTO
 * User-friendly DTO for Excel import operations using IATA codes and registration numbers
 * instead of internal IDs.
 *
 * @author FMS Team
 * @version 2.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Excel import payload for flight operations")
public class FlightExcelImportRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @JsonProperty("flightNumber")
    @NotBlank(message = "Flight number is required")
    @Pattern(regexp = "^[A-Z]{2,3}[0-9]{1,4}$", message = "Flight number must be 2-3 letters followed by 1-4 digits (e.g., TK123)")
    @Schema(description = "Flight number", example = "TK123")
    private String flightNumber;

    @JsonProperty("airlineIata")
    @NotBlank(message = "Airline IATA code is required")
    @Pattern(regexp = "^[A-Z]{2}$", message = "Airline IATA must be 2 letters")
    @Schema(description = "Airline IATA code", example = "TK")
    private String airlineIata;

    @JsonProperty("aircraftRegistration")
    @NotBlank(message = "Aircraft registration is required")
    @Pattern(regexp = "^[A-Z0-9-]{4,10}$", message = "Invalid aircraft registration format")
    @Schema(description = "Aircraft registration number", example = "TC-JRO")
    private String aircraftRegistration;

    @JsonProperty("originAirportIata")
    @NotBlank(message = "Origin airport is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Origin airport IATA must be 3 letters")
    @Schema(description = "Origin airport IATA code", example = "IST")
    private String originAirportIata;

    @JsonProperty("destinationAirportIata")
    @NotBlank(message = "Destination airport is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Destination airport IATA must be 3 letters")
    @Schema(description = "Destination airport IATA code", example = "JFK")
    private String destinationAirportIata;

    @JsonProperty("viaAirportIatas")
    @Schema(description = "Via airports IATA codes (comma-separated)", example = "CDG,LHR")
    private List<String> viaAirportIatas;

    @JsonProperty("scheduledDeparture")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Scheduled departure time", example = "2025-08-15T23:30:00")
    private LocalDateTime scheduledDeparture;

    @JsonProperty("scheduledArrival")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Scheduled arrival time", example = "2025-08-16T02:15:00")
    private LocalDateTime scheduledArrival;

    @JsonProperty("status")
    @Schema(description = "Flight status", example = "SCHEDULED")
    private String status;

    // Row tracking for Excel operations
    @JsonProperty("rowNumber")
    @Schema(description = "Excel row number for error tracking", example = "2")
    private Integer rowNumber;

    /**
     * Validates that arrival time is after departure time
     */
    public boolean isValidTimeSequence() {
        if (scheduledDeparture != null && scheduledArrival != null) {
            return scheduledArrival.isAfter(scheduledDeparture);
        }
        return true;
    }

    /**
     * Gets flight date based on scheduled departure
     */
    public java.time.LocalDate getFlightDate() {
        return scheduledDeparture != null ? scheduledDeparture.toLocalDate() : null;
    }

    /**
     * Validates that origin and destination are different
     */
    public boolean isValidRoute() {
        return originAirportIata != null && destinationAirportIata != null 
            && !originAirportIata.equals(destinationAirportIata);
    }

    /**
     * Validates via airports don't include origin/destination
     */
    public boolean isValidViaAirports() {
        if (viaAirportIatas == null || viaAirportIatas.isEmpty()) {
            return true;
        }
        return !viaAirportIatas.contains(originAirportIata) 
            && !viaAirportIatas.contains(destinationAirportIata);
    }

    /**
     * Parses status string to FlightStatus enum
     */
    public FlightStatus getFlightStatus() {
        if (status == null || status.trim().isEmpty()) {
            return FlightStatus.SCHEDULED;
        }
        try {
            return FlightStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return FlightStatus.SCHEDULED;
        }
    }
}