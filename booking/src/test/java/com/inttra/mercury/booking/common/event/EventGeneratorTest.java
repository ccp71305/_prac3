package com.inttra.mercury.booking.common.event;

import com.inttra.mercury.booking.util.MetaData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Map;

public class EventGeneratorTest {

    @Test
    public void getStartWorkflowEvent_createsEventWithCorrectAttributes() {
        WorkflowAware workflowAware = Mockito.mock(WorkflowAware.class);
        Mockito.when(workflowAware.getWorkflowId()).thenReturn("workflow123");
        Mockito.when(workflowAware.getParentWorkflowId()).thenReturn("parentWorkflow123");
        Mockito.when(workflowAware.getRootWorkflowId()).thenReturn("rootWorkflow123");

        EventGenerator eventGenerator = new EventGenerator();
        Event event = eventGenerator.getStartWorkflowEvent(workflowAware, "{\"workflowId\":\"workflow123\",\"type\":\"startRun\",\"status\":\"success\",\"component\":\"componentName\",\"tokens\":{\"pickupQueue\":\"queueUrl\"}}", "componentName", true);

        Assertions.assertEquals("workflow123", event.getWorkflowId());
        Assertions.assertEquals("parentWorkflow123", event.getParentWorkflowId());
        Assertions.assertEquals("rootWorkflow123", event.getRootWorkflowId());
        Assertions.assertEquals("startWorkflow", event.getType());
        Assertions.assertEquals("success", event.getStatus());
        Assertions.assertEquals("componentName", event.getComponent());
        Assertions.assertNotNull(event.getStartTimestamp());
    }

    @Test
    public void getCloseRunEvent_createsEventWithCorrectAttributes() {
        Event startRunEvent = Mockito.mock(Event.class);
        Mockito.when(startRunEvent.getComponent()).thenReturn("componentName");
        Mockito.when(startRunEvent.getRunId()).thenReturn("run123");
        Mockito.when(startRunEvent.getStartTimestamp()).thenReturn(LocalDateTime.now());

        MetaData metadata = Mockito.mock(MetaData.class);
        Map<String, String> tokens = Map.of("key", "value");

        EventGenerator eventGenerator = new EventGenerator();
        Event event = eventGenerator.getCloseRunEvent(startRunEvent, metadata, false, tokens);

        Assertions.assertEquals("componentName", event.getComponent());
        Assertions.assertEquals("run123", event.getRunId());
        Assertions.assertEquals("closeRun", event.getType());
        Assertions.assertEquals("failure", event.getStatus());
        Assertions.assertNotNull(event.getEndTimestamp());
        Assertions.assertEquals(tokens, event.getTokens());
    }

    @Test
    public void getStartRunEvent_createsEventWithQueueUrlInTokens() {
        WorkflowAware workflowAware = Mockito.mock(WorkflowAware.class);
        Mockito.when(workflowAware.getWorkflowId()).thenReturn("workflow123");
        Mockito.when(workflowAware.getParentWorkflowId()).thenReturn("parentWorkflow123");
        Mockito.when(workflowAware.getRootWorkflowId()).thenReturn("rootWorkflow123");

        EventGenerator eventGenerator = new EventGenerator();
        Event event = eventGenerator.getStartRunEvent(workflowAware, "run123", "{\"workflowId\":\"workflow123\",\"type\":\"startRun\",\"status\":\"success\",\"component\":\"componentName\",\"tokens\":{\"pickupQueue\":\"queueUrl\"}}", "componentName", "queueUrl");

        Assertions.assertEquals("workflow123", event.getWorkflowId());
        Assertions.assertEquals("startRun", event.getType());
        Assertions.assertEquals("queueUrl", event.getTokens().get("pickupQueue"));
    }

    @Test
    public void getCloseWorkflowEvent_createsEventWithCorrectStatus() {
        WorkflowAware workflowAware = Mockito.mock(WorkflowAware.class);
        Mockito.when(workflowAware.getWorkflowId()).thenReturn("workflow123");
        Mockito.when(workflowAware.getParentWorkflowId()).thenReturn("parentWorkflow123");
        Mockito.when(workflowAware.getRootWorkflowId()).thenReturn("rootWorkflow123");

        EventGenerator eventGenerator = new EventGenerator();
        Event event = eventGenerator.getCloseWorkflowEvent(workflowAware, "componentName", false);

        Assertions.assertEquals("workflow123", event.getWorkflowId());
        Assertions.assertEquals("closeWorkflow", event.getType());
        Assertions.assertEquals("failure", event.getStatus());
        Assertions.assertEquals("componentName", event.getComponent());
    }
}
