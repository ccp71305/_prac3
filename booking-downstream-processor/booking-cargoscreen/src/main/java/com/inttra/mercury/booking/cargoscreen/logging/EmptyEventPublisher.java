package com.inttra.mercury.booking.cargoscreen.logging;

import com.google.inject.Inject;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.model.Event;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class EmptyEventPublisher implements EventPublisher {

    @Inject
    public EmptyEventPublisher() {}

    @Override
    public void publishEvent(List<Event> events) {
        // do nothing
        log.debug("Received {} events", events.size());
    }
}
