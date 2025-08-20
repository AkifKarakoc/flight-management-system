package com.flightservice.dto.response;

 import com.fasterxml.jackson.annotation.JsonFormat;
 import com.fasterxml.jackson.annotation.JsonProperty;
 import com.flightservice.dto.external.AircraftDto;
 import com.flightservice.dto.external.AirlineDto;
 import com.flightservice.enums.FlightStatus;
 import io.swagger.v3.oas.annotations.media.Schema;
 import lombok.AllArgsConstructor;
 import lombok.Builder;
 import lombok.Data;
 import lombok.NoArgsConstructor;

 import java.io.Serial;
 import java.io.Serializable;
 import java.time.LocalDateTime;

 /**
  * Flight Response DTO
  * Data Transfer Object for flight responses.
  * Contains all flight information including referenced data details.
  *
  * @author FMS Team
  * @version 1.1.0
  */
 @Data
 @Builder
 @NoArgsConstructor
 @AllArgsConstructor
 @Schema(description = "Flight information response")
 public class FlightResponse implements Serializable {
     @Serial
     private static final long serialVersionUID = 1L;

     @JsonProperty("id")
     @Schema(description = "Flight unique identifier", example = "1")
     private Long id;

     @JsonProperty("flightNumber")
     @Schema(description = "Flight number", example = "TK2463")
     private String flightNumber;

     @JsonProperty("airlineId")
     @Schema(description = "Airline ID", example = "1")
     private Long airlineId;

     @JsonProperty("aircraftId")
     @Schema(description = "Aircraft ID", example = "1")
     private Long aircraftId;

     @JsonProperty("route")
     @Schema(description = "Route information")
     private RouteResponse route;

     @JsonProperty("scheduledDeparture")
     @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
     @Schema(description = "Scheduled departure time", example = "2025-08-15T23:30:00")
     private LocalDateTime scheduledDeparture;

     @JsonProperty("scheduledArrival")
     @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
     @Schema(description = "Scheduled arrival time", example = "2025-08-16T02:15:00")
     private LocalDateTime scheduledArrival;

     @JsonProperty("actualDeparture")
     @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
     @Schema(description = "Actual departure time", example = "2025-08-15T23:35:00")
     private LocalDateTime actualDeparture;

     @JsonProperty("actualArrival")
     @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
     @Schema(description = "Actual arrival time", example = "2025-08-16T02:20:00")
     private LocalDateTime actualArrival;

     @JsonProperty("status")
     @Schema(description = "Current flight status", example = "SCHEDULED")
     private FlightStatus status;

     @JsonProperty("active")
     @Schema(description = "Whether flight is active", example = "true")
     private Boolean active;

     @JsonProperty("createdAt")
     @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
     @Schema(description = "Flight creation timestamp", example = "2025-08-13T10:30:00")
     private LocalDateTime createdAt;

     @JsonProperty("updatedAt")
     @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
     @Schema(description = "Flight last update timestamp", example = "2025-08-13T10:30:00")
     private LocalDateTime updatedAt;

     // Hesaplanan alanlar
     @JsonProperty("flightDate")
     @JsonFormat(pattern = "yyyy-MM-dd")
     @Schema(description = "Flight date based on scheduled departure", example = "2025-08-15")
     private java.time.LocalDate flightDate;

     @JsonProperty("isOvernightFlight")
     @Schema(description = "Whether flight crosses date boundary", example = "true")
     private Boolean isOvernightFlight;

     @JsonProperty("scheduledDurationMinutes")
     @Schema(description = "Scheduled flight duration in minutes", example = "165")
     private Long scheduledDurationMinutes;

     @JsonProperty("actualDurationMinutes")
     @Schema(description = "Actual flight duration in minutes", example = "170")
     private Long actualDurationMinutes;

     @JsonProperty("isDelayed")
     @Schema(description = "Whether flight is delayed", example = "true")
     private Boolean isDelayed;

     @JsonProperty("airline")
     @Schema(description = "Airline details")
     private AirlineDto airline;

     @JsonProperty("aircraft")
     @Schema(description = "Aircraft details")
     private AircraftDto aircraft;

     @Override
     public String toString() {
         return "FlightResponse{" +
                 "id=" + id +
                 ", flightNumber='" + flightNumber + '\'' +
                 ", status=" + status +
                 ", scheduledDeparture=" + scheduledDeparture +
                 ", scheduledArrival=" + scheduledArrival +
                 '}';
     }
 }