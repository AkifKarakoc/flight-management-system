package com.flightservice.event;

import com.flightservice.service.cache.ReferenceDataCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Reference Event Listener - Fixed Event Model
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReferenceEventListener {

    private final ReferenceDataCacheService cacheService;

    @KafkaListener(
            topics = "${kafka.topics.reference-events}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handleReferenceEvent(@Payload ReferenceEvent event,
                                     @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                     @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                     @Header(KafkaHeaders.OFFSET) long offset,
                                     Acknowledgment acknowledgment) {

        log.info("Received reference event: {} for entity: {} (ID: {})",
                event.getEventType(), event.getEntityType(), event.getEntityId());

        try {
            processReferenceEvent(event);
            acknowledgment.acknowledge();
            log.debug("Successfully processed reference event");
        } catch (Exception e) {
            log.error("Failed to process reference event: {}", e.getMessage(), e);
            acknowledgment.acknowledge(); // Acknowledge to prevent infinite retry
        }
    }

    private void processReferenceEvent(ReferenceEvent event) {
        if (!requiresCacheInvalidation(event.getEventType())) {
            log.debug("Event does not require cache invalidation");
            return;
        }

        String entityType = event.getEntityType();
        Long entityId = event.getEntityId();

        switch (entityType.toUpperCase(Locale.ROOT)) {
            case "AIRLINE" -> {
                if (isBulkInvalidation(event.getEventType())) {
                    cacheService.invalidateAirlineCache();
                } else {
                    cacheService.invalidateAirlineById(entityId);
                }
            }
            case "AIRPORT" -> {
                if (isBulkInvalidation(event.getEventType())) {
                    cacheService.invalidateAirportCache();
                } else {
                    cacheService.invalidateAirportById(entityId);
                }
            }
            case "AIRCRAFT" -> {
                if (isBulkInvalidation(event.getEventType())) {
                    cacheService.invalidateAircraftCache();
                } else {
                    cacheService.invalidateAircraftById(entityId);
                }
            }
            default -> log.warn("Unknown entity type for cache invalidation: {}", entityType);
        }

        log.info("Cache invalidated for {} entity ID: {}", entityType, entityId);
    }

    private boolean requiresCacheInvalidation(ReferenceEventType eventType) {
        return eventType == ReferenceEventType.AIRLINE_UPDATED ||
                eventType == ReferenceEventType.AIRLINE_DEACTIVATED ||
                eventType == ReferenceEventType.AIRLINE_DELETED ||
                eventType == ReferenceEventType.AIRPORT_UPDATED ||
                eventType == ReferenceEventType.AIRPORT_DEACTIVATED ||
                eventType == ReferenceEventType.AIRPORT_DELETED ||
                eventType == ReferenceEventType.AIRCRAFT_UPDATED ||
                eventType == ReferenceEventType.AIRCRAFT_DEACTIVATED ||
                eventType == ReferenceEventType.AIRCRAFT_DELETED;
    }

    private boolean isBulkInvalidation(ReferenceEventType eventType) {
        return eventType == ReferenceEventType.AIRLINE_CREATED ||
                eventType == ReferenceEventType.AIRLINE_DELETED ||
                eventType == ReferenceEventType.AIRPORT_CREATED ||
                eventType == ReferenceEventType.AIRPORT_DELETED ||
                eventType == ReferenceEventType.AIRCRAFT_CREATED ||
                eventType == ReferenceEventType.AIRCRAFT_DELETED;
    }
}