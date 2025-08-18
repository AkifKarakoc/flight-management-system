package com.referenceservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Base event class for all reference data events published to Kafka.
 * Contains common fields for event identification and metadata.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferenceEvent {

    /**
     * Type of the event (AIRPORT_CREATED, AIRLINE_UPDATED, etc.)
     */
    private ReferenceEventType eventType;

    /**
     * Timestamp when the event occurred
     */
    private LocalDateTime timestamp;

    /**
     * ID of the entity that triggered the event
     */
    private Long entityId;

    /**
     * Type of entity (Airport, Airline, Aircraft, User)
     */
    private String entityType;

    /**
     * Event payload containing the actual data
     * Can contain the full entity data or just changed fields
     */
    private Map<String, Object> payload;

    /**
     * Optional correlation ID for tracking related events
     */
    private String correlationId;

    /**
     * Service that published the event
     */
    @Builder.Default
    private String source = "reference-service";

    /**
     * Event version for schema evolution
     */
    @Builder.Default
    private String version = "1.0";
}