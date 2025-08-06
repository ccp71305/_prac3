package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MetadataTest {

    @Test
    public void testDefaultConstructor() {
        MetaData metaData = new MetaData();
        assertNull(metaData.getMessageId());
        assertNotNull(metaData.getProjections());
        assertTrue(metaData.getProjections().isEmpty());
    }

    @Test
    public void testAllArgsConstructor() {
        Map<String, String> projections = new HashMap<>();
        projections.put("key", "value");
        List<TransactionParty> notificationParties = Collections.emptyList();
        LocalDateTime timestamp = LocalDateTime.now();

        MetaData metaData = new MetaData(
                "messageId",
                "workflowId",
                "rootWorkflowId",
                "parentWorkflowId",
                "bucket",
                "fileName",
                "component",
                "exitStatus",
                timestamp,
                projections,
                notificationParties
        );

        assertEquals("messageId", metaData.getMessageId());
        assertEquals("workflowId", metaData.getWorkflowId());
        assertEquals(timestamp, metaData.getTimestamp());
        assertEquals(projections, metaData.getProjections());
    }

    @Test
    public void testBuilder() {
        MetaData metaData = MetaData.builder()
                .messageId("messageId")
                .workflowId("workflowId")
                .timestamp(LocalDateTime.now())
                .projection("key", "value")
                .build();

        assertEquals("messageId", metaData.getMessageId());
        assertEquals("workflowId", metaData.getWorkflowId());
        assertEquals("value", metaData.getProjections().get("key"));
    }

    @Test
    public void testGetTimestampAsString() {
        MetaData metaData = new MetaData();
        metaData.setTimestamp(LocalDateTime.of(2023, 10, 1, 12, 0));
        assertEquals("2023-10-01 12:00:00.00", metaData.getTimestampAsString());
    }

    @Test
    public void testToString() {
        MetaData metaData = MetaData.builder()
                .messageId("messageId")
                .workflowId("workflowId")
                .build();

        String result = metaData.toString();
        assertTrue(result.contains("messageId=messageId"));
        assertTrue(result.contains("workflowId=workflowId"));
    }

    @Test
    public void testSubWorkflowClone() {
        MetaData metaData = MetaData.builder()
                .messageId("messageId")
                .rootWorkflowId("rootWorkflowId")
                .bucket("bucket")
                .fileName("fileName")
                .build();

        MetaData clone = metaData.subWorkflowClone();

        assertEquals(metaData.getMessageId(), clone.getMessageId());
        assertEquals(metaData.getRootWorkflowId(), clone.getRootWorkflowId());
        assertEquals(metaData.getBucket(), clone.getBucket());
        assertEquals(metaData.getFileName(), clone.getFileName());
    }

    @Test
    public void testSettersAndGetters() {
        MetaData metaData = new MetaData();
        metaData.setMessageId("messageId");
        metaData.setWorkflowId("workflowId");

        assertEquals("messageId", metaData.getMessageId());
        assertEquals("workflowId", metaData.getWorkflowId());
    }
}