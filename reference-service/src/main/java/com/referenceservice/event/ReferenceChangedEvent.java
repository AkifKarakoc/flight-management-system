package com.referenceservice.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class ReferenceChangedEvent extends ApplicationEvent {

    private final ReferenceEvent referenceEvent;

    public ReferenceChangedEvent(Object source, ReferenceEvent referenceEvent) {
        super(source);
        this.referenceEvent = referenceEvent;
    }
}
