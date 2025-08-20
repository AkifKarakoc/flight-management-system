package com.flightservice.dto.response;

    import com.fasterxml.jackson.annotation.JsonFormat;
    import com.fasterxml.jackson.annotation.JsonProperty;
    import com.flightservice.dto.external.AirportDto;
    import io.swagger.v3.oas.annotations.media.Schema;
    import lombok.AllArgsConstructor;
    import lombok.Builder;
    import lombok.Data;
    import lombok.NoArgsConstructor;

    import java.io.Serial;
    import java.io.Serializable;
    import java.time.LocalDateTime;
    import java.util.List;

    /**
     * Route Response DTO
     * Data Transfer Object for route responses.
     * Contains route information with computed fields.
     *
     * @author FMS Team
     * @version 1.1.0
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Route information response")
    public class RouteResponse implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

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

        // Hesaplanan alanlar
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

        // Airport detayları
        @JsonProperty("originAirport")
        private AirportDto originAirport;

        @JsonProperty("destinationAirport")
        private AirportDto destinationAirport;

        @JsonProperty("viaAirports")
        private List<AirportDto> viaAirports;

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