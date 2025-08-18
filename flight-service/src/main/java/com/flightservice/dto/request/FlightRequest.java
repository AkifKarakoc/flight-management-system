package com.flightservice.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.flightservice.enums.FlightStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

/**
 * Flight Request DTO
 * Data Transfer Object for flight operations (create/update).
 * Validation applied based on operation context in service layer.
 *
 * @author FMS Team
 * @version 1.0.0
 */
@Schema(description = "Request payload for flight operations")
public class FlightRequest {

    @JsonProperty("flightNumber")
    @Pattern(regexp = "^[A-Z0-9]{2,8}$", message = "Flight number must be 2-8 alphanumeric characters")
    @Schema(description = "Flight number (e.g., TK123, AA456)", example = "TK2463")
    private String flightNumber;

    @JsonProperty("airlineId")
    @Schema(description = "Reference to airline from reference-service", example = "1")
    private Long airlineId;

    @JsonProperty("aircraftId")
    @Schema(description = "Reference to aircraft from reference-service", example = "1")
    private Long aircraftId;

    @JsonProperty("routeId")
    @Schema(description = "Reference to route template", example = "1")
    private Long routeId;

    @JsonProperty("scheduledDeparture")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Schema(description = "Scheduled departure time in UTC", example = "2025-08-15T23:30")
    private LocalDateTime scheduledDeparture;

    @JsonProperty("scheduledArrival")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Schema(description = "Scheduled arrival time in UTC", example = "2025-08-16T02:15")
    private LocalDateTime scheduledArrival;

    @JsonProperty("actualDeparture")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Schema(description = "Actual departure time in UTC", example = "2025-08-15T23:35")
    private LocalDateTime actualDeparture;

    @JsonProperty("actualArrival")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Schema(description = "Actual arrival time in UTC", example = "2025-08-16T02:20")
    private LocalDateTime actualArrival;

    @JsonProperty("status")
    @Schema(description = "Flight status", example = "SCHEDULED")
    private FlightStatus status;

    // Constructors
    public FlightRequest() {}

    public FlightRequest(String flightNumber, Long airlineId, Long aircraftId, Long routeId,
                         LocalDateTime scheduledDeparture, LocalDateTime scheduledArrival) {
        this.flightNumber = flightNumber;
        this.airlineId = airlineId;
        this.aircraftId = aircraftId;
        this.routeId = routeId;
        this.scheduledDeparture = scheduledDeparture;
        this.scheduledArrival = scheduledArrival;
    }

    // Business Methods

    /**
     * Validates that arrival time is after departure time
     *
     * @return true if times are valid
     */
    public boolean isValidTimeSequence() {
        if (scheduledDeparture != null && scheduledArrival != null) {
            return scheduledArrival.isAfter(scheduledDeparture);
        }
        if (actualDeparture != null && actualArrival != null) {
            return actualArrival.isAfter(actualDeparture);
        }
        return true;
    }

    /**
     * Gets flight date based on scheduled departure
     *
     * @return Flight date
     */
    public java.time.LocalDate getFlightDate() {
        return scheduledDeparture != null ? scheduledDeparture.toLocalDate() : null;
    }

    // Getters and Setters
    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public Long getAirlineId() {
        return airlineId;
    }

    public void setAirlineId(Long airlineId) {
        this.airlineId = airlineId;
    }

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
    }

    public Long getRouteId() {
        return routeId;
    }

    public void setRouteId(Long routeId) {
        this.routeId = routeId;
    }

    public LocalDateTime getScheduledDeparture() {
        return scheduledDeparture;
    }

    public void setScheduledDeparture(LocalDateTime scheduledDeparture) {
        this.scheduledDeparture = scheduledDeparture;
    }

    public LocalDateTime getScheduledArrival() {
        return scheduledArrival;
    }

    public void setScheduledArrival(LocalDateTime scheduledArrival) {
        this.scheduledArrival = scheduledArrival;
    }

    public LocalDateTime getActualDeparture() {
        return actualDeparture;
    }

    public void setActualDeparture(LocalDateTime actualDeparture) {
        this.actualDeparture = actualDeparture;
    }

    public LocalDateTime getActualArrival() {
        return actualArrival;
    }

    public void setActualArrival(LocalDateTime actualArrival) {
        this.actualArrival = actualArrival;
    }

    public FlightStatus getStatus() {
        return status;
    }

    public void setStatus(FlightStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "FlightRequest{" +
                "flightNumber='" + flightNumber + '\'' +
                ", airlineId=" + airlineId +
                ", aircraftId=" + aircraftId +
                ", routeId=" + routeId +
                ", scheduledDeparture=" + scheduledDeparture +
                ", scheduledArrival=" + scheduledArrival +
                ", status=" + status +
                '}';
    }
}