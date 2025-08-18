package com.flightservice.enums;

/**
 * Flight Status Enumeration
 *
 * Represents the current operational status of a flight.
 * Status transitions follow aviation industry standards and logical flow.
 *
 * Status Flow:
 * SCHEDULED -> DELAYED (optional) -> DEPARTED -> EN_ROUTE -> ARRIVED
 *           -> CANCELLED (possible from SCHEDULED or DELAYED)
 *
 * @author FMS Team
 * @version 1.0.0
 */
public enum FlightStatus {

    /**
     * Flight is scheduled and on time
     * Initial status for all new flights
     */
    SCHEDULED("Scheduled", "Flight is scheduled and on time"),

    /**
     * Flight is delayed but not cancelled
     * Can transition back to SCHEDULED if delay is resolved
     */
    DELAYED("Delayed", "Flight is delayed from scheduled time"),

    /**
     * Flight has departed from origin airport
     * Actual departure time should be recorded
     */
    DEPARTED("Departed", "Flight has departed from origin airport"),

    /**
     * Flight is currently in the air
     * Between departure and arrival
     */
    EN_ROUTE("En Route", "Flight is currently airborne"),

    /**
     * Flight has arrived at destination airport
     * Actual arrival time should be recorded
     * Final status for successful flights
     */
    ARRIVED("Arrived", "Flight has arrived at destination"),

    /**
     * Flight has been cancelled
     * Final status - no further transitions possible
     */
    CANCELLED("Cancelled", "Flight has been cancelled");

    private final String displayName;
    private final String description;

    FlightStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Gets the human-readable display name
     * @return display name for UI
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Gets the detailed description of the status
     * @return status description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Checks if the current status can transition to the target status
     * @param targetStatus the desired new status
     * @return true if transition is valid
     */
    public boolean canTransitionTo(FlightStatus targetStatus) {
        if (this == targetStatus) {
            return true; // Same status is always valid
        }

        return switch (this) {
            case SCHEDULED -> targetStatus == DELAYED ||
                    targetStatus == DEPARTED ||
                    targetStatus == CANCELLED;

            case DELAYED -> targetStatus == SCHEDULED ||
                    targetStatus == DEPARTED ||
                    targetStatus == CANCELLED;

            case DEPARTED -> targetStatus == EN_ROUTE ||
                    targetStatus == ARRIVED;

            case EN_ROUTE -> targetStatus == ARRIVED;

            case ARRIVED, CANCELLED -> false; // Final states
        };
    }

    /**
     * Checks if this is a final status (no further transitions possible)
     * @return true if status is final
     */
    public boolean isFinalStatus() {
        return this == ARRIVED || this == CANCELLED;
    }

    /**
     * Checks if this status indicates the flight is operational (not cancelled)
     * @return true if flight is operational
     */
    public boolean isOperational() {
        return this != CANCELLED;
    }

    /**
     * Checks if actual departure time should be recorded for this status
     * @return true if actual departure is expected
     */
    public boolean requiresActualDeparture() {
        return this == DEPARTED || this == EN_ROUTE || this == ARRIVED;
    }

    /**
     * Checks if actual arrival time should be recorded for this status
     * @return true if actual arrival is expected
     */
    public boolean requiresActualArrival() {
        return this == ARRIVED;
    }

    /**
     * Gets all valid target statuses from current status
     * @return array of valid target statuses
     */
    public FlightStatus[] getValidTransitions() {
        return switch (this) {
            case SCHEDULED -> new FlightStatus[]{DELAYED, DEPARTED, CANCELLED};
            case DELAYED -> new FlightStatus[]{SCHEDULED, DEPARTED, CANCELLED};
            case DEPARTED -> new FlightStatus[]{EN_ROUTE, ARRIVED};
            case EN_ROUTE -> new FlightStatus[]{ARRIVED};
            case ARRIVED, CANCELLED -> new FlightStatus[]{}; // No transitions
        };
    }

    /**
     * Returns status with display name for better readability
     */
    @Override
    public String toString() {
        return displayName;
    }
}