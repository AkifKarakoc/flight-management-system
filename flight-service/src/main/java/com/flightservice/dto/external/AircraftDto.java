package com.flightservice.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Aircraft Data Transfer Object for external service communication
 * Represents aircraft data received from reference-service.
 * Used for flight assignment validation and display purposes.
 * @author FMS Team
 * @version 1.0.0
 */
public class AircraftDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("registrationNumber")
    private String registrationNumber;

    @JsonProperty("model")
    private String model;

    @JsonProperty("capacity")
    private Integer capacity;

    @JsonProperty("airlineId")
    private Long airlineId;

    @JsonProperty("active")
    private Boolean active;

    // Constructors
    public AircraftDto() {}

    public AircraftDto(Long id, String registrationNumber, String model, Integer capacity, Long airlineId, Boolean active) {
        this.id = id;
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.capacity = capacity;
        this.airlineId = airlineId;
        this.active = active;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Long getAirlineId() {
        return airlineId;
    }

    public void setAirlineId(Long airlineId) {
        this.airlineId = airlineId;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "AircraftDto{" +
                "id=" + id +
                ", registrationNumber='" + registrationNumber + '\'' +
                ", model='" + model + '\'' +
                ", capacity=" + capacity +
                ", airlineId=" + airlineId +
                ", active=" + active +
                '}';
    }
}