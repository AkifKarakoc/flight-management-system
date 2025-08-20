package com.flightservice.dto.request;

     import com.fasterxml.jackson.annotation.JsonFormat;
     import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
     import com.fasterxml.jackson.annotation.JsonProperty;
     import io.swagger.v3.oas.annotations.media.Schema;
     import jakarta.validation.constraints.NotBlank;
     import jakarta.validation.constraints.NotNull;
     import jakarta.validation.constraints.PositiveOrZero;
     import jakarta.validation.constraints.Size;
     import lombok.AllArgsConstructor;
     import lombok.Builder;
     import lombok.Data;
     import lombok.NoArgsConstructor;

     import java.io.Serial;
     import java.io.Serializable;
     import java.time.LocalDateTime;
     import java.util.List;

     /**
      * Route Request DTO - Updated to use IATA codes
      * Data Transfer Object for route operations (create/update).
      * Supports both direct and connecting routes with via airports using IATA codes.
      */
     @JsonIgnoreProperties(ignoreUnknown = true)
     @Data
     @Builder
     @NoArgsConstructor
     @AllArgsConstructor
     @Schema(description = "Request payload for route operations")
     public class RouteRequest implements Serializable {
         @Serial
         private static final long serialVersionUID = 1L;

         @JsonProperty("id")
         @Schema(description = "Route ID (for updates)", hidden = true)
         private Long id;

         // Mevcut IATA alanlarının yanına bu alanları ekleyin:
         @JsonProperty("originAirportId")
         @Schema(description = "Origin airport ID (internal use)", hidden = true)
         private Long originAirportId;

         @JsonProperty("destinationAirportId")
         @Schema(description = "Destination airport ID (internal use)", hidden = true)
         private Long destinationAirportId;

         @JsonProperty("viaAirportIds")
         @Schema(description = "List of via airport IDs (internal use)", hidden = true)
         private List<Long> viaAirportIds;

         @JsonProperty("name")
         @Size(max = 100, message = "Route name cannot exceed 100 characters")
         @Schema(description = "Route name for identification", example = "Istanbul-Ankara Direct")
         private String name;

         @JsonProperty("description")
         @Size(max = 255, message = "Description cannot exceed 255 characters")
         @Schema(description = "Optional route description", example = "Direct flight between Istanbul and Ankara")
         private String description;

         @JsonProperty("originAirportIata")
         @NotBlank(message = "Origin airport IATA code is required")
         @Size(min = 3, max = 3, message = "IATA code must be exactly 3 characters")
         @Schema(description = "Origin airport IATA code", example = "IST")
         private String originAirportIata;

         @JsonProperty("destinationAirportIata")
         @NotBlank(message = "Destination airport IATA code is required")
         @Size(min = 3, max = 3, message = "IATA code must be exactly 3 characters")
         @Schema(description = "Destination airport IATA code", example = "ESB")
         private String destinationAirportIata;

         @JsonProperty("isDirectFlight")
         @NotNull(message = "Flight type must be specified")
         @Schema(description = "Whether this is a direct flight", example = "true")
         private Boolean isDirectFlight;

         @JsonProperty("viaAirportIatas")
         @Schema(description = "List of via airport IATA codes for connecting flights", example = "[\"ADB\", \"AYT\"]")
         private List<String> viaAirportIatas;

         @JsonProperty("estimatedDuration")
         @PositiveOrZero(message = "Estimated duration must be positive or zero")
         @Schema(description = "Estimated total duration in minutes", example = "120")
         private Integer estimatedDuration;

         @JsonProperty("active")
         @Schema(description = "Whether route is active", example = "true")
         private Boolean active;

         @JsonProperty("createdAt")
         @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
         @Schema(description = "Creation timestamp (read-only)", hidden = true)
         private LocalDateTime createdAt;

         @JsonProperty("updatedAt")
         @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
         @Schema(description = "Last update timestamp (read-only)", hidden = true)
         private LocalDateTime updatedAt;

         /**
          * Validates route data
          */
         public boolean isValid() {
             // Origin ve destination aynı olamaz
             if (originAirportIata != null && originAirportIata.equalsIgnoreCase(destinationAirportIata)) {
                 return false;
             }

             // Direct flight ise via airports olmamalı
             if (Boolean.TRUE.equals(isDirectFlight)) {
                 return viaAirportIatas == null || viaAirportIatas.isEmpty();
             }

             // Connecting flight ise via airports olmalı
             if (Boolean.FALSE.equals(isDirectFlight)) {
                 if (viaAirportIatas == null || viaAirportIatas.isEmpty()) {
                     return false;
                 }

                 // Via airports'ta origin veya destination olmamalı
                 return !viaAirportIatas.contains(originAirportIata) &&
                        !viaAirportIatas.contains(destinationAirportIata);
             }

             return true;
         }

         /**
          * Gets total number of segments in the route
          */
         public int getSegmentCount() {
             if (Boolean.TRUE.equals(isDirectFlight)) {
                 return 1;
             }
             return viaAirportIatas != null ? viaAirportIatas.size() + 1 : 1;
         }
     }