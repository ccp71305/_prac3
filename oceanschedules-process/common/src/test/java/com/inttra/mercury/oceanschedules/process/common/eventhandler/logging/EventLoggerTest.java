package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.WorkflowAware;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class EventLoggerTest {

    @Mock
    private EventPublisher eventPublisher;

    @Mock
    private EventGenerator eventGenerator;

    @Mock
    private WorkflowAware workflowAware;

    @Mock
    private Event mockStartRunEvent;

    @Mock
    private Event mockCloseRunEvent;

    @Mock
    private Event mockStartWorkflowEvent;

    @Mock
    private Event mockCloseWorkflowEvent;

    private EventLogger eventLogger;

    private static final String RUN_ID = "run-123";
    private static final String CONTENT = "{\"key\":\"value\"}";
    private static final String QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
    private static final String COMPONENT_NAME = "TestComponent";

    @Before
    public void setUp() {
        eventLogger = new EventLogger(eventPublisher, eventGenerator);
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        EventLogger logger = new EventLogger(eventPublisher, eventGenerator);

        // Assert
        assertNotNull(logger);
    }

    // ===== logStartRunEvent Tests (with queue) =====

    @Test
    public void testLogStartRunEvent_WithQueue_PublishesEvent() {
        // Arrange
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME))
                .thenReturn(mockStartRunEvent);

        // Act
        Event result = eventLogger.logStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(mockStartRunEvent, result);
        verify(eventGenerator).getStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogStartRunEvent_WithQueue_PublishesSingleEvent() {
        // Arrange
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME))
                .thenReturn(mockStartRunEvent);
        ArgumentCaptor<List<Event>> eventListCaptor = ArgumentCaptor.forClass(List.class);

        // Act
        eventLogger.logStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME);

        // Assert
        verify(eventPublisher).publishEvent(eventListCaptor.capture());
        List<Event> publishedEvents = eventListCaptor.getValue();
        assertEquals(1, publishedEvents.size());
        assertEquals(mockStartRunEvent, publishedEvents.get(0));
    }

    @Test
    public void testLogStartRunEvent_WithQueue_ReturnsGeneratedEvent() {
        // Arrange
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME))
                .thenReturn(mockStartRunEvent);

        // Act
        Event result = eventLogger.logStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME);

        // Assert
        assertSame(mockStartRunEvent, result);
    }

    @Test
    public void testLogStartRunEvent_WithQueue_NullContent() {
        // Arrange
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, null, QUEUE_URL, COMPONENT_NAME))
                .thenReturn(mockStartRunEvent);

        // Act
        Event result = eventLogger.logStartRunEvent(workflowAware, RUN_ID, null, QUEUE_URL, COMPONENT_NAME);

        // Assert
        assertNotNull(result);
        verify(eventGenerator).getStartRunEvent(workflowAware, RUN_ID, null, QUEUE_URL, COMPONENT_NAME);
        verify(eventPublisher).publishEvent(anyList());
    }

    // ===== logStartRunEvent Tests (without queue) =====

    @Test
    public void testLogStartRunEvent_WithoutQueue_PublishesEvent() {
        // Arrange
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME))
                .thenReturn(mockStartRunEvent);

        // Act
        Event result = eventLogger.logStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(mockStartRunEvent, result);
        verify(eventGenerator).getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogStartRunEvent_WithoutQueue_PublishesSingleEvent() {
        // Arrange
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME))
                .thenReturn(mockStartRunEvent);
        ArgumentCaptor<List<Event>> eventListCaptor = ArgumentCaptor.forClass(List.class);

        // Act
        eventLogger.logStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);

        // Assert
        verify(eventPublisher).publishEvent(eventListCaptor.capture());
        List<Event> publishedEvents = eventListCaptor.getValue();
        assertEquals(1, publishedEvents.size());
        assertEquals(mockStartRunEvent, publishedEvents.get(0));
    }

    @Test
    public void testLogStartRunEvent_WithoutQueue_ReturnsGeneratedEvent() {
        // Arrange
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME))
                .thenReturn(mockStartRunEvent);

        // Act
        Event result = eventLogger.logStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);

        // Assert
        assertSame(mockStartRunEvent, result);
    }

    // ===== logCloseRunEvent Tests (with queue URL) =====

    @Test
    public void testLogCloseRunEvent_WithQueueUrl_Success() {
        // Arrange
        when(eventGenerator.getCloseRunEvent(
                eq(workflowAware),
                eq(mockStartRunEvent),
                eq(RUN_ID),
                eq(CONTENT),
                eq(COMPONENT_NAME),
                eq(true),
                anyMap()))
                .thenReturn(mockCloseRunEvent);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME, true);

        // Assert
        verify(eventGenerator).getCloseRunEvent(
                eq(workflowAware),
                eq(mockStartRunEvent),
                eq(RUN_ID),
                eq(CONTENT),
                eq(COMPONENT_NAME),
                eq(true),
                anyMap());
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogCloseRunEvent_WithQueueUrl_PassesCorrectTokens() {
        // Arrange
        ArgumentCaptor<Map<String, String>> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        when(eventGenerator.getCloseRunEvent(
                eq(workflowAware),
                eq(mockStartRunEvent),
                eq(RUN_ID),
                eq(CONTENT),
                eq(COMPONENT_NAME),
                eq(true),
                tokensCaptor.capture()))
                .thenReturn(mockCloseRunEvent);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME, true);

        // Assert
        Map<String, String> capturedTokens = tokensCaptor.getValue();
        assertNotNull(capturedTokens);
        assertEquals(1, capturedTokens.size());
        assertEquals(QUEUE_URL, capturedTokens.get(EventGenerator.DROP_OFF_QUEUE));
    }

    @Test
    public void testLogCloseRunEvent_WithQueueUrl_Failure() {
        // Arrange
        when(eventGenerator.getCloseRunEvent(
                eq(workflowAware),
                eq(mockStartRunEvent),
                eq(RUN_ID),
                eq(CONTENT),
                eq(COMPONENT_NAME),
                eq(false),
                anyMap()))
                .thenReturn(mockCloseRunEvent);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME, false);

        // Assert
        verify(eventGenerator).getCloseRunEvent(
                eq(workflowAware),
                eq(mockStartRunEvent),
                eq(RUN_ID),
                eq(CONTENT),
                eq(COMPONENT_NAME),
                eq(false),
                anyMap());
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogCloseRunEvent_WithQueueUrl_PublishesSingleEvent() {
        // Arrange
        when(eventGenerator.getCloseRunEvent(
                any(WorkflowAware.class),
                any(Event.class),
                anyString(),
                anyString(),
                anyString(),
                anyBoolean(),
                anyMap()))
                .thenReturn(mockCloseRunEvent);
        ArgumentCaptor<List<Event>> eventListCaptor = ArgumentCaptor.forClass(List.class);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME, true);

        // Assert
        verify(eventPublisher).publishEvent(eventListCaptor.capture());
        List<Event> publishedEvents = eventListCaptor.getValue();
        assertEquals(1, publishedEvents.size());
        assertEquals(mockCloseRunEvent, publishedEvents.get(0));
    }

    // ===== logCloseRunEvent Tests (with tokens map, no runId) =====

    @Test
    public void testLogCloseRunEvent_WithTokensMap_Success() {
        // Arrange
        Map<String, String> tokens = new HashMap<>();
        tokens.put("key1", "value1");
        tokens.put("key2", "value2");
        
        when(eventGenerator.getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, tokens))
                .thenReturn(mockCloseRunEvent);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, tokens);

        // Assert
        verify(eventGenerator).getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, tokens);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogCloseRunEvent_WithTokensMap_Failure() {
        // Arrange
        Map<String, String> tokens = Collections.emptyMap();
        when(eventGenerator.getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, false, tokens))
                .thenReturn(mockCloseRunEvent);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, false, tokens);

        // Assert
        verify(eventGenerator).getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, false, tokens);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogCloseRunEvent_WithTokensMap_EmptyTokens() {
        // Arrange
        Map<String, String> emptyTokens = Collections.emptyMap();
        when(eventGenerator.getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, emptyTokens))
                .thenReturn(mockCloseRunEvent);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, emptyTokens);

        // Assert
        verify(eventGenerator).getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, emptyTokens);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogCloseRunEvent_WithTokensMap_PublishesSingleEvent() {
        // Arrange
        Map<String, String> tokens = ImmutableMap.of("token", "value");
        when(eventGenerator.getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, tokens))
                .thenReturn(mockCloseRunEvent);
        ArgumentCaptor<List<Event>> eventListCaptor = ArgumentCaptor.forClass(List.class);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, tokens);

        // Assert
        verify(eventPublisher).publishEvent(eventListCaptor.capture());
        List<Event> publishedEvents = eventListCaptor.getValue();
        assertEquals(1, publishedEvents.size());
        assertEquals(mockCloseRunEvent, publishedEvents.get(0));
    }

    // ===== logCloseRunEvent Tests (with runId and tokens map) =====

    @Test
    public void testLogCloseRunEvent_WithRunIdAndTokens_Success() {
        // Arrange
        Map<String, String> tokens = new HashMap<>();
        tokens.put(EventGenerator.DROP_OFF_QUEUE, QUEUE_URL);
        tokens.put(EventGenerator.NEXT_RETRY_TIME, "2025-12-08T10:30:00Z");
        
        when(eventGenerator.getCloseRunEvent(
                workflowAware,
                mockStartRunEvent,
                RUN_ID,
                CONTENT,
                COMPONENT_NAME,
                true,
                tokens))
                .thenReturn(mockCloseRunEvent);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, RUN_ID, CONTENT, COMPONENT_NAME, true, tokens);

        // Assert
        verify(eventGenerator).getCloseRunEvent(
                workflowAware,
                mockStartRunEvent,
                RUN_ID,
                CONTENT,
                COMPONENT_NAME,
                true,
                tokens);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogCloseRunEvent_WithRunIdAndTokens_Failure() {
        // Arrange
        Map<String, String> tokens = Collections.emptyMap();
        when(eventGenerator.getCloseRunEvent(
                workflowAware,
                mockStartRunEvent,
                RUN_ID,
                CONTENT,
                COMPONENT_NAME,
                false,
                tokens))
                .thenReturn(mockCloseRunEvent);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, RUN_ID, CONTENT, COMPONENT_NAME, false, tokens);

        // Assert
        verify(eventGenerator).getCloseRunEvent(
                workflowAware,
                mockStartRunEvent,
                RUN_ID,
                CONTENT,
                COMPONENT_NAME,
                false,
                tokens);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogCloseRunEvent_WithRunIdAndTokens_PublishesSingleEvent() {
        // Arrange
        Map<String, String> tokens = new HashMap<>();
        tokens.put("key", "value");
        when(eventGenerator.getCloseRunEvent(
                workflowAware,
                mockStartRunEvent,
                RUN_ID,
                CONTENT,
                COMPONENT_NAME,
                true,
                tokens))
                .thenReturn(mockCloseRunEvent);
        ArgumentCaptor<List<Event>> eventListCaptor = ArgumentCaptor.forClass(List.class);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, RUN_ID, CONTENT, COMPONENT_NAME, true, tokens);

        // Assert
        verify(eventPublisher).publishEvent(eventListCaptor.capture());
        List<Event> publishedEvents = eventListCaptor.getValue();
        assertEquals(1, publishedEvents.size());
        assertEquals(mockCloseRunEvent, publishedEvents.get(0));
    }

    // ===== logStartWorkflowEvent Tests =====

    @Test
    public void testLogStartWorkflowEvent_Success() {
        // Arrange
        when(eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true))
                .thenReturn(mockStartWorkflowEvent);

        // Act
        eventLogger.logStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);

        // Assert
        verify(eventGenerator).getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogStartWorkflowEvent_Failure() {
        // Arrange
        when(eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, false))
                .thenReturn(mockStartWorkflowEvent);

        // Act
        eventLogger.logStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, false);

        // Assert
        verify(eventGenerator).getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, false);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogStartWorkflowEvent_PublishesSingleEvent() {
        // Arrange
        when(eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true))
                .thenReturn(mockStartWorkflowEvent);
        ArgumentCaptor<List<Event>> eventListCaptor = ArgumentCaptor.forClass(List.class);

        // Act
        eventLogger.logStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);

        // Assert
        verify(eventPublisher).publishEvent(eventListCaptor.capture());
        List<Event> publishedEvents = eventListCaptor.getValue();
        assertEquals(1, publishedEvents.size());
        assertEquals(mockStartWorkflowEvent, publishedEvents.get(0));
    }

    @Test
    public void testLogStartWorkflowEvent_WithNullContent() {
        // Arrange
        when(eventGenerator.getStartWorkflowEvent(workflowAware, null, COMPONENT_NAME, true))
                .thenReturn(mockStartWorkflowEvent);

        // Act
        eventLogger.logStartWorkflowEvent(workflowAware, null, COMPONENT_NAME, true);

        // Assert
        verify(eventGenerator).getStartWorkflowEvent(workflowAware, null, COMPONENT_NAME, true);
        verify(eventPublisher).publishEvent(anyList());
    }

    // ===== logCloseWorkflowEvent Tests =====

    @Test
    public void testLogCloseWorkflowEvent_Success() {
        // Arrange
        when(eventGenerator.getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true))
                .thenReturn(mockCloseWorkflowEvent);

        // Act
        eventLogger.logCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);

        // Assert
        verify(eventGenerator).getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogCloseWorkflowEvent_Failure() {
        // Arrange
        when(eventGenerator.getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, false))
                .thenReturn(mockCloseWorkflowEvent);

        // Act
        eventLogger.logCloseWorkflowEvent(workflowAware, COMPONENT_NAME, false);

        // Assert
        verify(eventGenerator).getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, false);
        verify(eventPublisher).publishEvent(anyList());
    }

    @Test
    public void testLogCloseWorkflowEvent_PublishesSingleEvent() {
        // Arrange
        when(eventGenerator.getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true))
                .thenReturn(mockCloseWorkflowEvent);
        ArgumentCaptor<List<Event>> eventListCaptor = ArgumentCaptor.forClass(List.class);

        // Act
        eventLogger.logCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);

        // Assert
        verify(eventPublisher).publishEvent(eventListCaptor.capture());
        List<Event> publishedEvents = eventListCaptor.getValue();
        assertEquals(1, publishedEvents.size());
        assertEquals(mockCloseWorkflowEvent, publishedEvents.get(0));
    }

    // ===== Integration Tests =====

    @Test
    public void testCompleteRunCycle_WithQueue() {
        // Arrange
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME))
                .thenReturn(mockStartRunEvent);
        when(eventGenerator.getCloseRunEvent(
                eq(workflowAware),
                eq(mockStartRunEvent),
                eq(RUN_ID),
                eq(CONTENT),
                eq(COMPONENT_NAME),
                eq(true),
                anyMap()))
                .thenReturn(mockCloseRunEvent);

        // Act
        Event startEvent = eventLogger.logStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME);
        eventLogger.logCloseRunEvent(workflowAware, startEvent, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME, true);

        // Assert
        verify(eventGenerator).getStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME);
        verify(eventGenerator).getCloseRunEvent(
                eq(workflowAware),
                eq(mockStartRunEvent),
                eq(RUN_ID),
                eq(CONTENT),
                eq(COMPONENT_NAME),
                eq(true),
                anyMap());
        verify(eventPublisher, times(2)).publishEvent(anyList());
    }

    @Test
    public void testCompleteRunCycle_WithoutQueue() {
        // Arrange
        Map<String, String> tokens = ImmutableMap.of("finalToken", "finalValue");
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME))
                .thenReturn(mockStartRunEvent);
        when(eventGenerator.getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, tokens))
                .thenReturn(mockCloseRunEvent);

        // Act
        Event startEvent = eventLogger.logStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        eventLogger.logCloseRunEvent(workflowAware, startEvent, CONTENT, true, tokens);

        // Assert
        verify(eventGenerator).getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        verify(eventGenerator).getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, tokens);
        verify(eventPublisher, times(2)).publishEvent(anyList());
    }

    @Test
    public void testCompleteWorkflowCycle() {
        // Arrange
        when(eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true))
                .thenReturn(mockStartWorkflowEvent);
        when(eventGenerator.getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true))
                .thenReturn(mockCloseWorkflowEvent);

        // Act
        eventLogger.logStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);
        eventLogger.logCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);

        // Assert
        verify(eventGenerator).getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);
        verify(eventGenerator).getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);
        verify(eventPublisher, times(2)).publishEvent(anyList());
    }

    // ===== Error Handling Tests =====

    @Test
    public void testLogStartRunEvent_WhenGeneratorThrowsException_PropagatesException() {
        // Arrange
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME))
                .thenThrow(new RuntimeException("Generator error"));

        // Act & Assert
        try {
            eventLogger.logStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Generator error", e.getMessage());
            verify(eventPublisher, never()).publishEvent(anyList());
        }
    }

    @Test
    public void testLogCloseRunEvent_WhenPublisherThrowsException_PropagatesException() {
        // Arrange
        when(eventGenerator.getCloseRunEvent(
                eq(workflowAware),
                eq(mockStartRunEvent),
                eq(RUN_ID),
                eq(CONTENT),
                eq(COMPONENT_NAME),
                eq(true),
                anyMap()))
                .thenReturn(mockCloseRunEvent);
        doThrow(new RuntimeException("Publisher error")).when(eventPublisher).publishEvent(anyList());

        // Act & Assert
        try {
            eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME, true);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Publisher error", e.getMessage());
        }
    }

    @Test
    public void testLogStartWorkflowEvent_WhenPublisherThrowsException_PropagatesException() {
        // Arrange
        when(eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true))
                .thenReturn(mockStartWorkflowEvent);
        doThrow(new RuntimeException("Publisher error")).when(eventPublisher).publishEvent(anyList());

        // Act & Assert
        try {
            eventLogger.logStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Publisher error", e.getMessage());
        }
    }

    // ===== Edge Case Tests =====

    @Test
    public void testLogCloseRunEvent_WithQueueUrl_CallsDelegateMethod() {
        // Arrange
        when(eventGenerator.getCloseRunEvent(
                eq(workflowAware),
                eq(mockStartRunEvent),
                eq(RUN_ID),
                eq(CONTENT),
                eq(COMPONENT_NAME),
                eq(true),
                anyMap()))
                .thenReturn(mockCloseRunEvent);

        // Act
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME, true);

        // Assert
        // Verify that the method creates ImmutableMap with DROP_OFF_QUEUE
        ArgumentCaptor<Map<String, String>> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventGenerator).getCloseRunEvent(
                eq(workflowAware),
                eq(mockStartRunEvent),
                eq(RUN_ID),
                eq(CONTENT),
                eq(COMPONENT_NAME),
                eq(true),
                tokensCaptor.capture());
        
        Map<String, String> tokens = tokensCaptor.getValue();
        assertEquals(QUEUE_URL, tokens.get(EventGenerator.DROP_OFF_QUEUE));
    }

    @Test
    public void testMultipleSequentialEvents_PublishesEachIndependently() {
        // Arrange
        when(eventGenerator.getStartRunEvent(any(WorkflowAware.class), anyString(), anyString(), anyString()))
                .thenReturn(mockStartRunEvent);

        // Act
        eventLogger.logStartRunEvent(workflowAware, "run1", CONTENT, COMPONENT_NAME);
        eventLogger.logStartRunEvent(workflowAware, "run2", CONTENT, COMPONENT_NAME);
        eventLogger.logStartRunEvent(workflowAware, "run3", CONTENT, COMPONENT_NAME);

        // Assert
        verify(eventPublisher, times(3)).publishEvent(anyList());
        verify(eventGenerator, times(3)).getStartRunEvent(any(WorkflowAware.class), anyString(), anyString(), anyString());
    }

    @Test
    public void testAllEventTypes_UseCorrectGeneratorMethods() {
        // Arrange
        when(eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME))
                .thenReturn(mockStartRunEvent);
        when(eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true))
                .thenReturn(mockStartWorkflowEvent);
        when(eventGenerator.getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true))
                .thenReturn(mockCloseWorkflowEvent);
        Map<String, String> tokens = Collections.emptyMap();
        when(eventGenerator.getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, tokens))
                .thenReturn(mockCloseRunEvent);

        // Act
        eventLogger.logStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME);
        eventLogger.logStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);
        eventLogger.logCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);
        eventLogger.logCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, tokens);

        // Assert
        verify(eventGenerator).getStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME);
        verify(eventGenerator).getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);
        verify(eventGenerator).getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);
        verify(eventGenerator).getCloseRunEvent(workflowAware, mockStartRunEvent, CONTENT, true, tokens);
        verify(eventPublisher, times(4)).publishEvent(anyList());
    }
}
