package com.inttra.mercury.common.appianway;

import com.inttra.mercury.common.support.Json;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MetaDataTest {

    @Test
    void testAllArgsConstructorAndGettersSetters() {
        LocalDateTime now = LocalDateTime.now();
        Map<String, String> projections = new HashMap<>();
        projections.put("key", "value");

        MetaData metaData = new MetaData(
                "msgId", "wfId", "rootWfId", "parentWfId",
                "bucket", "file.txt", "component", MetaData.EXIT_STATUS_SUCCESS,
                now, projections
        );

        assertEquals("msgId", metaData.getMessageId());
        assertEquals("wfId", metaData.getWorkflowId());
        assertEquals("rootWfId", metaData.getRootWorkflowId());
        assertEquals("parentWfId", metaData.getParentWorkflowId());
        assertEquals("bucket", metaData.getBucket());
        assertEquals("file.txt", metaData.getFileName());
        assertEquals("component", metaData.getComponent());
        assertEquals(MetaData.EXIT_STATUS_SUCCESS, metaData.getExitStatus());
        assertEquals(now, metaData.getTimestamp());
        assertEquals(projections, metaData.getProjections());

        metaData.setExitStatus(MetaData.EXIT_STATUS_FAILURE);
        assertEquals(MetaData.EXIT_STATUS_FAILURE, metaData.getExitStatus());
    }

    @Test
    void testNoArgsConstructorAndSetters() {
        MetaData metaData = new MetaData();
        metaData.setMessageId("id");
        metaData.setWorkflowId("wf");
        metaData.setRootWorkflowId("root");
        metaData.setParentWorkflowId("parent");
        metaData.setBucket("b");
        metaData.setFileName("f");
        metaData.setComponent("c");
        metaData.setExitStatus(MetaData.EXIT_STATUS_SCHEDULED_FOR_RETRY);
        LocalDateTime now = LocalDateTime.now();
        metaData.setTimestamp(now);
        metaData.getProjections().put("a", "b");

        assertEquals("id", metaData.getMessageId());
        assertEquals("wf", metaData.getWorkflowId());
        assertEquals("root", metaData.getRootWorkflowId());
        assertEquals("parent", metaData.getParentWorkflowId());
        assertEquals("b", metaData.getBucket());
        assertEquals("f", metaData.getFileName());
        assertEquals("c", metaData.getComponent());
        assertEquals(MetaData.EXIT_STATUS_SCHEDULED_FOR_RETRY, metaData.getExitStatus());
        assertEquals(now, metaData.getTimestamp());
        assertEquals("b", metaData.getProjections().get("a"));
    }

    @Test
    void testBuilderAndSingularProjections() {
        MetaData metaData = MetaData.builder()
                .messageId("mid")
                .workflowId("wid")
                .rootWorkflowId("rwid")
                .parentWorkflowId("pwid")
                .bucket("bkt")
                .fileName("fn")
                .component("comp")
                .exitStatus("status")
                .timestamp(LocalDateTime.of(2023, 1, 2, 3, 4, 5))
                .projection("k1", "v1")
                .projection("k2", "v2")
                .build();

        assertEquals("mid", metaData.getMessageId());
        assertEquals("wid", metaData.getWorkflowId());
        assertEquals("rwid", metaData.getRootWorkflowId());
        assertEquals("pwid", metaData.getParentWorkflowId());
        assertEquals("bkt", metaData.getBucket());
        assertEquals("fn", metaData.getFileName());
        assertEquals("comp", metaData.getComponent());
        assertEquals("status", metaData.getExitStatus());
        assertEquals(LocalDateTime.of(2023, 1, 2, 3, 4, 5), metaData.getTimestamp());
        assertEquals("v1", metaData.getProjections().get("k1"));
        assertEquals("v2", metaData.getProjections().get("k2"));
    }

    @Test
    void testGetTimestampAsString() {
        LocalDateTime now = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        MetaData metaData = MetaData.builder().timestamp(now).build();
        String expected = Json.DATE_FORMATTER.format(now);
        assertEquals(expected, metaData.getTimestampAsString());
    }

    @Test
    void testToString() {
        MetaData metaData = MetaData.builder()
                .messageId("m")
                .workflowId("w")
                .rootWorkflowId("r")
                .parentWorkflowId("p")
                .bucket("b")
                .fileName("f")
                .component("c")
                .exitStatus("e")
                .timestamp(LocalDateTime.of(2020, 1, 1, 0, 0))
                .projection("x", "y")
                .build();

        String str = metaData.toString();
        assertTrue(str.contains("messageId=m"));
        assertTrue(str.contains("workflowId=w"));
        assertTrue(str.contains("rootWorkflowId=r"));
        assertTrue(str.contains("parentWorkflowId=p"));
        assertTrue(str.contains("bucket=b"));
        assertTrue(str.contains("fileName=f"));
        assertTrue(str.contains("component=c"));
        assertTrue(str.contains("exitStatus=e"));
        assertTrue(str.contains("timestamp=2020-01-01T00:00"));
        assertTrue(str.contains("projections={x=y}"));
    }
}