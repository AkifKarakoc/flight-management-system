package com.referenceservice.entity.enums;

/**
 * Enumeration defining different types of airports based on their
 * operational characteristics and primary usage.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
public enum AirportType {

    /**
     * International airports serving both domestic and international flights
     * Usually have customs and immigration facilities
     */
    INTERNATIONAL,

    /**
     * Domestic airports serving only flights within the same country
     * No international customs/immigration facilities
     */
    DOMESTIC,

    /**
     * Military airports primarily used by armed forces
     * May have restricted civilian access
     */
    MILITARY,

    /**
     * Specialized airports primarily handling cargo operations
     * May have limited passenger services
     */
    CARGO_HUB
}