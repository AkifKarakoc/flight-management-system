package com.flightservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.flightservice.enums.FlightStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Flight Response DTO
 * Data Transfer Object for flight responses.
 * Contains all flight information including referenced data details.
 *
 * @author FMS Team
 * @version 1.0.0
 */
@Schema(description = "Flight information response")
public class FlightResponse {

    @JsonProperty("id")
    @Schema(description = "Flight unique identifier", example = "1")
    private Long id;

    @JsonProperty("flightNumber")
    @Schema(description = "Flight number", example = "TK2463")
    private String flightNumber;

    @JsonProperty("airlineId")
    @Schema(description = "Airline ID", example = "1")
    private Long airlineId;

    @JsonProperty("aircraftId")
    @Schema(description = "Aircraft ID", example = "1")
    private Long aircraftId;

    @JsonProperty("route")
    @Schema(description = "Route information")
    private RouteResponse route;

    @JsonProperty("scheduledDeparture")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Scheduled departure time", example = "2025-08-15T23:30:00")
    private LocalDateTime scheduledDeparture;

    @JsonProperty("scheduledArrival")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Scheduled arrival time", example = "2025-08-16T02:15:00")
    private LocalDateTime scheduledArrival;

    @JsonProperty("actualDeparture")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Actual departure time", example = "2025-08-15T23:35:00")
    private LocalDateTime actualDeparture;

    @JsonProperty("actualArrival")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Actual arrival time", example = "2025-08-16T02:20:00")
    private LocalDateTime actualArrival;

    @JsonProperty("status")
    @Schema(description = "Current flight status", example = "SCHEDULED")
    private FlightStatus status;

    @JsonProperty("active")
    @Schema(description = "Whether flight is active", example = "true")
    private Boolean active;

    @JsonProperty("createdAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Flight creation timestamp", example = "2025-08-13T10:30:00")
    private LocalDateTime createdAt;

    @JsonProperty("updatedAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Flight last update timestamp", example = "2025-08-13T10:30:00")
    private LocalDateTime updatedAt;

    // Computed fields
    @JsonProperty("flightDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Flight date based on scheduled departure", example = "2025-08-15")
    private java.time.LocalDate flightDate;

    @JsonProperty("isOvernightFlight")
    @Schema(description = "Whether flight crosses date boundary", example = "true")
    private Boolean isOvernightFlight;

    @JsonProperty("scheduledDurationMinutes")
    @Schema(description = "Scheduled flight duration in minutes", example = "165")
    private Long scheduledDurationMinutes;

    @JsonProperty("actualDurationMinutes")
    @Schema(description = "Actual flight duration in minutes", example = "170")
    private Long actualDurationMinutes;

    @JsonProperty("isDelayed")
    @Schema(description = "Whether flight is delayed", example = "true")
    private Boolean isDelayed;

    // Constructors
    public FlightResponse() {}

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public RouteResponse getRoute() {
        return route;
    }

    public void setRoute(RouteResponse route) {
        this.route = route;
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

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public java.time.LocalDate getFlightDate() {
        return flightDate;
    }

    public void setFlightDate(java.time.LocalDate flightDate) {
        this.flightDate = flightDate;
    }

    public Boolean getIsOvernightFlight() {
        return isOvernightFlight;
    }

    public void setIsOvernightFlight(Boolean isOvernightFlight) {
        this.isOvernightFlight = isOvernightFlight;
    }

    public Long getScheduledDurationMinutes() {
        return scheduledDurationMinutes;
    }

    public void setScheduledDurationMinutes(Long scheduledDurationMinutes) {
        this.scheduledDurationMinutes = scheduledDurationMinutes;
    }

    public Long getActualDurationMinutes() {
        return actualDurationMinutes;
    }

    public void setActualDurationMinutes(Long actualDurationMinutes) {
        this.actualDurationMinutes = actualDurationMinutes;
    }

    public Boolean getIsDelayed() {
        return isDelayed;
    }

    public void setIsDelayed(Boolean isDelayed) {
        this.isDelayed = isDelayed;
    }

    @Override
    public String toString() {
        return "FlightResponse{" +
                "id=" + id +
                ", flightNumber='" + flightNumber + '\'' +
                ", status=" + status +
                ", scheduledDeparture=" + scheduledDeparture +
                ", scheduledArrival=" + scheduledArrival +
                '}';
    }
}