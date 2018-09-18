package com.inttra.mercury.rates.batch.infrastructure.appianway;

import java.util.List;

/**
 * Publishes system and application events for future processing
 */
@FunctionalInterface
public interface EventPublisher {
    void publishEvent(List<Event> events);
}
