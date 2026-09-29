package com.flightservice.entity;

import com.flightservice.enums.FlightStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Flight Entity - Flight operation record
 *
 * Simple entity following KISS principles:
 * - References external entities by ID (microservice pattern)
 * - Minimal business logic in entity
 * - LocalDateTime for proper overnight flight handling
 *
 * @author FMS Team
 * @version 2.0.0
 */
@Entity
@Table(name = "flights", indexes = {
        @Index(name = "idx_flight_number", columnList = "flight_number"),
        @Index(name = "idx_scheduled_departure", columnList = "scheduled_departure"),
        @Index(name = "idx_airline_id", columnList = "airline_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_active", columnList = "active"),
        @Index(name = "idx_flight_date_airline", columnList = "scheduled_departure, airline_id"),
        @Index(name = "idx_flight_number_date", columnList = "flight_number, scheduled_departure")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Flight number in airline format (e.g., TK2463, AA123)
     */
    @Column(name = "flight_number", nullable = false, length = 10)
    @NotBlank(message = "Flight number is required")
    @Pattern(regexp = "^[A-Z]{2,3}[0-9]{1,4}$", message = "Flight number must be 2-3 letters followed by 1-4 digits (e.g., TK123)")
    private String flightNumber;

    /**
     * Reference to Airline entity ID from reference-service
     */
    @Column(name = "airline_id", nullable = false)
    @NotNull(message = "Airline ID is required")
    private Long airlineId;

    /**
     * Reference to Aircraft entity ID from reference-service
     */
    @Column(name = "aircraft_id", nullable = false)
    @NotNull(message = "Aircraft ID is required")
    private Long aircraftId;

    /**
     * Reference to Route entity (foreign key within same service)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    @NotNull(message = "Route is required")
    private Route route;

    /**
     * Scheduled departure time in UTC
     */
    @Column(name = "scheduled_departure", nullable = false)
    @NotNull(message = "Scheduled departure time is required")
    private LocalDateTime scheduledDeparture;

    /**
     * Scheduled arrival time in UTC
     */
    @Column(name = "scheduled_arrival", nullable = false)
    @NotNull(message = "Scheduled arrival time is required")
    private LocalDateTime scheduledArrival;

    /**
     * Actual departure time in UTC (nullable until flight departs)
     */
    @Column(name = "actual_departure")
    private LocalDateTime actualDeparture;

    /**
     * Actual arrival time in UTC (nullable until flight arrives)
     */
    @Column(name = "actual_arrival")
    private LocalDateTime actualArrival;

    /**
     * Current flight status
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private FlightStatus status = FlightStatus.SCHEDULED;

    /**
     * Soft delete flag
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Record creation timestamp
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Record last update timestamp
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Pre-persist callback to ensure flight number is uppercase
     */
    @PrePersist
    @PreUpdate
    private void prePersist() {
        if (this.flightNumber != null) {
            this.flightNumber = this.flightNumber.toUpperCase(Locale.ROOT).trim();
        }
    }
}