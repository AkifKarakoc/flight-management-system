package com.referenceservice.event;

/**
 * Enumeration defining different types of reference data events
 * that can be published to Kafka for other services to consume.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
public enum ReferenceEventType {

    // Airport Events
    AIRPORT_CREATED,
    AIRPORT_UPDATED,
    AIRPORT_DEACTIVATED,
    AIRPORT_DELETED,

    // Airline Events
    AIRLINE_CREATED,
    AIRLINE_UPDATED,
    AIRLINE_DEACTIVATED,
    AIRLINE_DELETED,

    // Aircraft Events
    AIRCRAFT_CREATED,
    AIRCRAFT_UPDATED,
    AIRCRAFT_DEACTIVATED,
    AIRCRAFT_DELETED,

    // User Events (for future use)
    USER_CREATED,
    USER_UPDATED,
    USER_DEACTIVATED,
    USER_DELETED
}