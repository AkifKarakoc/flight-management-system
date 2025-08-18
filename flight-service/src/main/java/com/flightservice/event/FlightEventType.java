package com.flightservice.event;

/**
 * Flight Event Type Enumeration
 *
 * Defines the types of events that can be published for flight operations.
 * Used by archive-service and other consumers to process events appropriately.
 *
 * @author FMS Team
 * @version 1.0.0
 */
public enum FlightEventType {

    /**
     * Published when a new flight is created
     */
    FLIGHT_CREATED("Flight Created"),

    /**
     * Published when flight details are updated
     */
    FLIGHT_UPDATED("Flight Updated"),

    /**
     * Published when flight status changes
     * (e.g., SCHEDULED -> DEPARTED -> ARRIVED)
     */
    FLIGHT_STATUS_CHANGED("Flight Status Changed"),

    /**
     * Published when a flight is soft deleted
     */
    FLIGHT_DELETED("Flight Deleted");

    private final String description;

    FlightEventType(String description) {
        this.description = description;
    }

    /**
     * Gets human-readable description of the event type
     *
     * @return Event description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Checks if this event type represents a data modification
     *
     * @return true if event modifies flight data
     */
    public boolean isDataModification() {
        return this == FLIGHT_CREATED || this == FLIGHT_UPDATED || this == FLIGHT_DELETED;
    }

    /**
     * Checks if this event type represents a status change
     *
     * @return true if event is status-related
     */
    public boolean isStatusChange() {
        return this == FLIGHT_STATUS_CHANGED;
    }

    @Override
    public String toString() {
        return description;
    }
}