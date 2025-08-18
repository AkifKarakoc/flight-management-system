package com.flightservice.event;

import com.flightservice.entity.Flight;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Flight Event Publisher - Publishes flight events to Kafka
 */
@Service
public class FlightEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(FlightEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String flightEventsTopic;

    public FlightEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                                @Value("${kafka.topics.flight-events}") String flightEventsTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.flightEventsTopic = flightEventsTopic;
    }

    public void publishFlightCreated(Flight flight) {
        FlightEventPayload payload = FlightEventPayload.forCreation(
                flight.getFlightNumber(), flight.getAirlineId(), flight.getAircraftId(),
                flight.getRoute().getId(), flight.getScheduledDeparture(),
                flight.getScheduledArrival(), flight.getStatus().toString()
        );

        FlightEvent event = FlightEvent.created(flight.getId(), flight.getFlightNumber(), payload);
        publishEvent(event);
    }

    public void publishFlightUpdated(Flight flight) {
        FlightEventPayload payload = FlightEventPayload.forUpdate(
                flight.getFlightNumber(), flight.getAirlineId(), flight.getAircraftId(),
                flight.getScheduledDeparture(), flight.getScheduledArrival()
        );

        FlightEvent event = FlightEvent.updated(flight.getId(), flight.getFlightNumber(), payload);
        publishEvent(event);
    }

    public void publishStatusChanged(Flight flight, String previousStatus) {
        FlightEventPayload payload = FlightEventPayload.forStatusChange(
                flight.getFlightNumber(), previousStatus, flight.getStatus().toString(),
                flight.getActualDeparture(), flight.getActualArrival()
        );

        FlightEvent event = FlightEvent.statusChanged(flight.getId(), flight.getFlightNumber(), payload);
        publishEvent(event);
    }

    public void publishFlightDeleted(Flight flight) {
        FlightEventPayload payload = FlightEventPayload.forDeletion(flight.getFlightNumber());
        FlightEvent event = FlightEvent.deleted(flight.getId(), flight.getFlightNumber(), payload);
        publishEvent(event);
    }

    private void publishEvent(FlightEvent event) {
        try {
            kafkaTemplate.send(flightEventsTopic, event.getFlightId().toString(), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            logger.error("Failed to publish event: {}", ex.getMessage());
                        } else {
                            logger.debug("Published event: {} for flight: {}",
                                    event.getEventType(), event.getFlightNumber());
                        }
                    });
        } catch (Exception e) {
            logger.error("Error publishing flight event: {}", e.getMessage(), e);
        }
    }
}