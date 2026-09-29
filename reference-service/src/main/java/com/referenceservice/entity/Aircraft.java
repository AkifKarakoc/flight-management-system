package com.referenceservice.entity;

import com.referenceservice.entity.enums.AircraftModel;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Aircraft entity representing aircraft in the flight management system.
 * Contains aircraft registration, model, capacity and airline ownership information.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Entity
@Table(name = "aircraft", indexes = {
        @Index(name = "idx_aircraft_registration", columnList = "registration_number", unique = true),
        @Index(name = "idx_aircraft_airline", columnList = "airline_id"),
        @Index(name = "idx_aircraft_active", columnList = "active"),
        @Index(name = "idx_aircraft_model", columnList = "model")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Aircraft {

    /**
     * Primary key for aircraft entity
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Aircraft registration number (e.g., TC-JRO, N123AA, G-ABCD)
     * Must be unique across all aircraft
     */
    @Column(name = "registration_number", length = 20, nullable = false, unique = true)
    @NotBlank(message = "Registration number is required")
    @Size(max = 20, message = "Registration number cannot exceed 20 characters")
    private String registrationNumber;

    /**
     * Aircraft model/type
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "model", nullable = false)
    @NotNull(message = "Aircraft model is required")
    private AircraftModel model;

    /**
     * Passenger capacity of the aircraft
     * Must be a positive number
     */
    @Column(name = "capacity", nullable = false)
    @NotNull(message = "Aircraft capacity is required")
    @Min(value = 1, message = "Aircraft capacity must be at least 1")
    private Integer capacity;

    /**
     * Foreign key reference to the airline that owns this aircraft
     */
    @Column(name = "airline_id", nullable = false)
    @NotNull(message = "Airline ID is required")
    private Long airlineId;

    /**
     * Indicates if the aircraft is currently active/operational
     * Inactive aircraft cannot be used for new flights
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Timestamp when the aircraft record was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the aircraft record was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Pre-persist callback to ensure registration number is stored in uppercase
     */
    @PrePersist
    @PreUpdate
    private void prePersist() {
        if (this.registrationNumber != null) {
            this.registrationNumber = this.registrationNumber.toUpperCase(Locale.ROOT).trim();
        }
    }
}