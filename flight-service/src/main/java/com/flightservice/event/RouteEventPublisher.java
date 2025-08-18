package com.flightservice.event;

import com.flightservice.entity.Route;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Route Event Publisher - Publishes route events to Kafka
 */
@Service
public class RouteEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(RouteEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String flightEventsTopic;

    public RouteEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                               @Value("${kafka.topics.flight-events}") String flightEventsTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.flightEventsTopic = flightEventsTopic;
    }

    public void publishRouteCreated(Route route) {
        Map<String, Object> event = createRouteEvent("ROUTE_CREATED", route);
        publishEvent(event, route.getId());
    }

    public void publishRouteUpdated(Route route) {
        Map<String, Object> event = createRouteEvent("ROUTE_UPDATED", route);
        publishEvent(event, route.getId());
    }

    public void publishRouteDeleted(Route route) {
        Map<String, Object> event = createRouteEvent("ROUTE_DELETED", route);
        publishEvent(event, route.getId());
    }

    private Map<String, Object> createRouteEvent(String eventType, Route route) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", eventType);
        event.put("timestamp", LocalDateTime.now());
        event.put("routeId", route.getId());
        event.put("routeName", route.getName());
        event.put("source", "flight-service");

        Map<String, Object> payload = new HashMap<>();
        payload.put("routeId", route.getId());
        payload.put("name", route.getName());
        payload.put("originAirportId", route.getOriginAirportId());
        payload.put("destinationAirportId", route.getDestinationAirportId());
        payload.put("viaAirportIds", route.getViaAirportIds()); // DÜZELTİLDİ: getViaAirportIds() kullanıldı
        payload.put("active", route.getActive());

        event.put("payload", payload);
        return event;
    }

    private void publishEvent(Map<String, Object> event, Long routeId) {
        try {
            kafkaTemplate.send(flightEventsTopic, routeId.toString(), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            logger.error("Failed to publish route event: {}", ex.getMessage());
                        } else {
                            logger.debug("Published route event: {} for route: {}",
                                    event.get("eventType"), routeId);
                        }
                    });
        } catch (Exception e) {
            logger.error("Error publishing route event: {}", e.getMessage(), e);
        }
    }
}