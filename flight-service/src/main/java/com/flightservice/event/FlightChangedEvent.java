package com.flightservice.event;

import com.flightservice.entity.Flight;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class FlightChangedEvent extends ApplicationEvent {

    private final Flight flight;
    private final FlightEventType type;
    private final String previousStatus;

    public FlightChangedEvent(Object source, Flight flight, FlightEventType type, String previousStatus) {
        super(source);
        this.flight = flight;
        this.type = type;
        this.previousStatus = previousStatus;
    }
}
