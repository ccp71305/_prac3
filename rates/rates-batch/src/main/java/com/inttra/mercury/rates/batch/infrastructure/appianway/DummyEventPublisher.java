package com.inttra.mercury.rates.batch.infrastructure.appianway;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class DummyEventPublisher implements EventPublisher {
    @Override
    public void publishEvent(List<Event> events) {
        events.forEach(
                e -> log.debug("Published Event: " + e.toString())
        );
    }
}

