package com.inttra.mercury.booking.bridge.common.event;

import com.inttra.mercury.cloudsdk.notification.workflow.Event;
import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventGeneratorTest {

    private EventGenerator eventGenerator;

    @BeforeEach
    void setUp() {
        eventGenerator = new EventGenerator();
    }

    @Test
    void testGetStartWorkflowEvent() {
        MetaData metaData = Mockito.mock(MetaData.class);
        String runId = "runId";
        String content = "{\"key\":\"value\"}";
        String componentName = "component";
        String queueUrl = "queueUrl";

        Event event = eventGenerator.getStartWorkflowEvent(metaData, runId, content, componentName, queueUrl);

        assertNotNull(event);
        assertEquals(runId, event.getRunId());
        assertEquals(componentName, event.getComponent());
       
    }

    @Test
    void testGetCloseRunEventSuccessWithSubType() {
        MetaData metaData = Mockito.mock(MetaData.class);
        Mockito.when(metaData.toJsonString()).thenReturn("{\"meta\":\"data\"}");
        Mockito.when(metaData.getWorkflowId()).thenReturn("workflowId");
        Mockito.when(metaData.getParentWorkflowId()).thenReturn("parentWorkflowId");
        Mockito.when(metaData.getRootWorkflowId()).thenReturn("rootWorkflowId");

        Event.SubType subType = Mockito.mock(Event.SubType.class);
        Mockito.when(subType.getName()).thenReturn("subTypeName");

        String component = "component";
        String runId = "runId";
        LocalDateTime startTimestamp = LocalDateTime.now();
        boolean success = true;
        Map<String, String> tokens = new HashMap<>();
        tokens.put("key1", "value1");
        tokens.put(null, "value2"); // Should be ignored
        tokens.put("key2", null);   // Should be ignored

        Event event = eventGenerator.getCloseRunEvent(metaData, subType, component, runId, startTimestamp, success, tokens);

        assertNotNull(event);
        assertEquals(runId, event.getRunId());
        assertEquals(component, event.getComponent());
        
        assertTrue(event.getTokens().containsKey("key1"));
        assertFalse(event.getTokens().containsKey("key2"));
    }

    @Test
    void testGetCloseRunEventFailureWithoutSubType() {
        MetaData metaData = Mockito.mock(MetaData.class);
        Mockito.when(metaData.toJsonString()).thenReturn("{\"meta\":\"data\"}");
        Mockito.when(metaData.getWorkflowId()).thenReturn("workflowId");
        Mockito.when(metaData.getParentWorkflowId()).thenReturn("parentWorkflowId");
        Mockito.when(metaData.getRootWorkflowId()).thenReturn("rootWorkflowId");

        String component = "component";
        String runId = "runId";
        LocalDateTime startTimestamp = LocalDateTime.now();
        boolean success = false;
        Map<String, String> tokens = new HashMap<>();
        tokens.put("key1", "value1");

        Event event = eventGenerator.getCloseRunEvent(metaData, null, component, runId, startTimestamp, success, tokens);

        assertNotNull(event);
        assertNull(event.getSubType());
    }
}
