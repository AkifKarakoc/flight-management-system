package com.flightservice.event;

import com.flightservice.entity.Flight;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class FlightChangedEventListener {

    private final FlightEventPublisher eventPublisher;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onFlightChanged(FlightChangedEvent event) {
        Flight flight = event.getFlight();
        switch (event.getType()) {
            case FLIGHT_CREATED -> eventPublisher.publishFlightCreated(flight);
            case FLIGHT_UPDATED -> eventPublisher.publishFlightUpdated(flight);
            case FLIGHT_STATUS_CHANGED -> eventPublisher.publishStatusChanged(flight, event.getPreviousStatus());
            case FLIGHT_DELETED -> eventPublisher.publishFlightDeleted(flight);
        }
    }
}
