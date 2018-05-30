package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;

import java.util.List;

/**
 * Publishes system and application events for future processing
 */
@FunctionalInterface
public interface EventPublisher {
    void publishEvent(List<Event> events);
}
