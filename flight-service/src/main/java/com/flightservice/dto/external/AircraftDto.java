package com.flightservice.dto.external;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.flightservice.enums.AircraftModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
* Aircraft Data Transfer Object for external service communication
* Represents aircraft data received from reference-service.
* Used for flight assignment validation and display purposes.
* @author FMS Team
* @version 1.1.0
*/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AircraftDto implements Serializable {
 @Serial
 private static final long serialVersionUID = 1L;

 private Long id;
 private String registrationNumber;
 private AircraftModel model;
 private Integer capacity;
 private Long airlineId;
 private AirlineInfo airline;
 private Boolean active;

 @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
 private LocalDateTime createdAt;

 @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
 private LocalDateTime updatedAt;

 @Data
 @Builder
 @NoArgsConstructor
 @AllArgsConstructor
 public static class AirlineInfo implements Serializable {
     @Serial
     private static final long serialVersionUID = 1L;
     private Long id;
     private String iata;
     private String icao;
     private String name;
 }
}