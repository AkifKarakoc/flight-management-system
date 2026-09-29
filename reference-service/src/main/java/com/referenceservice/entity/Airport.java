package com.referenceservice.entity;

import com.referenceservice.entity.enums.AirportType;
import jakarta.persistence.*;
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
 * Airport entity representing airports/stations in the flight management system.
 * Contains both IATA (3-letter) and ICAO (4-letter) airport codes along with
 * location and operational information.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Entity
@Table(name = "airports", indexes = {
        @Index(name = "idx_airport_iata", columnList = "iata", unique = true),
        @Index(name = "idx_airport_icao", columnList = "icao", unique = true),
        @Index(name = "idx_airport_active", columnList = "active"),
        @Index(name = "idx_airport_type", columnList = "type")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Airport {

    /**
     * Primary key for airport entity
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * IATA 3-letter airport code (e.g., IST, JFK, LHR)
     */
    @Column(name = "iata", length = 3, nullable = false, unique = true)
    @NotBlank(message = "IATA code is required")
    @Size(min = 3, max = 3, message = "IATA code must be exactly 3 characters")
    private String iata;

    /**
     * ICAO 4-letter airport code (e.g., LTFM, KJFK, EGLL)
     */
    @Column(name = "icao", length = 4, nullable = false, unique = true)
    @NotBlank(message = "ICAO code is required")
    @Size(min = 4, max = 4, message = "ICAO code must be exactly 4 characters")
    private String icao;

    /**
     * Full name of the airport
     */
    @Column(name = "name", length = 200, nullable = false)
    @NotBlank(message = "Airport name is required")
    @Size(max = 200, message = "Airport name cannot exceed 200 characters")
    private String name;

    /**
     * City where the airport is located
     */
    @Column(name = "city", length = 100, nullable = false)
    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City name cannot exceed 100 characters")
    private String city;

    /**
     * Country where the airport is located
     */
    @Column(name = "country", length = 100, nullable = false)
    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country name cannot exceed 100 characters")
    private String country;

    /**
     * Type/category of the airport (International, Domestic, Military, etc.)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @NotNull(message = "Airport type is required")
    private AirportType type;

    /**
     * Indicates if the airport is currently active/operational
     * Used for soft delete functionality
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Timestamp when the airport record was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the airport record was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Pre-persist callback to ensure IATA and ICAO codes are stored in uppercase
     */
    @PrePersist
    @PreUpdate
    private void prePersist() {
        if (this.iata != null) {
            this.iata = this.iata.toUpperCase(Locale.ROOT).trim();
        }
        if (this.icao != null) {
            this.icao = this.icao.toUpperCase(Locale.ROOT).trim();
        }
    }
}