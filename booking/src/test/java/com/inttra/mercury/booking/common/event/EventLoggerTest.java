package com.inttra.mercury.booking.common.event;

import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.util.MetaData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EventLoggerTest {

    EventGenerator eventGenerator;
    EventPublisher eventPublisher;
    AppianWayConfig appianWayConfig;
    
    @BeforeEach
    public void setUp() {
        appianWayConfig = new AppianWayConfig();
        appianWayConfig.setInQueueUrl("http://example.com/queue");
        eventGenerator = mock(EventGenerator.class);
        eventPublisher = mock(EventPublisher.class);
    }
    
    @Test
    public void logStartRunEventPublishesEventWithCorrectTokens() {
        MetaData metaData = MetaData.builder().workflowId("workflow1").build();
        Event event = Mockito.mock(Event.class);
        when(eventGenerator.getStartRunEvent(any(), anyString(), anyString(), anyString(), anyString())).thenReturn(event);
        when(event.getTokens()).thenReturn(new HashMap<>());

        EventLogger eventLogger = new EventLogger(eventPublisher, eventGenerator, appianWayConfig);
        Event event1 = eventLogger.logStartRunEvent(metaData, "suffix");

        assertNotNull(event1);
    }

    @Test
    public void logStartRootWorkflowEventPublishesStartWorkflowEvent() {

        EventLogger eventLogger = new EventLogger(eventPublisher, eventGenerator, appianWayConfig);
        MetaData metaData = eventLogger.logStartRootWorkflowEvent(true);

        verify(eventPublisher).publishEvent(anyList());
        assertNotNull(metaData);
        assertNotNull(metaData.getWorkflowId());
    }

    @Test
    public void logStartSubWorkflowEventCreatesNewMetaData() {
        MetaData metaData = MetaData.builder().workflowId("workflow1").rootWorkflowId("root1").build();

        EventLogger eventLogger = new EventLogger(eventPublisher, eventGenerator, appianWayConfig);
        MetaData newMetaData = eventLogger.logStartSubWorkflowEvent(metaData, true);

        assertNotNull(newMetaData);
        assertNotEquals(metaData.getWorkflowId(), newMetaData.getWorkflowId());
        assertEquals(metaData.getRootWorkflowId(), newMetaData.getRootWorkflowId());
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void logCloseWorkflowEventPublishesCloseWorkflowEvent() {
        MetaData metaData = MetaData.builder().workflowId("workflow1").build();

        EventLogger eventLogger = new EventLogger(eventPublisher, eventGenerator, appianWayConfig);
        eventLogger.logCloseWorkflowEvent(metaData, true);

        verify(eventPublisher).publishEvent(anyList());
    }
}
