package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.WorkflowAware;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class EventGeneratorTest {

    @Mock
    private Clock clock;

    @Mock
    private WorkflowAware workflowAware;

    private EventGenerator eventGenerator;

    private static final String WORKFLOW_ID = "workflow-123";
    private static final String PARENT_WORKFLOW_ID = "parent-456";
    private static final String ROOT_WORKFLOW_ID = "root-789";
    private static final String COMPONENT_NAME = "TestComponent";
    private static final String RUN_ID = "run-abc";
    private static final String CONTENT = "{\"key\":\"value\"}";
    private static final String QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
    private static final Instant FIXED_INSTANT = Instant.parse("2025-12-08T10:00:00Z");
    private static final ZoneId ZONE_ID = ZoneId.systemDefault();
    private static final LocalDateTime FIXED_TIME = LocalDateTime.ofInstant(FIXED_INSTANT, ZONE_ID);

    @Before
    public void setUp() {
        when(clock.instant()).thenReturn(FIXED_INSTANT);
        when(clock.getZone()).thenReturn(ZONE_ID);
        
        when(workflowAware.getWorkflowId()).thenReturn(WORKFLOW_ID);
        when(workflowAware.getParentWorkflowId()).thenReturn(PARENT_WORKFLOW_ID);
        when(workflowAware.getRootWorkflowId()).thenReturn(ROOT_WORKFLOW_ID);

        eventGenerator = new EventGenerator(clock);
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        EventGenerator generator = new EventGenerator(clock);

        // Assert
        assertNotNull(generator);
    }

    // ===== getStartWorkflowEvent Tests =====

    @Test
    public void testGetStartWorkflowEvent_Success() {
        // Act
        Event result = eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);

        // Assert
        assertNotNull(result);
        assertEquals(WORKFLOW_ID, result.getWorkflowId());
        assertEquals(PARENT_WORKFLOW_ID, result.getParentWorkflowId());
        assertEquals(ROOT_WORKFLOW_ID, result.getRootWorkflowId());
        assertEquals("system", result.getCategory());
        assertEquals(COMPONENT_NAME, result.getComponent());
        assertEquals(EventGenerator.START_WORKLOW, result.getType());
        assertEquals(FIXED_TIME, result.getStartTimestamp());
        assertEquals("success", result.getStatus());
        assertNotNull(result.getEventContent());
        assertEquals("value", result.getEventContent().get("key"));
        assertNotNull(result.getEventId());
        assertNotNull(result.getTimestamp());
    }

    @Test
    public void testGetStartWorkflowEvent_Failure() {
        // Act
        Event result = eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, false);

        // Assert
        assertNotNull(result);
        assertEquals("failure", result.getStatus());
        assertEquals(EventGenerator.START_WORKLOW, result.getType());
        assertEquals(COMPONENT_NAME, result.getComponent());
    }

    @Test
    public void testGetStartWorkflowEvent_WithNullContent() {
        // Act
        Event result = eventGenerator.getStartWorkflowEvent(workflowAware, null, COMPONENT_NAME, true);

        // Assert
        assertNotNull(result);
        assertNull(result.getEventContent());
    }

    @Test
    public void testGetStartWorkflowEvent_WithEmptyContent() {
        // Act
        Event result = eventGenerator.getStartWorkflowEvent(workflowAware, "{}", COMPONENT_NAME, true);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getEventContent());
        assertTrue(result.getEventContent().isEmpty());
    }

    // ===== getCloseWorkflowEvent Tests =====

    @Test
    public void testGetCloseWorkflowEvent_Success() {
        // Act
        Event result = eventGenerator.getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);

        // Assert
        assertNotNull(result);
        assertEquals(WORKFLOW_ID, result.getWorkflowId());
        assertEquals(PARENT_WORKFLOW_ID, result.getParentWorkflowId());
        assertEquals(ROOT_WORKFLOW_ID, result.getRootWorkflowId());
        assertEquals("system", result.getCategory());
        assertEquals(COMPONENT_NAME, result.getComponent());
        assertEquals(EventGenerator.CLOSE_WORKLOW, result.getType());
        assertEquals(FIXED_TIME, result.getStartTimestamp());
        assertEquals("success", result.getStatus());
        assertNotNull(result.getEventId());
    }

    @Test
    public void testGetCloseWorkflowEvent_Failure() {
        // Act
        Event result = eventGenerator.getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, false);

        // Assert
        assertNotNull(result);
        assertEquals("failure", result.getStatus());
        assertEquals(EventGenerator.CLOSE_WORKLOW, result.getType());
    }

    // ===== getStartRunEvent Tests (with queue) =====

    @Test
    public void testGetStartRunEvent_WithQueue_Success() {
        // Act
        Event result = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(WORKFLOW_ID, result.getWorkflowId());
        assertEquals(PARENT_WORKFLOW_ID, result.getParentWorkflowId());
        assertEquals(ROOT_WORKFLOW_ID, result.getRootWorkflowId());
        assertEquals("system", result.getCategory());
        assertEquals(COMPONENT_NAME, result.getComponent());
        assertEquals(COMPONENT_NAME + "Run", result.getRunTag());
        assertEquals(EventGenerator.START_RUN, result.getType());
        assertEquals(RUN_ID, result.getRunId());
        assertEquals(FIXED_TIME, result.getStartTimestamp());
        assertNotNull(result.getEventContent());
        assertEquals("value", result.getEventContent().get("key"));
        assertNotNull(result.getTokens());
        assertEquals(QUEUE_URL, result.getTokens().get("pickupQueue"));
        assertNotNull(result.getEventId());
    }

    @Test
    public void testGetStartRunEvent_WithQueue_NullContent() {
        // Act
        Event result = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, null, QUEUE_URL, COMPONENT_NAME);

        // Assert
        assertNotNull(result);
        assertNull(result.getEventContent());
        assertEquals(QUEUE_URL, result.getTokens().get("pickupQueue"));
    }

    // ===== getStartRunEvent Tests (without queue) =====

    @Test
    public void testGetStartRunEvent_WithoutQueue_Success() {
        // Act
        Event result = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(WORKFLOW_ID, result.getWorkflowId());
        assertEquals(PARENT_WORKFLOW_ID, result.getParentWorkflowId());
        assertEquals(ROOT_WORKFLOW_ID, result.getRootWorkflowId());
        assertEquals("system", result.getCategory());
        assertEquals(COMPONENT_NAME, result.getComponent());
        assertEquals(COMPONENT_NAME + "Run", result.getRunTag());
        assertEquals(EventGenerator.START_RUN, result.getType());
        assertEquals(RUN_ID, result.getRunId());
        assertEquals(FIXED_TIME, result.getStartTimestamp());
        assertNotNull(result.getEventContent());
        assertEquals("value", result.getEventContent().get("key"));
        assertNull(result.getTokens());
        assertNotNull(result.getEventId());
    }

    @Test
    public void testGetStartRunEvent_WithoutQueue_EmptyRunId() {
        // Act
        Event result = eventGenerator.getStartRunEvent(workflowAware, "", CONTENT, COMPONENT_NAME);

        // Assert
        assertNotNull(result);
        assertEquals("", result.getRunId());
    }

    // ===== getCloseRunEvent Tests (with runId parameter) =====

    @Test
    public void testGetCloseRunEvent_WithRunId_Success_EmptyTokens() {
        // Arrange
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        Map<String, String> tokens = Collections.emptyMap();

        // Act
        Event result = eventGenerator.getCloseRunEvent(workflowAware, startEvent, RUN_ID, CONTENT, COMPONENT_NAME, true, tokens);

        // Assert
        assertNotNull(result);
        assertEquals(WORKFLOW_ID, result.getWorkflowId());
        assertEquals(PARENT_WORKFLOW_ID, result.getParentWorkflowId());
        assertEquals(ROOT_WORKFLOW_ID, result.getRootWorkflowId());
        assertEquals("system", result.getCategory());
        assertEquals(COMPONENT_NAME, result.getComponent());
        assertEquals(COMPONENT_NAME + "Run", result.getRunTag());
        assertEquals(RUN_ID, result.getRunId());
        assertEquals(EventGenerator.CLOSE_RUN, result.getType());
        assertEquals("success", result.getStatus());
        assertEquals(startEvent.getStartTimestamp(), result.getStartTimestamp());
        assertEquals(FIXED_TIME, result.getEndTimestamp());
        assertNotNull(result.getEventContent());
        assertTrue(result.getTokens().isEmpty());
    }

    @Test
    public void testGetCloseRunEvent_WithRunId_Failure_WithTokens() {
        // Arrange
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        Map<String, String> tokens = new HashMap<>();
        tokens.put(EventGenerator.DROP_OFF_QUEUE, "drop-off-queue-url");
        tokens.put(EventGenerator.NEXT_RETRY_TIME, "2025-12-08T10:30:00Z");

        // Act
        Event result = eventGenerator.getCloseRunEvent(workflowAware, startEvent, RUN_ID, CONTENT, COMPONENT_NAME, false, tokens);

        // Assert
        assertNotNull(result);
        assertEquals("failure", result.getStatus());
        assertEquals(EventGenerator.CLOSE_RUN, result.getType());
        assertNotNull(result.getTokens());
        assertEquals("drop-off-queue-url", result.getTokens().get(EventGenerator.DROP_OFF_QUEUE));
        assertEquals("2025-12-08T10:30:00Z", result.getTokens().get(EventGenerator.NEXT_RETRY_TIME));
    }

    @Test
    public void testGetCloseRunEvent_WithRunId_FiltersNullTokenKeys() {
        // Arrange
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        Map<String, String> tokens = new HashMap<>();
        tokens.put("validKey", "validValue");
        tokens.put(null, "shouldBeFiltered");

        // Act
        Event result = eventGenerator.getCloseRunEvent(workflowAware, startEvent, RUN_ID, CONTENT, COMPONENT_NAME, true, tokens);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTokens());
        assertEquals(1, result.getTokens().size());
        assertEquals("validValue", result.getTokens().get("validKey"));
        assertFalse(result.getTokens().containsKey(null));
    }

    @Test
    public void testGetCloseRunEvent_WithRunId_FiltersNullTokenValues() {
        // Arrange
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        Map<String, String> tokens = new HashMap<>();
        tokens.put("validKey", "validValue");
        tokens.put("nullValueKey", null);

        // Act
        Event result = eventGenerator.getCloseRunEvent(workflowAware, startEvent, RUN_ID, CONTENT, COMPONENT_NAME, true, tokens);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTokens());
        assertEquals(1, result.getTokens().size());
        assertEquals("validValue", result.getTokens().get("validKey"));
        assertFalse(result.getTokens().containsKey("nullValueKey"));
    }

    @Test
    public void testGetCloseRunEvent_WithRunId_FiltersBothNullKeyAndValue() {
        // Arrange
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        Map<String, String> tokens = new HashMap<>();
        tokens.put("validKey", "validValue");
        tokens.put(null, null);
        tokens.put("nullValueKey", null);
        tokens.put(null, "nullKey");

        // Act
        Event result = eventGenerator.getCloseRunEvent(workflowAware, startEvent, RUN_ID, CONTENT, COMPONENT_NAME, true, tokens);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTokens());
        assertEquals(1, result.getTokens().size());
        assertEquals("validValue", result.getTokens().get("validKey"));
    }

    // ===== getCloseRunEvent Tests (without runId parameter) =====

    @Test
    public void testGetCloseRunEvent_WithoutRunId_Success() {
        // Arrange
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        Map<String, String> tokens = new HashMap<>();
        tokens.put("token1", "value1");

        // Act
        Event result = eventGenerator.getCloseRunEvent(workflowAware, startEvent, CONTENT, true, tokens);

        // Assert
        assertNotNull(result);
        assertEquals(WORKFLOW_ID, result.getWorkflowId());
        assertEquals(PARENT_WORKFLOW_ID, result.getParentWorkflowId());
        assertEquals(ROOT_WORKFLOW_ID, result.getRootWorkflowId());
        assertEquals("system", result.getCategory());
        assertEquals(COMPONENT_NAME, result.getComponent());
        assertEquals(COMPONENT_NAME + "Run", result.getRunTag());
        assertEquals(RUN_ID, result.getRunId());
        assertEquals(EventGenerator.CLOSE_RUN, result.getType());
        assertEquals("success", result.getStatus());
        assertEquals(startEvent.getStartTimestamp(), result.getStartTimestamp());
        assertEquals(FIXED_TIME, result.getEndTimestamp());
        assertNotNull(result.getEventContent());
        assertEquals("value1", result.getTokens().get("token1"));
    }

    @Test
    public void testGetCloseRunEvent_WithoutRunId_Failure() {
        // Arrange
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        Map<String, String> tokens = Collections.emptyMap();

        // Act
        Event result = eventGenerator.getCloseRunEvent(workflowAware, startEvent, CONTENT, false, tokens);

        // Assert
        assertNotNull(result);
        assertEquals("failure", result.getStatus());
        assertEquals(EventGenerator.CLOSE_RUN, result.getType());
        assertEquals(RUN_ID, result.getRunId());
        assertEquals(COMPONENT_NAME, result.getComponent());
    }

    @Test
    public void testGetCloseRunEvent_WithoutRunId_UsesStartEventProperties() {
        // Arrange
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        Map<String, String> tokens = Collections.emptyMap();

        // Act
        Event result = eventGenerator.getCloseRunEvent(workflowAware, startEvent, CONTENT, true, tokens);

        // Assert
        assertNotNull(result);
        assertEquals(startEvent.getComponent(), result.getComponent());
        assertEquals(startEvent.getRunId(), result.getRunId());
        assertEquals(startEvent.getComponent() + "Run", result.getRunTag());
        assertEquals(startEvent.getStartTimestamp(), result.getStartTimestamp());
    }

    @Test
    public void testGetCloseRunEvent_WithoutRunId_FiltersNullTokens() {
        // Arrange
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        Map<String, String> tokens = new HashMap<>();
        tokens.put("valid", "value");
        tokens.put(null, "nullKey");
        tokens.put("nullValue", null);

        // Act
        Event result = eventGenerator.getCloseRunEvent(workflowAware, startEvent, CONTENT, true, tokens);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTokens());
        assertEquals(1, result.getTokens().size());
        assertEquals("value", result.getTokens().get("valid"));
    }

    // ===== Integration Tests =====

    @Test
    public void testCompleteWorkflow_StartAndClose() {
        // Act
        Event startEvent = eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);
        Event closeEvent = eventGenerator.getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);

        // Assert
        assertNotNull(startEvent);
        assertNotNull(closeEvent);
        assertEquals(startEvent.getWorkflowId(), closeEvent.getWorkflowId());
        assertEquals(startEvent.getComponent(), closeEvent.getComponent());
        assertEquals(EventGenerator.START_WORKLOW, startEvent.getType());
        assertEquals(EventGenerator.CLOSE_WORKLOW, closeEvent.getType());
    }

    @Test
    public void testCompleteRun_StartAndClose() {
        // Arrange
        Map<String, String> tokens = new HashMap<>();
        tokens.put(EventGenerator.DROP_OFF_QUEUE, "drop-off-url");

        // Act
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, QUEUE_URL, COMPONENT_NAME);
        Event closeEvent = eventGenerator.getCloseRunEvent(workflowAware, startEvent, RUN_ID, CONTENT, COMPONENT_NAME, true, tokens);

        // Assert
        assertNotNull(startEvent);
        assertNotNull(closeEvent);
        assertEquals(startEvent.getWorkflowId(), closeEvent.getWorkflowId());
        assertEquals(startEvent.getRunId(), closeEvent.getRunId());
        assertEquals(startEvent.getComponent(), closeEvent.getComponent());
        assertEquals(startEvent.getStartTimestamp(), closeEvent.getStartTimestamp());
        assertNotNull(closeEvent.getEndTimestamp());
        assertEquals(EventGenerator.START_RUN, startEvent.getType());
        assertEquals(EventGenerator.CLOSE_RUN, closeEvent.getType());
    }

    @Test
    public void testMultipleEventsWithSameClock_UseSameTimestamp() {
        // Act
        Event event1 = eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);
        Event event2 = eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);

        // Assert
        assertNotNull(event1);
        assertNotNull(event2);
        assertEquals(event1.getTimestamp(), event2.getTimestamp());
        assertEquals(event1.getStartTimestamp(), event2.getStartTimestamp());
        assertNotEquals(event1.getEventId(), event2.getEventId()); // Event IDs should be unique
    }

    @Test
    public void testEventWithComplexJsonContent() {
        // Arrange
        String complexContent = "{\"nested\":{\"key1\":\"value1\"},\"array\":[1,2,3],\"number\":42}";

        // Act
        Event result = eventGenerator.getStartWorkflowEvent(workflowAware, complexContent, COMPONENT_NAME, true);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getEventContent());
        assertTrue(result.getEventContent().containsKey("nested"));
        assertTrue(result.getEventContent().containsKey("array"));
        assertTrue(result.getEventContent().containsKey("number"));
    }

    // ===== Edge Case Tests =====

    @Test
    public void testGetStartRunEvent_WithSpecialCharactersInComponentName() {
        // Arrange
        String specialComponent = "Test-Component_123";

        // Act
        Event result = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, specialComponent);

        // Assert
        assertNotNull(result);
        assertEquals(specialComponent, result.getComponent());
        assertEquals(specialComponent + "Run", result.getRunTag());
    }

    @Test
    public void testGetCloseRunEvent_WithEmptyTokensMap() {
        // Arrange
        Event startEvent = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);
        Map<String, String> emptyTokens = new HashMap<>();

        // Act
        Event result = eventGenerator.getCloseRunEvent(workflowAware, startEvent, RUN_ID, CONTENT, COMPONENT_NAME, true, emptyTokens);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTokens());
        assertTrue(result.getTokens().isEmpty());
    }

    @Test
    public void testClockIsCalledForEachEvent() {
        // Arrange
        reset(clock);
        when(clock.instant()).thenReturn(FIXED_INSTANT);
        when(clock.getZone()).thenReturn(ZONE_ID);

        // Act
        eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);
        eventGenerator.getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);
        eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);

        // Assert - Clock should be called multiple times (at least once per event for timestamp and startTimestamp)
        verify(clock, atLeast(3)).instant();
    }

    @Test
    public void testWorkflowAwarePropertiesAreCopiedToAllEvents() {
        // Act
        Event startWorkflow = eventGenerator.getStartWorkflowEvent(workflowAware, CONTENT, COMPONENT_NAME, true);
        Event closeWorkflow = eventGenerator.getCloseWorkflowEvent(workflowAware, COMPONENT_NAME, true);
        Event startRun = eventGenerator.getStartRunEvent(workflowAware, RUN_ID, CONTENT, COMPONENT_NAME);

        // Assert
        Event[] events = {startWorkflow, closeWorkflow, startRun};
        for (Event event : events) {
            assertEquals(WORKFLOW_ID, event.getWorkflowId());
            assertEquals(PARENT_WORKFLOW_ID, event.getParentWorkflowId());
            assertEquals(ROOT_WORKFLOW_ID, event.getRootWorkflowId());
        }
    }
}
