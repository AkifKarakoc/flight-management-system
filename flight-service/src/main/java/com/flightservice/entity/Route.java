package com.flightservice.entity;

import com.flightservice.config.LongListConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Route Entity - Flight route template
 *
 * Simple entity following KISS principles:
 * - Via airports stored as JSON using LongListConverter
 * - Minimal business logic in entity
 * - Business operations handled in service layer
 *
 * @author FMS Team
 * @version 2.0.0
 */
@Entity
@Table(name = "routes",
        uniqueConstraints = @UniqueConstraint(columnNames = "name"),
        indexes = {
                @Index(name = "idx_route_name", columnList = "name"),
                @Index(name = "idx_origin_airport", columnList = "origin_airport_id"),
                @Index(name = "idx_destination_airport", columnList = "destination_airport_id"),
                @Index(name = "idx_active", columnList = "active")
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    @NotBlank(message = "Route name is required")
    @Size(max = 100, message = "Route name cannot exceed 100 characters")
    private String name;

    @Column(name = "description", length = 255)
    @Size(max = 255, message = "Description cannot exceed 255 characters")
    private String description;

    @Column(name = "origin_airport_id", nullable = false)
    @NotNull(message = "Origin airport ID is required")
    private Long originAirportId;

    @Column(name = "destination_airport_id", nullable = false)
    @NotNull(message = "Destination airport ID is required")
    private Long destinationAirportId;

    /**
     * Via airport IDs stored as JSON array: [1,2,3]
     * Empty list for direct routes
     */
    @Column(name = "via_airports", columnDefinition = "JSON")
    @Convert(converter = LongListConverter.class)
    @Builder.Default
    private List<Long> viaAirportIds = new ArrayList<>();

    @Column(name = "estimated_duration")
    @PositiveOrZero(message = "Estimated duration must be positive or zero")
    private Integer estimatedDuration;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Bidirectional relationship with Flight
    @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Flight> flights = new ArrayList<>();
}