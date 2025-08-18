package com.flightservice.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Flight Event Model
 *
 * Represents flight-related events published to Kafka for consumption
 * by other services (particularly archive-service).
 *
 * Event Types:
 * - FLIGHT_CREATED: New flight created
 * - FLIGHT_UPDATED: Flight details modified
 * - FLIGHT_STATUS_CHANGED: Flight status transition
 * - FLIGHT_DELETED: Flight soft deleted
 *
 * @author FMS Team
 * @version 1.0.0
 */
public class FlightEvent {

    @JsonProperty("eventType")
    private FlightEventType eventType;

    @JsonProperty("timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    @JsonProperty("flightId")
    private Long flightId;

    @JsonProperty("flightNumber")
    private String flightNumber;

    @JsonProperty("payload")
    private FlightEventPayload payload;

    @JsonProperty("source")
    private String source = "flight-service";

    @JsonProperty("version")
    private String version = "1.0";

    // Constructors
    public FlightEvent() {}

    public FlightEvent(FlightEventType eventType, Long flightId, String flightNumber, FlightEventPayload payload) {
        this.eventType = eventType;
        this.timestamp = LocalDateTime.now();
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.payload = payload;
    }

    // Static factory methods for common events

    /**
     * Creates flight created event
     *
     * @param flightId flight ID
     * @param flightNumber flight number
     * @param payload event payload
     * @return FlightEvent for creation
     */
    public static FlightEvent created(Long flightId, String flightNumber, FlightEventPayload payload) {
        return new FlightEvent(FlightEventType.FLIGHT_CREATED, flightId, flightNumber, payload);
    }

    /**
     * Creates flight updated event
     *
     * @param flightId flight ID
     * @param flightNumber flight number
     * @param payload event payload
     * @return FlightEvent for update
     */
    public static FlightEvent updated(Long flightId, String flightNumber, FlightEventPayload payload) {
        return new FlightEvent(FlightEventType.FLIGHT_UPDATED, flightId, flightNumber, payload);
    }

    /**
     * Creates flight status changed event
     *
     * @param flightId flight ID
     * @param flightNumber flight number
     * @param payload event payload containing old and new status
     * @return FlightEvent for status change
     */
    public static FlightEvent statusChanged(Long flightId, String flightNumber, FlightEventPayload payload) {
        return new FlightEvent(FlightEventType.FLIGHT_STATUS_CHANGED, flightId, flightNumber, payload);
    }

    /**
     * Creates flight deleted event
     *
     * @param flightId flight ID
     * @param flightNumber flight number
     * @param payload event payload
     * @return FlightEvent for deletion
     */
    public static FlightEvent deleted(Long flightId, String flightNumber, FlightEventPayload payload) {
        return new FlightEvent(FlightEventType.FLIGHT_DELETED, flightId, flightNumber, payload);
    }

    // Getters and Setters
    public FlightEventType getEventType() {
        return eventType;
    }

    public void setEventType(FlightEventType eventType) {
        this.eventType = eventType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public FlightEventPayload getPayload() {
        return payload;
    }

    public void setPayload(FlightEventPayload payload) {
        this.payload = payload;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FlightEvent that = (FlightEvent) o;
        return Objects.equals(flightId, that.flightId) &&
                Objects.equals(timestamp, that.timestamp) &&
                eventType == that.eventType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventType, timestamp, flightId);
    }

    @Override
    public String toString() {
        return "FlightEvent{" +
                "eventType=" + eventType +
                ", timestamp=" + timestamp +
                ", flightId=" + flightId +
                ", flightNumber='" + flightNumber + '\'' +
                ", source='" + source + '\'' +
                ", version='" + version + '\'' +
                '}';
    }
}