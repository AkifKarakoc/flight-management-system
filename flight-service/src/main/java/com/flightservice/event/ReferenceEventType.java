// ReferenceEventType.java - Reference Service ile Aligned
package com.flightservice.event;

/**
 * Reference Event Type Enumeration - Aligned with Reference Service
 */
public enum ReferenceEventType {
    // Airport events
    AIRPORT_CREATED,
    AIRPORT_UPDATED,
    AIRPORT_DEACTIVATED,
    AIRPORT_DELETED,

    // Airline events
    AIRLINE_CREATED,
    AIRLINE_UPDATED,
    AIRLINE_DEACTIVATED,
    AIRLINE_DELETED,

    // Aircraft events
    AIRCRAFT_CREATED,
    AIRCRAFT_UPDATED,
    AIRCRAFT_DEACTIVATED,
    AIRCRAFT_DELETED
}