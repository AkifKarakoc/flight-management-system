package com.flightservice.event;

import com.flightservice.entity.Route;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RouteChangedEvent extends ApplicationEvent {

    private final Route route;
    private final String eventType;

    public RouteChangedEvent(Object source, Route route, String eventType) {
        super(source);
        this.route = route;
        this.eventType = eventType;
    }
}
