package com.inttra.atlantida.appianway.event;

import java.util.List;

/**
 * Publishes system and application events for future processing
 */
public interface EventPublisher {

    void publishEvent(List<Event> events);
}
