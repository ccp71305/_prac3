package com.inttra.mercury.booking.cargoscreen.logging;

import com.inttra.mercury.messaging.model.Event;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;

class EmptyEventPublisherTest {

    private EmptyEventPublisher emptyEventPublisher;

    @BeforeEach
    void setUp() {
        emptyEventPublisher = new EmptyEventPublisher();
    }

    @Test
    void testConstructor() {
        assertDoesNotThrow(() -> new EmptyEventPublisher());
    }


    @Test
    void testPublishEvent_EmptyList() {
        List<Event> emptyList = Collections.emptyList();
        assertDoesNotThrow(() -> emptyEventPublisher.publishEvent(emptyList));
    }

    
}