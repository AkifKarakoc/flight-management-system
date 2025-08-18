package com.flightservice.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Airport Data Transfer Object for external service communication
 *
 * Represents airport data received from reference-service.
 * Used for route validation and display purposes in flight operations.
 *
 * @author FMS Team
 * @version 1.0.0
 */
public class AirportDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("iata")
    private String iata;

    @JsonProperty("icao")
    private String icao;

    @JsonProperty("name")
    private String name;

    @JsonProperty("city")
    private String city;

    @JsonProperty("country")
    private String country;

    @JsonProperty("type")
    private String type;

    @JsonProperty("active")
    private Boolean active;

    // Constructors
    public AirportDto() {}

    public AirportDto(Long id, String iata, String icao, String name, String city, String country, Boolean active) {
        this.id = id;
        this.iata = iata;
        this.icao = icao;
        this.name = name;
        this.city = city;
        this.country = country;
        this.active = active;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIata() {
        return iata;
    }

    public void setIata(String iata) {
        this.iata = iata;
    }

    public String getIcao() {
        return icao;
    }

    public void setIcao(String icao) {
        this.icao = icao;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "AirportDto{" +
                "id=" + id +
                ", iata='" + iata + '\'' +
                ", icao='" + icao + '\'' +
                ", name='" + name + '\'' +
                ", city='" + city + '\'' +
                ", country='" + country + '\'' +
                ", type='" + type + '\'' +
                ", active=" + active +
                '}';
    }
}