package com.flightservice.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Airline Data Transfer Object for external service communication
 *
 * Represents airline data received from reference-service.
 * Used for caching and validation purposes in flight operations.
 *
 * @author FMS Team
 * @version 1.0.0
 */
public class AirlineDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("iata")
    private String iata;

    @JsonProperty("icao")
    private String icao;

    @JsonProperty("name")
    private String name;

    @JsonProperty("logo")
    private String logo;

    @JsonProperty("country")
    private String country;

    @JsonProperty("active")
    private Boolean active;

    // Constructors
    public AirlineDto() {}

    public AirlineDto(Long id, String iata, String icao, String name, String country, Boolean active) {
        this.id = id;
        this.iata = iata;
        this.icao = icao;
        this.name = name;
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

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "AirlineDto{" +
                "id=" + id +
                ", iata='" + iata + '\'' +
                ", icao='" + icao + '\'' +
                ", name='" + name + '\'' +
                ", country='" + country + '\'' +
                ", active=" + active +
                '}';
    }
}