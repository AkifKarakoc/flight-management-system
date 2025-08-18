package com.flightservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Route Response DTO
 * Data Transfer Object for route responses.
 * Contains route information with computed fields.
 *
 * @author FMS Team
 * @version 1.0.0
 */
@Schema(description = "Route information response")
public class RouteResponse {

    @JsonProperty("id")
    @Schema(description = "Route unique identifier", example = "1")
    private Long id;

    @JsonProperty("name")
    @Schema(description = "Route name", example = "Istanbul-Ankara Direct")
    private String name;

    @JsonProperty("description")
    @Schema(description = "Route description", example = "Direct flight between Istanbul and Ankara")
    private String description;

    @JsonProperty("originAirportId")
    @Schema(description = "Origin airport ID", example = "1")
    private Long originAirportId;

    @JsonProperty("destinationAirportId")
    @Schema(description = "Destination airport ID", example = "2")
    private Long destinationAirportId;

    @JsonProperty("viaAirportIds")
    @Schema(description = "List of via airport IDs", example = "[3, 4]")
    private List<Long> viaAirportIds;

    @JsonProperty("estimatedDuration")
    @Schema(description = "Estimated duration in minutes", example = "120")
    private Integer estimatedDuration;

    @JsonProperty("active")
    @Schema(description = "Whether route is active", example = "true")
    private Boolean active;

    @JsonProperty("createdAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Route creation timestamp", example = "2025-08-13T10:30:00")
    private LocalDateTime createdAt;

    @JsonProperty("updatedAt")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Route last update timestamp", example = "2025-08-13T10:30:00")
    private LocalDateTime updatedAt;

    // Computed fields
    @JsonProperty("isDirectRoute")
    @Schema(description = "Whether route is direct (no via airports)", example = "true")
    private Boolean isDirectRoute;

    @JsonProperty("segmentCount")
    @Schema(description = "Number of route segments", example = "1")
    private Integer segmentCount;

    @JsonProperty("allAirportIds")
    @Schema(description = "All airport IDs in route order", example = "[1, 3, 4, 2]")
    private List<Long> allAirportIds;

    @JsonProperty("flightCount")
    @Schema(description = "Number of flights using this route", example = "15")
    private Long flightCount;

    // Constructors
    public RouteResponse() {}

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOriginAirportId() {
        return originAirportId;
    }

    public void setOriginAirportId(Long originAirportId) {
        this.originAirportId = originAirportId;
    }

    public Long getDestinationAirportId() {
        return destinationAirportId;
    }

    public void setDestinationAirportId(Long destinationAirportId) {
        this.destinationAirportId = destinationAirportId;
    }

    public List<Long> getViaAirportIds() {
        return viaAirportIds;
    }

    public void setViaAirportIds(List<Long> viaAirportIds) {
        this.viaAirportIds = viaAirportIds;
    }

    public Integer getEstimatedDuration() {
        return estimatedDuration;
    }

    public void setEstimatedDuration(Integer estimatedDuration) {
        this.estimatedDuration = estimatedDuration;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getIsDirectRoute() {
        return isDirectRoute;
    }

    public void setIsDirectRoute(Boolean isDirectRoute) {
        this.isDirectRoute = isDirectRoute;
    }

    public Integer getSegmentCount() {
        return segmentCount;
    }

    public void setSegmentCount(Integer segmentCount) {
        this.segmentCount = segmentCount;
    }

    public List<Long> getAllAirportIds() {
        return allAirportIds;
    }

    public void setAllAirportIds(List<Long> allAirportIds) {
        this.allAirportIds = allAirportIds;
    }

    public Long getFlightCount() {
        return flightCount;
    }

    public void setFlightCount(Long flightCount) {
        this.flightCount = flightCount;
    }

    @Override
    public String toString() {
        return "RouteResponse{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", originAirportId=" + originAirportId +
                ", destinationAirportId=" + destinationAirportId +
                ", isDirectRoute=" + isDirectRoute +
                '}';
    }
}