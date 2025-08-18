// ReferenceEvent.java - Reference Service ile Aligned
package com.flightservice.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Reference Event Model - Aligned with Reference Service
 *
 * IMPORTANT: Bu model reference service'teki ile identik olmalı!
 *
 * @author FMS Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferenceEvent {

    @JsonProperty("eventType")
    private ReferenceEventType eventType;

    @JsonProperty("timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    @JsonProperty("entityId")
    private Long entityId;

    @JsonProperty("entityType")
    private String entityType;

    @JsonProperty("payload")
    private Map<String, Object> payload;

    @JsonProperty("correlationId")
    private String correlationId;

    @JsonProperty("source")
    @Builder.Default
    private String source = "reference-service";

    @JsonProperty("version")
    @Builder.Default
    private String version = "1.0";
}