package com.flightservice.enums;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FlightStatusTest {

    @Test
    void sameStatusIsAlwaysAValidTransition() {
        for (FlightStatus status : FlightStatus.values()) {
            assertThat(status.canTransitionTo(status))
                    .as("transition from %s to itself", status)
                    .isTrue();
        }
    }

    @Test
    void scheduledCanTransitionToDelayedDepartedAndCancelled() {
        assertThat(FlightStatus.SCHEDULED.canTransitionTo(FlightStatus.DELAYED)).isTrue();
        assertThat(FlightStatus.SCHEDULED.canTransitionTo(FlightStatus.DEPARTED)).isTrue();
        assertThat(FlightStatus.SCHEDULED.canTransitionTo(FlightStatus.CANCELLED)).isTrue();
    }

    @Test
    void scheduledCannotSkipToEnRouteOrArrived() {
        assertThat(FlightStatus.SCHEDULED.canTransitionTo(FlightStatus.EN_ROUTE)).isFalse();
        assertThat(FlightStatus.SCHEDULED.canTransitionTo(FlightStatus.ARRIVED)).isFalse();
    }

    @Test
    void delayedCanTransitionToScheduledDepartedAndCancelled() {
        assertThat(FlightStatus.DELAYED.canTransitionTo(FlightStatus.SCHEDULED)).isTrue();
        assertThat(FlightStatus.DELAYED.canTransitionTo(FlightStatus.DEPARTED)).isTrue();
        assertThat(FlightStatus.DELAYED.canTransitionTo(FlightStatus.CANCELLED)).isTrue();
    }

    @Test
    void delayedCannotTransitionToEnRouteOrArrived() {
        assertThat(FlightStatus.DELAYED.canTransitionTo(FlightStatus.EN_ROUTE)).isFalse();
        assertThat(FlightStatus.DELAYED.canTransitionTo(FlightStatus.ARRIVED)).isFalse();
    }

    @Test
    void departedCanTransitionToEnRouteOrArrived() {
        assertThat(FlightStatus.DEPARTED.canTransitionTo(FlightStatus.EN_ROUTE)).isTrue();
        assertThat(FlightStatus.DEPARTED.canTransitionTo(FlightStatus.ARRIVED)).isTrue();
    }

    @Test
    void departedCannotTransitionBackToScheduledDelayedOrCancelled() {
        assertThat(FlightStatus.DEPARTED.canTransitionTo(FlightStatus.SCHEDULED)).isFalse();
        assertThat(FlightStatus.DEPARTED.canTransitionTo(FlightStatus.DELAYED)).isFalse();
        assertThat(FlightStatus.DEPARTED.canTransitionTo(FlightStatus.CANCELLED)).isFalse();
    }

    @Test
    void enRouteCanOnlyTransitionToArrived() {
        assertThat(FlightStatus.EN_ROUTE.canTransitionTo(FlightStatus.ARRIVED)).isTrue();
        assertThat(FlightStatus.EN_ROUTE.canTransitionTo(FlightStatus.SCHEDULED)).isFalse();
        assertThat(FlightStatus.EN_ROUTE.canTransitionTo(FlightStatus.DELAYED)).isFalse();
        assertThat(FlightStatus.EN_ROUTE.canTransitionTo(FlightStatus.DEPARTED)).isFalse();
        assertThat(FlightStatus.EN_ROUTE.canTransitionTo(FlightStatus.CANCELLED)).isFalse();
    }

    @Test
    void arrivedAndCancelledAreFinalStatesWithNoOutgoingTransitions() {
        for (FlightStatus target : FlightStatus.values()) {
            if (target != FlightStatus.ARRIVED) {
                assertThat(FlightStatus.ARRIVED.canTransitionTo(target))
                        .as("ARRIVED -> %s", target)
                        .isFalse();
            }
            if (target != FlightStatus.CANCELLED) {
                assertThat(FlightStatus.CANCELLED.canTransitionTo(target))
                        .as("CANCELLED -> %s", target)
                        .isFalse();
            }
        }
    }

    @Test
    void requiresActualDepartureIsTrueForDepartedEnRouteAndArrived() {
        assertThat(FlightStatus.DEPARTED.requiresActualDeparture()).isTrue();
        assertThat(FlightStatus.EN_ROUTE.requiresActualDeparture()).isTrue();
        assertThat(FlightStatus.ARRIVED.requiresActualDeparture()).isTrue();
    }

    @Test
    void requiresActualDepartureIsFalseForScheduledDelayedAndCancelled() {
        assertThat(FlightStatus.SCHEDULED.requiresActualDeparture()).isFalse();
        assertThat(FlightStatus.DELAYED.requiresActualDeparture()).isFalse();
        assertThat(FlightStatus.CANCELLED.requiresActualDeparture()).isFalse();
    }

    @Test
    void requiresActualArrivalIsTrueOnlyForArrived() {
        assertThat(FlightStatus.ARRIVED.requiresActualArrival()).isTrue();
        assertThat(FlightStatus.SCHEDULED.requiresActualArrival()).isFalse();
        assertThat(FlightStatus.DELAYED.requiresActualArrival()).isFalse();
        assertThat(FlightStatus.DEPARTED.requiresActualArrival()).isFalse();
        assertThat(FlightStatus.EN_ROUTE.requiresActualArrival()).isFalse();
        assertThat(FlightStatus.CANCELLED.requiresActualArrival()).isFalse();
    }
}
