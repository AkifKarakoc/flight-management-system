package com.flightservice.event;

import com.flightservice.service.cache.ReferenceDataCacheService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.Acknowledgment;

import java.util.Locale;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ReferenceEventListenerTest {

    private final Locale originalLocale = Locale.getDefault();
    private ReferenceDataCacheService cacheService;
    private ReferenceEventListener listener;

    @BeforeEach
    void setUp() {
        // Under a Turkish locale "Airline".toUpperCase() yields a dotted capital I and would not match "AIRLINE"
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        cacheService = mock(ReferenceDataCacheService.class);
        listener = new ReferenceEventListener(cacheService);
    }

    @AfterEach
    void tearDown() {
        Locale.setDefault(originalLocale);
    }

    private ReferenceEvent event(ReferenceEventType type, String entityType) {
        return ReferenceEvent.builder()
                .eventType(type)
                .entityType(entityType)
                .entityId(1L)
                .build();
    }

    @Test
    void airlineUpdateInvalidatesAirlineEntryUnderTurkishLocale() {
        listener.handleReferenceEvent(event(ReferenceEventType.AIRLINE_UPDATED, "Airline"),
                "reference.events", 0, 0L, mock(Acknowledgment.class));

        verify(cacheService).invalidateAirlineById(1L);
    }

    @Test
    void airportDeleteInvalidatesAllAirportEntriesUnderTurkishLocale() {
        listener.handleReferenceEvent(event(ReferenceEventType.AIRPORT_DELETED, "Airport"),
                "reference.events", 0, 0L, mock(Acknowledgment.class));

        verify(cacheService).invalidateAirportCache();
    }
}
