package com.inttra.mercury.booking.bridge.common.event;

import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.cloudsdk.notification.annotation.Annotations;
import com.inttra.mercury.cloudsdk.notification.workflow.Event;
import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EventLoggerTest {

    private EventPublisher eventPublisher;
    private EventGenerator eventGenerator;
    private BookingBridgeConfig bookingBridgeConfig;
    private EventLogger eventLogger;

    @BeforeEach
    void setUp() {
        eventPublisher = mock(EventPublisher.class);
        eventGenerator = mock(EventGenerator.class);
        bookingBridgeConfig = mock(BookingBridgeConfig.class);
        when(bookingBridgeConfig.getInQueueUrl()).thenReturn("http://queue.url");
        eventLogger = new EventLogger(eventPublisher, eventGenerator, bookingBridgeConfig);
    }

    @Test
    void logStartRunEventWithMessage_publishesEventAndReturnsEvent() {
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        Map<String, String> tokens = new HashMap<>();
        when(eventGenerator.getStartWorkflowEvent(any(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(event);
        when(event.getTokens()).thenReturn(tokens);

        Event result = eventLogger.logStartRunEventWithMessage(metaData);

        assertSame(event, result);
        assertEquals("http://queue.url", tokens.get("pickupQueue"));
        verify(eventPublisher).publishEvent(argThat(list -> list.contains(event)));
    }

    @Test
    void logCloseRunEvent_withMinimalParams_publishesEvent() {
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        Map<String, String> tokens = new HashMap<>();
        when(eventGenerator.getCloseRunEvent(any(), any(), anyString(), anyString(), any(), anyBoolean(), any()))
                .thenReturn(event);

        // Use a mock or a real enum value for SubType
        Event.SubType subType = mock(Event.SubType.class);

        eventLogger.logCloseRunEvent(metaData, subType, "runId", LocalDateTime.now(), true, tokens);

        verify(eventPublisher).publishEvent(argThat(list -> list.contains(event)));
    }

    @Test
    void logCloseRunEvent_withAllParams_publishesEventAndSetsAnnotations() {
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        Map<String, String> tokens = new HashMap<>();
        Annotations annotations = mock(Annotations.class);

        when(eventGenerator.getCloseRunEvent(any(), any(), anyString(), anyString(), any(), anyBoolean(), any()))
                .thenReturn(event);

        Event.SubType subType = mock(Event.SubType.class);

        eventLogger.logCloseRunEvent(metaData, subType, "runId", "component", LocalDateTime.now(), false, tokens, annotations);

        verify(event).setAnnotations(annotations);
        verify(eventPublisher).publishEvent(argThat(list -> list.contains(event)));
    }

    @Test
    void logCloseRunEvent_withNullAnnotations_doesNotThrow() {
        MetaData metaData = mock(MetaData.class);
        Event event = mock(Event.class);
        Map<String, String> tokens = new HashMap<>();

        when(eventGenerator.getCloseRunEvent(any(), any(), anyString(), anyString(), any(), anyBoolean(), any()))
                .thenReturn(event);

        Event.SubType subType = mock(Event.SubType.class);

        assertDoesNotThrow(() -> eventLogger.logCloseRunEvent(metaData, subType, "runId", "component", LocalDateTime.now(), false, tokens, null));
        verify(event).setAnnotations(null);
        verify(eventPublisher).publishEvent(argThat(list -> list.contains(event)));
    }
}
