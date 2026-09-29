package com.referenceservice.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Enumeration defining different aircraft models/types used in aviation.
 * Values are aligned with the database constraint and architecture document.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
public enum AircraftModel {

    // Boeing Aircraft Models
    B737("B737"),
    B747("B747"),
    B757("B757"),
    B767("B767"),
    B777("B777"),
    B787("B787"),

    // Airbus Aircraft Models
    A220("A220"),
    A300("A300"),
    A310("A310"),
    A320("A320"),
    A321("A321"),
    A330("A330"),
    A340("A340"),
    A350("A350"),
    A380("A380"),

    // Embraer Aircraft Models
    E170("E170"),
    E175("E175"),
    E190("E190"),
    E195("E195"),

    // Bombardier Aircraft Models
    CRJ200("CRJ200"),
    CRJ700("CRJ700"),
    CRJ900("CRJ900"),

    // ATR Aircraft Models
    ATR42("ATR42"),
    ATR72("ATR72"),

    // McDonnell Douglas Aircraft Models
    MD80("MD80"),

    // Other/Generic
    OTHER("OTHER");

    private final String value;

    AircraftModel(String value) {
        this.value = value;
    }

    /**
     * Creates AircraftModel enum from string value (case-insensitive)
     *
     * @param value the string value to convert
     * @return corresponding AircraftModel enum
     * @throws IllegalArgumentException if value is invalid
     */
    @JsonCreator
    public static AircraftModel fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        String normalizedValue = value.toUpperCase(Locale.ROOT).trim();

        for (AircraftModel model : AircraftModel.values()) {
            if (model.value.equals(normalizedValue)) {
                return model;
            }
        }

        throw new IllegalArgumentException("Invalid aircraft model: " + value);
    }

    /**
     * Returns the string value of the aircraft model
     *
     * @return string representation of the aircraft model
     */
    @JsonValue
    public String getValue() {
        return this.value;
    }

    /**
     * Returns the string value of the aircraft model for database storage
     *
     * @return string representation for database
     */
    @Override
    public String toString() {
        return this.value;
    }
}