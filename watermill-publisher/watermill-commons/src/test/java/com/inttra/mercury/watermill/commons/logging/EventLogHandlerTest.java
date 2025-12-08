package com.inttra.mercury.watermill.commons.logging;

import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.messaging.model.Annotations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventLogHandlerTest {
    private EventLogger eventLogger;
    private RandomGenerator randomGenerator;
    private EventLogHandler eventLogHandler;
    private MetaData metaData;

    @BeforeEach
    void setUp() {
        eventLogger = mock(EventLogger.class);
        randomGenerator = mock(RandomGenerator.class);
        eventLogHandler = new EventLogHandler(eventLogger, randomGenerator);
        metaData = new MetaData.Builder("wf", "pwf", "rwf", "bucket", "file", "component", LocalDateTime.now())
                .setExitStatus("status")
                .setMessageId("msgid")
                .setProjections(Collections.emptyMap())
                .build();
        when(randomGenerator.randomUUID()).thenReturn("uuid");
    }

    @Test
    void logEvent_success_noException() {
        Map<String, String> tokens = new HashMap<>();
        eventLogHandler.logEvent(metaData, "pickup", "component", true, tokens, null);
        verify(eventLogger, times(1)).logCloseRunEvent(any(), isNull(), eq("uuid"), eq("pickup"), eq("component"), any(), eq(true), eq(tokens), isNull());
    }

    @Test
    void logEvent_failure_noException() {
        Map<String, String> tokens = new HashMap<>();
        eventLogHandler.logEvent(metaData, "pickup", "component", false, tokens, null);
        verify(eventLogger, times(1)).logCloseRunEvent(any(), isNull(), eq("uuid"), eq("pickup"), eq("component"), any(), eq(false), eq(tokens), isNull());
    }

    @Test
    void logEvent_success_withException() {
        Map<String, String> tokens = new HashMap<>();
        Exception ex = new RuntimeException("fail");
        eventLogHandler.logEvent(metaData, "pickup", "component", true, tokens, ex);
        verify(eventLogger, times(1)).logCloseRunEvent(any(), isNull(), eq("uuid"), eq("pickup"), eq("component"), any(), eq(true), eq(tokens), any(Annotations.class));
    }

    @Test
    void logEvent_failure_withException() {
        Map<String, String> tokens = new HashMap<>();
        Exception ex = new RuntimeException("fail");
        eventLogHandler.logEvent(metaData, "pickup", "component", false, tokens, ex);
        verify(eventLogger, times(1)).logCloseRunEvent(any(), isNull(), eq("uuid"), eq("pickup"), eq("component"), any(), eq(false), eq(tokens), any(Annotations.class));
    }

    @Test
    void logEvent_nullTokens() {
        eventLogHandler.logEvent(metaData, "pickup", "component", true, null, null);
        verify(eventLogger, times(1)).logCloseRunEvent(any(), isNull(), eq("uuid"), eq("pickup"), eq("component"), any(), eq(true), isNull(), isNull());
    }

    @Test
    void constructor_injectsDependencies() {
        assertNotNull(new EventLogHandler(eventLogger, randomGenerator));
    }
}

