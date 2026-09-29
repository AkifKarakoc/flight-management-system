package com.flightservice.event;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class RouteChangedEventListener {

    private final RouteEventPublisher eventPublisher;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRouteChanged(RouteChangedEvent event) {
        switch (event.getEventType()) {
            case "ROUTE_CREATED" -> eventPublisher.publishRouteCreated(event.getRoute());
            case "ROUTE_UPDATED" -> eventPublisher.publishRouteUpdated(event.getRoute());
            case "ROUTE_DELETED" -> eventPublisher.publishRouteDeleted(event.getRoute());
        }
    }
}
