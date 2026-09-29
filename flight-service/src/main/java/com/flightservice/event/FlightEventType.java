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

    @Override
    public String toString() {
        return description;
    }
}