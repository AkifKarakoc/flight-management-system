package com.flightservice.dto.request;

    import com.fasterxml.jackson.annotation.JsonFormat;
    import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import com.fasterxml.jackson.annotation.JsonProperty;
    import com.flightservice.enums.FlightStatus;
    import io.swagger.v3.oas.annotations.media.Schema;
    import jakarta.validation.constraints.Pattern;
    import lombok.AllArgsConstructor;
    import lombok.Builder;
    import lombok.Data;
    import lombok.NoArgsConstructor;

    import java.io.Serial;
    import java.io.Serializable;
    import java.time.LocalDateTime;

    /**
     * Flight Request DTO
     * Data Transfer Object for flight operations (create/update).
     * Validation applied based on operation context in service layer.
     *
     * @author FMS Team
     * @version 1.1.1
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request payload for flight operations")
    public class FlightRequest implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @JsonProperty("flightNumber")
        @Pattern(regexp = "^[A-Z]{2,3}[0-9]{1,4}$", message = "Flight number must be 2-3 letters followed by 1-4 digits (e.g., TK123)")
        @Schema(description = "Flight number (e.g., TK123, AA456)", example = "TK2463")
        private String flightNumber;

        @JsonProperty("airlineId")
        @Schema(description = "Reference to airline from reference-service", example = "1")
        private Long airlineId;

        @JsonProperty("aircraftId")
        @Schema(description = "Reference to aircraft from reference-service", example = "1")
        private Long aircraftId;

        @JsonProperty("routeId")
        @Schema(description = "Reference to route template", example = "1")
        private Long routeId;

        @JsonProperty("scheduledDeparture")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Schema(description = "Scheduled departure time in UTC", example = "2025-08-15T23:30:00")
        private LocalDateTime scheduledDeparture;

        @JsonProperty("scheduledArrival")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Schema(description = "Scheduled arrival time in UTC", example = "2025-08-16T02:15:00")
        private LocalDateTime scheduledArrival;

        @JsonProperty("actualDeparture")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Schema(description = "Actual departure time in UTC", example = "2025-08-15T23:35:00")
        private LocalDateTime actualDeparture;

        @JsonProperty("actualArrival")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Schema(description = "Actual arrival time in UTC", example = "2025-08-16T02:20:00")
        private LocalDateTime actualArrival;

        @JsonProperty("status")
        @Schema(description = "Flight status", example = "SCHEDULED")
        private FlightStatus status;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
        @Schema(description = "Creation timestamp", example = "2025-08-01T10:00:00")
        private LocalDateTime createdAt;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
        @Schema(description = "Last update timestamp", example = "2025-08-10T12:00:00")
        private LocalDateTime updatedAt;

        /**
         * Validates that arrival time is after departure time
         *
         * @return true if times are valid
         */
        public boolean isValidTimeSequence() {
            if (scheduledDeparture != null && scheduledArrival != null) {
                return scheduledArrival.isAfter(scheduledDeparture);
            }
            if (actualDeparture != null && actualArrival != null) {
                return actualArrival.isAfter(actualDeparture);
            }
            return true;
        }

        /**
         * Gets flight date based on scheduled departure
         *
         * @return Flight date
         */
        public java.time.LocalDate getFlightDate() {
            return scheduledDeparture != null ? scheduledDeparture.toLocalDate() : null;
        }
    }