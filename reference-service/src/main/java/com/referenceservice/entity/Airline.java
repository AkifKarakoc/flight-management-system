package com.referenceservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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
 * Airline entity representing airlines in the flight management system.
 * Contains both IATA (2-letter) and ICAO (3-letter) airline codes along with
 * company information and branding details.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Entity
@Table(name = "airlines", indexes = {
        @Index(name = "idx_airline_iata", columnList = "iata", unique = true),
        @Index(name = "idx_airline_icao", columnList = "icao", unique = true),
        @Index(name = "idx_airline_active", columnList = "active"),
        @Index(name = "idx_airline_country", columnList = "country")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Airline {

    /**
     * Primary key for airline entity
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * IATA 2-letter airline code (e.g., TK, LH, BA)
     */
    @Column(name = "iata", length = 2, nullable = false, unique = true)
    @NotBlank(message = "IATA code is required")
    @Size(min = 2, max = 2, message = "IATA code must be exactly 2 characters")
    private String iata;

    /**
     * ICAO 3-letter airline code (e.g., THY, DLH, BAW)
     */
    @Column(name = "icao", length = 3, nullable = false, unique = true)
    @NotBlank(message = "ICAO code is required")
    @Size(min = 3, max = 3, message = "ICAO code must be exactly 3 characters")
    private String icao;

    /**
     * Full name of the airline
     */
    @Column(name = "name", length = 200, nullable = false)
    @NotBlank(message = "Airline name is required")
    @Size(max = 200, message = "Airline name cannot exceed 200 characters")
    private String name;

    /**
     * Airline logo (URL or base64 encoded image)
     */
    @Column(name = "logo", columnDefinition = "TEXT")
    private String logo;

    /**
     * Country where the airline is headquartered
     */
    @Column(name = "country", length = 100, nullable = false)
    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country name cannot exceed 100 characters")
    private String country;

    /**
     * Indicates if the airline is currently active/operational
     * Inactive airlines cannot create new flights
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Timestamp when the airline record was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the airline record was last updated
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