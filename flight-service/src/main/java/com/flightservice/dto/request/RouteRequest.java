package com.flightservice.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Route Request DTO
 * Data Transfer Object for route operations (create/update).
 * Supports both direct and connecting routes with via airports.
 *
 * @author FMS Team
 * @version 1.0.0
 */
@Schema(description = "Request payload for route operations")
public class RouteRequest {

    @JsonProperty("name")
    @Size(max = 100, message = "Route name cannot exceed 100 characters")
    @Schema(description = "Route name for identification", example = "Istanbul-Ankara Direct")
    private String name;

    @JsonProperty("description")
    @Size(max = 255, message = "Description cannot exceed 255 characters")
    @Schema(description = "Optional route description", example = "Direct flight between Istanbul and Ankara")
    private String description;

    @JsonProperty("originAirportId")
    @Schema(description = "Origin airport ID from reference-service", example = "1")
    private Long originAirportId;

    @JsonProperty("destinationAirportId")
    @Schema(description = "Destination airport ID from reference-service", example = "2")
    private Long destinationAirportId;

    @JsonProperty("viaAirportIds")
    @Schema(description = "List of via airport IDs for connecting flights", example = "[3, 4]")
    private List<Long> viaAirportIds;

    @JsonProperty("estimatedDuration")
    @PositiveOrZero(message = "Estimated duration must be positive or zero")
    @Schema(description = "Estimated total duration in minutes", example = "120")
    private Integer estimatedDuration;

    // Constructors
    public RouteRequest() {}

    public RouteRequest(String name, Long originAirportId, Long destinationAirportId) {
        this.name = name;
        this.originAirportId = originAirportId;
        this.destinationAirportId = destinationAirportId;
    }

    public RouteRequest(String name, String description, Long originAirportId,
                        Long destinationAirportId, List<Long> viaAirportIds, Integer estimatedDuration) {
        this.name = name;
        this.description = description;
        this.originAirportId = originAirportId;
        this.destinationAirportId = destinationAirportId;
        this.viaAirportIds = viaAirportIds;
        this.estimatedDuration = estimatedDuration;
    }

    // Business Methods

    /**
     * Checks if this is a direct route (no via airports)
     *
     * @return true if direct route
     */
    public boolean isDirectRoute() {
        return viaAirportIds == null || viaAirportIds.isEmpty();
    }

    /**
     * Validates route data
     *
     * @return true if route is valid
     */
    public boolean isValid() {
        // Origin and destination must be different
        if (originAirportId != null && originAirportId.equals(destinationAirportId)) {
            return false;
        }

        // Via airports should not include origin or destination
        if (viaAirportIds != null) {
            return !viaAirportIds.contains(originAirportId) &&
                    !viaAirportIds.contains(destinationAirportId);
        }

        return true;
    }

    /**
     * Gets total number of segments in the route
     *
     * @return number of segments
     */
    public int getSegmentCount() {
        return isDirectRoute() ? 1 : viaAirportIds.size() + 1;
    }

    /**
     * Generates comma-separated via airports string for entity
     *
     * @return comma-separated via airport IDs
     */
    public String getViaAirportsString() {
        if (isDirectRoute()) {
            return "";
        }
        return viaAirportIds.stream()
                .map(String::valueOf)
                .reduce((a, b) -> a + "," + b)
                .orElse("");
    }

    // Getters and Setters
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

    @Override
    public String toString() {
        return "RouteRequest{" +
                "name='" + name + '\'' +
                ", originAirportId=" + originAirportId +
                ", destinationAirportId=" + destinationAirportId +
                ", viaAirportIds=" + viaAirportIds +
                ", estimatedDuration=" + estimatedDuration +
                '}';
    }
}