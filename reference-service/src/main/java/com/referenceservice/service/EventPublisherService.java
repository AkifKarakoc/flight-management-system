package com.referenceservice.service;

import com.referenceservice.entity.Aircraft;
import com.referenceservice.entity.Airline;
import com.referenceservice.entity.Airport;
import com.referenceservice.event.ReferenceChangedEvent;
import com.referenceservice.event.ReferenceEvent;
import com.referenceservice.event.ReferenceEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service for publishing reference data events to Kafka.
 * Handles the creation and publishing of events for all reference entities.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventPublisherService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ApplicationEventPublisher applicationEventPublisher;

    private static final String REFERENCE_EVENTS_TOPIC = "reference.events";

    // Airport Events

    /**
     * Publishes airport created event
     */
    public void publishAirportCreated(Airport airport) {
        publishEvent(ReferenceEventType.AIRPORT_CREATED, airport.getId(), "Airport", createAirportPayload(airport));
    }

    /**
     * Publishes airport updated event
     */
    public void publishAirportUpdated(Airport airport) {
        publishEvent(ReferenceEventType.AIRPORT_UPDATED, airport.getId(), "Airport", createAirportPayload(airport));
    }

    /**
     * Publishes airport deactivated event
     */
    public void publishAirportDeactivated(Airport airport) {
        publishEvent(ReferenceEventType.AIRPORT_DEACTIVATED, airport.getId(), "Airport", createAirportPayload(airport));
    }

    /**
     * Publishes airport deleted event
     */
    public void publishAirportDeleted(Airport airport) {
        publishEvent(ReferenceEventType.AIRPORT_DELETED, airport.getId(), "Airport", createAirportPayload(airport));
    }

    // Airline Events

    /**
     * Publishes airline created event
     */
    public void publishAirlineCreated(Airline airline) {
        publishEvent(ReferenceEventType.AIRLINE_CREATED, airline.getId(), "Airline", createAirlinePayload(airline));
    }

    /**
     * Publishes airline updated event
     */
    public void publishAirlineUpdated(Airline airline) {
        publishEvent(ReferenceEventType.AIRLINE_UPDATED, airline.getId(), "Airline", createAirlinePayload(airline));
    }

    /**
     * Publishes airline deactivated event
     */
    public void publishAirlineDeactivated(Airline airline) {
        publishEvent(ReferenceEventType.AIRLINE_DEACTIVATED, airline.getId(), "Airline", createAirlinePayload(airline));
    }

    /**
     * Publishes airline deleted event
     */
    public void publishAirlineDeleted(Airline airline) {
        publishEvent(ReferenceEventType.AIRLINE_DELETED, airline.getId(), "Airline", createAirlinePayload(airline));
    }

    // Aircraft Events

    /**
     * Publishes aircraft created event
     */
    public void publishAircraftCreated(Aircraft aircraft) {
        publishEvent(ReferenceEventType.AIRCRAFT_CREATED, aircraft.getId(), "Aircraft", createAircraftPayload(aircraft));
    }

    /**
     * Publishes aircraft updated event
     */
    public void publishAircraftUpdated(Aircraft aircraft) {
        publishEvent(ReferenceEventType.AIRCRAFT_UPDATED, aircraft.getId(), "Aircraft", createAircraftPayload(aircraft));
    }

    /**
     * Publishes aircraft deactivated event
     */
    public void publishAircraftDeactivated(Aircraft aircraft) {
        publishEvent(ReferenceEventType.AIRCRAFT_DEACTIVATED, aircraft.getId(), "Aircraft", createAircraftPayload(aircraft));
    }

    /**
     * Publishes aircraft deleted event
     */
    public void publishAircraftDeleted(Aircraft aircraft) {
        publishEvent(ReferenceEventType.AIRCRAFT_DELETED, aircraft.getId(), "Aircraft", createAircraftPayload(aircraft));
    }

    // Core Publishing Logic

    /**
     * Core method to publish events to Kafka
     */
    private void publishEvent(ReferenceEventType eventType, Long entityId, String entityType, Map<String, Object> payload) {
        ReferenceEvent event = ReferenceEvent.builder()
                .eventType(eventType)
                .timestamp(LocalDateTime.now())
                .entityId(entityId)
                .entityType(entityType)
                .payload(payload)
                .correlationId(UUID.randomUUID().toString())
                .build();

        // Publish a Spring application event; delivered to Kafka after the transaction commits
        applicationEventPublisher.publishEvent(new ReferenceChangedEvent(this, event));
        log.debug("Queued {} event for {} with ID: {} for post-commit delivery", eventType, entityType, entityId);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendToKafka(ReferenceChangedEvent changedEvent) {
        ReferenceEvent event = changedEvent.getReferenceEvent();
        try {
            kafkaTemplate.send(REFERENCE_EVENTS_TOPIC, event.getEntityId().toString(), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish {} event for {} with ID: {}: {}", event.getEventType(), event.getEntityType(), event.getEntityId(), ex.getMessage());
                        } else {
                            log.info("Successfully published {} event for {} with ID: {}", event.getEventType(), event.getEntityType(), event.getEntityId());
                        }
                    });
        } catch (Exception e) {
            log.error("Error publishing {} event for {} with ID: {}: {}", event.getEventType(), event.getEntityType(), event.getEntityId(), e.getMessage());
        }
    }

    // Payload Creation Methods

    /**
     * Creates payload for airport events
     */
    private Map<String, Object> createAirportPayload(Airport airport) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", airport.getId());
        payload.put("iata", airport.getIata());
        payload.put("icao", airport.getIcao());
        payload.put("name", airport.getName());
        payload.put("city", airport.getCity());
        payload.put("country", airport.getCountry());
        payload.put("type", airport.getType().toString());
        payload.put("active", airport.getActive());
        return payload;
    }

    /**
     * Creates payload for airline events
     */
    private Map<String, Object> createAirlinePayload(Airline airline) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", airline.getId());
        payload.put("iata", airline.getIata());
        payload.put("icao", airline.getIcao());
        payload.put("name", airline.getName());
        payload.put("country", airline.getCountry());
        payload.put("active", airline.getActive());
        return payload;
    }

    /**
     * Creates payload for aircraft events
     */
    private Map<String, Object> createAircraftPayload(Aircraft aircraft) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", aircraft.getId());
        payload.put("registrationNumber", aircraft.getRegistrationNumber());
        payload.put("model", aircraft.getModel().toString());
        payload.put("capacity", aircraft.getCapacity());
        payload.put("airlineId", aircraft.getAirlineId());
        payload.put("active", aircraft.getActive());
        return payload;
    }
}