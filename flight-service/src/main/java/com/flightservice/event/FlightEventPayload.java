package com.flightservice.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Flight Event Payload
 *
 * Contains the detailed data for flight events.
 * Flexible structure to accommodate different event types
 * while maintaining backward compatibility.
 *
 * @author FMS Team
 * @version 1.0.0
 */
public class FlightEventPayload {

    // Basic flight information
    @JsonProperty("flightNumber")
    private String flightNumber;

    @JsonProperty("airlineId")
    private Long airlineId;

    @JsonProperty("aircraftId")
    private Long aircraftId;

    @JsonProperty("routeId")
    private Long routeId;

    // Schedule information
    @JsonProperty("scheduledDeparture")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime scheduledDeparture;

    @JsonProperty("scheduledArrival")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime scheduledArrival;

    @JsonProperty("actualDeparture")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime actualDeparture;

    @JsonProperty("actualArrival")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime actualArrival;

    // Status information
    @JsonProperty("currentStatus")
    private String currentStatus;

    @JsonProperty("previousStatus")
    private String previousStatus;

    // Route information
    @JsonProperty("originAirportId")
    private Long originAirportId;

    @JsonProperty("destinationAirportId")
    private Long destinationAirportId;

    @JsonProperty("viaAirports")
    private String viaAirports;

    // Metadata
    @JsonProperty("active")
    private Boolean active;

    @JsonProperty("lastModified")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastModified;

    @JsonProperty("modifiedBy")
    private String modifiedBy;

    // Additional flexible data
    @JsonProperty("additionalData")
    private Map<String, Object> additionalData;

    // Constructors
    public FlightEventPayload() {}

    // Static factory methods for different event types

    /**
     * Creates payload for flight creation event
     *
     * @param flightNumber flight number
     * @param airlineId airline ID
     * @param aircraftId aircraft ID
     * @param routeId route ID
     * @param scheduledDeparture scheduled departure time
     * @param scheduledArrival scheduled arrival time
     * @param status initial status
     * @return Event payload for creation
     */
    public static FlightEventPayload forCreation(String flightNumber, Long airlineId, Long aircraftId,
                                                 Long routeId, LocalDateTime scheduledDeparture,
                                                 LocalDateTime scheduledArrival, String status) {
        FlightEventPayload payload = new FlightEventPayload();
        payload.flightNumber = flightNumber;
        payload.airlineId = airlineId;
        payload.aircraftId = aircraftId;
        payload.routeId = routeId;
        payload.scheduledDeparture = scheduledDeparture;
        payload.scheduledArrival = scheduledArrival;
        payload.currentStatus = status;
        payload.active = true;
        payload.lastModified = LocalDateTime.now();
        return payload;
    }

    /**
     * Creates payload for flight status change event
     *
     * @param flightNumber flight number
     * @param previousStatus old status
     * @param currentStatus new status
     * @param actualDeparture actual departure time (if applicable)
     * @param actualArrival actual arrival time (if applicable)
     * @return Event payload for status change
     */
    public static FlightEventPayload forStatusChange(String flightNumber, String previousStatus,
                                                     String currentStatus, LocalDateTime actualDeparture,
                                                     LocalDateTime actualArrival) {
        FlightEventPayload payload = new FlightEventPayload();
        payload.flightNumber = flightNumber;
        payload.previousStatus = previousStatus;
        payload.currentStatus = currentStatus;
        payload.actualDeparture = actualDeparture;
        payload.actualArrival = actualArrival;
        payload.lastModified = LocalDateTime.now();
        return payload;
    }

    /**
     * Creates payload for flight update event
     *
     * @param flightNumber flight number
     * @param airlineId airline ID
     * @param aircraftId aircraft ID
     * @param scheduledDeparture scheduled departure time
     * @param scheduledArrival scheduled arrival time
     * @return Event payload for update
     */
    public static FlightEventPayload forUpdate(String flightNumber, Long airlineId, Long aircraftId,
                                               LocalDateTime scheduledDeparture, LocalDateTime scheduledArrival) {
        FlightEventPayload payload = new FlightEventPayload();
        payload.flightNumber = flightNumber;
        payload.airlineId = airlineId;
        payload.aircraftId = aircraftId;
        payload.scheduledDeparture = scheduledDeparture;
        payload.scheduledArrival = scheduledArrival;
        payload.lastModified = LocalDateTime.now();
        return payload;
    }

    /**
     * Creates payload for flight deletion event
     *
     * @param flightNumber flight number
     * @return Event payload for deletion
     */
    public static FlightEventPayload forDeletion(String flightNumber) {
        FlightEventPayload payload = new FlightEventPayload();
        payload.flightNumber = flightNumber;
        payload.active = false;
        payload.lastModified = LocalDateTime.now();
        return payload;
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

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public Long getOriginAirportId() {
        return originAirportId;
    }

    public void setOriginAirportId(Long originAirportId) {
        this.originAirportId = originAirportId;
    }

    public Long getDestinationAirportId() {
        return destinationAirportId;
    }

    public void setDestinationAirportId(Long destinationAirportId) {
        this.destinationAirportId = destinationAirportId;
    }

    public String getViaAirports() {
        return viaAirports;
    }

    public void setViaAirports(String viaAirports) {
        this.viaAirports = viaAirports;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    public String getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public Map<String, Object> getAdditionalData() {
        return additionalData;
    }

    public void setAdditionalData(Map<String, Object> additionalData) {
        this.additionalData = additionalData;
    }

    @Override
    public String toString() {
        return "FlightEventPayload{" +
                "flightNumber='" + flightNumber + '\'' +
                ", airlineId=" + airlineId +
                ", aircraftId=" + aircraftId +
                ", routeId=" + routeId +
                ", scheduledDeparture=" + scheduledDeparture +
                ", scheduledArrival=" + scheduledArrival +
                ", currentStatus='" + currentStatus + '\'' +
                ", previousStatus='" + previousStatus + '\'' +
                ", active=" + active +
                ", lastModified=" + lastModified +
                '}';
    }
}