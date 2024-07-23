package com.inttra.mercury.booking.bridge.common.event;

import java.util.List;

/**
 * Publishes system and application events for future processing
 */
@FunctionalInterface
public interface EventPublisher {
    void publishEvent(List<Event> events);
}
