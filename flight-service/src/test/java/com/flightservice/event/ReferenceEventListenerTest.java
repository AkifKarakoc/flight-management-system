package com.flightservice.event;

import com.flightservice.config.CacheConfig;
import com.flightservice.service.cache.ReferenceDataCacheService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.kafka.support.Acknowledgment;

import java.util.Locale;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReferenceEventListenerTest {

    private final Locale originalLocale = Locale.getDefault();
    private ReferenceDataCacheService cacheService;
    private Cache flightsCache;
    private Cache routesCache;
    private ReferenceEventListener listener;

    @BeforeEach
    void setUp() {
        // Under a Turkish locale "Airline".toUpperCase() yields a dotted capital I and would not match "AIRLINE"
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        cacheService = mock(ReferenceDataCacheService.class);
        flightsCache = mock(Cache.class);
        routesCache = mock(Cache.class);
        CacheManager cacheManager = mock(CacheManager.class);
        when(cacheManager.getCache(CacheConfig.FLIGHTS_CACHE)).thenReturn(flightsCache);
        when(cacheManager.getCache(CacheConfig.ROUTES_CACHE)).thenReturn(routesCache);
        listener = new ReferenceEventListener(cacheService, cacheManager);
    }

    @AfterEach
    void tearDown() {
        Locale.setDefault(originalLocale);
    }

    private void handle(ReferenceEventType type, String entityType) {
        ReferenceEvent event = ReferenceEvent.builder()
                .eventType(type)
                .entityType(entityType)
                .entityId(1L)
                .build();
        listener.handleReferenceEvent(event, "reference.events", 0, 0L, mock(Acknowledgment.class));
    }

    @Test
    void airlineUpdateInvalidatesAirlineEntryUnderTurkishLocale() {
        handle(ReferenceEventType.AIRLINE_UPDATED, "Airline");

        verify(cacheService).invalidateAirlineById(1L);
    }

    @Test
    void airportDeleteInvalidatesAllAirportEntriesUnderTurkishLocale() {
        handle(ReferenceEventType.AIRPORT_DELETED, "Airport");

        verify(cacheService).invalidateAirportCache();
    }

    @Test
    void airlineUpdateClearsFlightsCacheButNotRoutes() {
        handle(ReferenceEventType.AIRLINE_UPDATED, "Airline");

        verify(flightsCache).clear();
        verify(routesCache, never()).clear();
    }

    @Test
    void airportUpdateClearsFlightsAndRoutesCaches() {
        handle(ReferenceEventType.AIRPORT_UPDATED, "Airport");

        verify(flightsCache).clear();
        verify(routesCache).clear();
    }

    @Test
    void eventsThatDoNotInvalidateLeaveCachesUntouched() {
        handle(ReferenceEventType.AIRLINE_CREATED, "Airline");

        verify(flightsCache, never()).clear();
    }
}
