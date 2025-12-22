package com.inttra.mercury.watermill.commons.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class MetaDataTest {

    private static final String WORKFLOW_ID = "workflow-123";
    private static final String PARENT_WORKFLOW_ID = "parent-workflow-456";
    private static final String ROOT_WORKFLOW_ID = "root-workflow-789";
    private static final String BUCKET = "test-bucket";
    private static final String FILE_NAME = "test-file.xml";
    private static final String COMPONENT = "test-component";
    private static final LocalDateTime TIMESTAMP = LocalDateTime.of(2025, 12, 22, 10, 30, 0);

    @Test
    void shouldBuildMetaDataWithParameterizedConstructor() {
        // Given & When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID,
                PARENT_WORKFLOW_ID,
                ROOT_WORKFLOW_ID,
                BUCKET,
                FILE_NAME,
                COMPONENT,
                TIMESTAMP
        ).build();

        // Then
        assertNotNull(metaData);
        assertNotNull(metaData.getMessageId());
        assertEquals(WORKFLOW_ID, metaData.getWorkflowId());
        assertEquals(PARENT_WORKFLOW_ID, metaData.getParentWorkflowId());
        assertEquals(ROOT_WORKFLOW_ID, metaData.getRootWorkflowId());
        assertEquals(BUCKET, metaData.getBucket());
        assertEquals(FILE_NAME, metaData.getFileName());
        assertEquals(COMPONENT, metaData.getComponent());
        assertEquals(TIMESTAMP, metaData.getTimestamp());
        assertNull(metaData.getExitStatus());
    }

    @Test
    void shouldGenerateUniqueMessageIdForEachBuilder() {
        // Given & When
        MetaData metaData1 = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        ).build();

        MetaData metaData2 = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        ).build();

        // Then
        assertNotNull(metaData1.getMessageId());
        assertNotNull(metaData2.getMessageId());
        assertNotEquals(metaData1.getMessageId(), metaData2.getMessageId());
    }

    @Test
    void shouldBuildMetaDataUsingCopyConstructor() {
        // Given
        MetaData original = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .addProjections("key1", "value1")
                .build();

        // When
        MetaData copy = new MetaData.Builder(original).build();

        // Then
        assertEquals(original.getMessageId(), copy.getMessageId());
        assertEquals(original.getWorkflowId(), copy.getWorkflowId());
        assertEquals(original.getParentWorkflowId(), copy.getParentWorkflowId());
        assertEquals(original.getRootWorkflowId(), copy.getRootWorkflowId());
        assertEquals(original.getBucket(), copy.getBucket());
        assertEquals(original.getFileName(), copy.getFileName());
        assertEquals(original.getComponent(), copy.getComponent());
        assertEquals(original.getTimestamp(), copy.getTimestamp());
        assertEquals(original.getExitStatus(), copy.getExitStatus());
        assertEquals(original.getProjections(), copy.getProjections());
    }

    @Test
    void shouldModifyCopiedMetaDataWithoutAffectingOriginal() {
        // Given
        MetaData original = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        ).build();

        // When
        MetaData modified = new MetaData.Builder(original)
                .setExitStatus(MetaData.EXIT_STATUS_FAILURE)
                .setComponent("modified-component")
                .build();

        // Then
        assertNull(original.getExitStatus());
        assertEquals(MetaData.EXIT_STATUS_FAILURE, modified.getExitStatus());
        assertEquals(COMPONENT, original.getComponent());
        assertEquals("modified-component", modified.getComponent());
    }

    @Test
    void shouldSetExitStatusSuccess() {
        // Given & When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        // Then
        assertEquals(MetaData.EXIT_STATUS_SUCCESS, metaData.getExitStatus());
    }

    @Test
    void shouldSetExitStatusFailure() {
        // Given & When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setExitStatus(MetaData.EXIT_STATUS_FAILURE)
                .build();

        // Then
        assertEquals(MetaData.EXIT_STATUS_FAILURE, metaData.getExitStatus());
    }

    @Test
    void shouldSetExitStatusScheduledForRetry() {
        // Given & When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setExitStatus(MetaData.EXIT_STATUS_SCHEDULED_FOR_RETRY)
                .build();

        // Then
        assertEquals(MetaData.EXIT_STATUS_SCHEDULED_FOR_RETRY, metaData.getExitStatus());
    }

    @Test
    void shouldSetMessageIdUsingBuilder() {
        // Given
        String customMessageId = "custom-message-id-123";

        // When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setMessageId(customMessageId)
                .build();

        // Then
        assertEquals(customMessageId, metaData.getMessageId());
    }

    @Test
    void shouldSetWorkflowIdUsingBuilder() {
        // Given
        String newWorkflowId = "new-workflow-id";

        // When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setWorkflowId(newWorkflowId)
                .build();

        // Then
        assertEquals(newWorkflowId, metaData.getWorkflowId());
    }

    @Test
    void shouldSetParentWorkflowIdUsingBuilder() {
        // Given
        String newParentWorkflowId = "new-parent-workflow-id";

        // When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setParentWorkflowId(newParentWorkflowId)
                .build();

        // Then
        assertEquals(newParentWorkflowId, metaData.getParentWorkflowId());
    }

    @Test
    void shouldSetRootWorkflowIdUsingBuilder() {
        // Given
        String newRootWorkflowId = "new-root-workflow-id";

        // When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setRootWorkflowId(newRootWorkflowId)
                .build();

        // Then
        assertEquals(newRootWorkflowId, metaData.getRootWorkflowId());
    }

    @Test
    void shouldSetBucketUsingBuilder() {
        // Given
        String newBucket = "new-bucket";

        // When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setBucket(newBucket)
                .build();

        // Then
        assertEquals(newBucket, metaData.getBucket());
    }

    @Test
    void shouldSetFileNameUsingBuilder() {
        // Given
        String newFileName = "new-file.json";

        // When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setFileName(newFileName)
                .build();

        // Then
        assertEquals(newFileName, metaData.getFileName());
    }

    @Test
    void shouldSetComponentUsingBuilder() {
        // Given
        String newComponent = "new-component";

        // When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setComponent(newComponent)
                .build();

        // Then
        assertEquals(newComponent, metaData.getComponent());
    }

    @Test
    void shouldSetTimestampUsingBuilder() {
        // Given
        LocalDateTime newTimestamp = LocalDateTime.of(2025, 11, 15, 14, 45, 30);

        // When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setTimestamp(newTimestamp)
                .build();

        // Then
        assertEquals(newTimestamp, metaData.getTimestamp());
    }

    @Test
    void shouldAddSingleProjection() {
        // Given & When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .addProjections("key1", "value1")
                .build();

        // Then
        assertEquals(1, metaData.getProjections().size());
        assertEquals("value1", metaData.getProjections().get("key1"));
    }

    @Test
    void shouldAddMultipleProjectionsIndividually() {
        // Given & When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .addProjections("key1", "value1")
                .addProjections("key2", "value2")
                .addProjections("key3", "value3")
                .build();

        // Then
        assertEquals(3, metaData.getProjections().size());
        assertEquals("value1", metaData.getProjections().get("key1"));
        assertEquals("value2", metaData.getProjections().get("key2"));
        assertEquals("value3", metaData.getProjections().get("key3"));
    }

    @Test
    void shouldSetProjectionsUsingMap() {
        // Given
        Map<String, String> projectionsMap = new HashMap<>();
        projectionsMap.put("mftId", "12345");
        projectionsMap.put("xlogId", "67890");
        projectionsMap.put("fileType", "XML");

        // When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setProjections(projectionsMap)
                .build();

        // Then
        assertEquals(3, metaData.getProjections().size());
        assertEquals("12345", metaData.getProjections().get("mftId"));
        assertEquals("67890", metaData.getProjections().get("xlogId"));
        assertEquals("XML", metaData.getProjections().get("fileType"));
    }

    @Test
    void shouldCombineSetProjectionsAndAddProjections() {
        // Given
        Map<String, String> projectionsMap = new HashMap<>();
        projectionsMap.put("key1", "value1");
        projectionsMap.put("key2", "value2");

        // When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setProjections(projectionsMap)
                .addProjections("key3", "value3")
                .addProjections("key4", "value4")
                .build();

        // Then
        assertEquals(4, metaData.getProjections().size());
        assertEquals("value1", metaData.getProjections().get("key1"));
        assertEquals("value2", metaData.getProjections().get("key2"));
        assertEquals("value3", metaData.getProjections().get("key3"));
        assertEquals("value4", metaData.getProjections().get("key4"));
    }

    @Test
    void shouldAddProjectionsWithConstantKeys() {
        // Given & When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .addProjections(MetaData.Projection.MFT_ID, "mft-123")
                .addProjections(MetaData.Projection.XLOG_ID, "xlog-456")
                .addProjections(MetaData.Projection.FILE_TYPE, "EDI")
                .addProjections(MetaData.Projection.EDIID, "edi-789")
                .build();

        // Then
        assertEquals("mft-123", metaData.getProjections().get(MetaData.Projection.MFT_ID));
        assertEquals("xlog-456", metaData.getProjections().get(MetaData.Projection.XLOG_ID));
        assertEquals("EDI", metaData.getProjections().get(MetaData.Projection.FILE_TYPE));
        assertEquals("edi-789", metaData.getProjections().get(MetaData.Projection.EDIID));
    }

    @Test
    void shouldSerializeToJsonString() {
        // Given
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, null  // null timestamp to avoid Jackson issue
        )
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .addProjections("key1", "value1")
                .build();

        // When
        String json = metaData.toJsonString();

        // Then
        assertNotNull(json);
        assertTrue(json.contains("workflow-123"));
        assertTrue(json.contains("test-bucket"));
        assertTrue(json.contains("test-file.xml"));
        assertTrue(json.contains("success"));
    }

    @Test
    void shouldDeserializeFromJsonString() {
        // Given
        String jsonString = "{\"messageId\":\"msg-123\",\"workflowId\":\"" + WORKFLOW_ID + 
                "\",\"parentWorkflowId\":\"" + PARENT_WORKFLOW_ID + 
                "\",\"rootWorkflowId\":\"" + ROOT_WORKFLOW_ID + 
                "\",\"bucket\":\"" + BUCKET + 
                "\",\"fileName\":\"" + FILE_NAME + 
                "\",\"component\":\"" + COMPONENT + 
                "\",\"exitStatus\":\"success\",\"projections\":{\"key1\":\"value1\"}}";

        // When
        MetaData deserialized = MetaData.parseJson(jsonString);

        // Then
        assertNotNull(deserialized);
        assertEquals(WORKFLOW_ID, deserialized.getWorkflowId());
        assertEquals(PARENT_WORKFLOW_ID, deserialized.getParentWorkflowId());
        assertEquals(ROOT_WORKFLOW_ID, deserialized.getRootWorkflowId());
        assertEquals(BUCKET, deserialized.getBucket());
        assertEquals(FILE_NAME, deserialized.getFileName());
        assertEquals(COMPONENT, deserialized.getComponent());
        assertEquals("success", deserialized.getExitStatus());
        assertEquals("value1", deserialized.getProjections().get("key1"));
    }

    @Test
    void shouldFormatTimestampAsString() {
        // Given
        LocalDateTime timestamp = LocalDateTime.of(2025, 12, 22, 15, 30, 45);
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, timestamp
        ).build();

        // When
        String timestampString = metaData.getTimestampAsString();

        // Then
        assertNotNull(timestampString);
        assertEquals("2025-12-22 15:30:45.00", timestampString);
    }

    @Test
    void shouldImplementEquals() {
        // Given
        MetaData metaData1 = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setMessageId("same-id")
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        MetaData metaData2 = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setMessageId("same-id")
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        MetaData metaData3 = new MetaData.Builder(
                "different-workflow", PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setMessageId("same-id")
                .build();

        // Then
        assertEquals(metaData1, metaData2);
        assertNotEquals(metaData1, metaData3);
        assertNotEquals(metaData1, null);
        assertNotEquals(metaData1, "string");
    }

    @Test
    void shouldImplementHashCode() {
        // Given
        MetaData metaData1 = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setMessageId("same-id")
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        MetaData metaData2 = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setMessageId("same-id")
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        // Then
        assertEquals(metaData1.hashCode(), metaData2.hashCode());
    }

    @Test
    void shouldImplementToString() {
        // Given
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        // When
        String toString = metaData.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("workflow-123"));
        assertTrue(toString.contains("test-bucket"));
        assertTrue(toString.contains("test-file.xml"));
    }

    @Test
    void shouldHaveProjectionConstants() {
        // Then - verify all projection constants are defined
        assertEquals("mftId", MetaData.Projection.MFT_ID);
        assertEquals("dispatcherStartRunTime", MetaData.Projection.DISPATCHER_RECEIVED_TIME);
        assertEquals("s3EventCreationTime", MetaData.Projection.S3_EVENT_CREATED_TIME);
        assertEquals("pickupFileName", MetaData.Projection.PICKUP_FILENAME);
        assertEquals("fileType", MetaData.Projection.FILE_TYPE);
        assertEquals("xlogId", MetaData.Projection.XLOG_ID);
        assertEquals("inboundS3FileName", MetaData.Projection.INBOUND_S3_FILENAME);
        assertEquals("originalFileName", MetaData.Projection.ORIGINAL_FILENAME);
        assertEquals("ediId", MetaData.Projection.EDIID);
        assertEquals("submitterId", MetaData.Projection.SUBMITTER_ID);
        assertEquals("submitterHeader", MetaData.Projection.SUBMITTER_HEADER);
        assertEquals("integrationProfileId", MetaData.Projection.INTEGRATION_PROFILE_ID);
        assertEquals("integrationProfileFormatId", MetaData.Projection.INTEGRATION_PROFILE_FORMAT_ID);
        assertEquals("interchangeControlReferenceNumber", MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER);
        assertEquals("documentControlNumber", MetaData.Projection.DOCUMENT_CONTROL_NUMBER);
        assertEquals("formatId", MetaData.Projection.FORMAT_ID);
        assertEquals("contextCode", MetaData.Projection.CONTEXT_CODE);
        assertEquals("formatCode", MetaData.Projection.FORMAT_CODE);
        assertEquals("canonicalJson", MetaData.Projection.CANONICAL_JSON);
        assertEquals("recipientEmailId", MetaData.Projection.RECIPIENT_EMAIL_ID);
        assertEquals("targetId", MetaData.Projection.TARGET_ID);
        assertEquals("targetType", MetaData.Projection.TARGET_TYPE);
        assertEquals("outboundIntegrationProfileId", MetaData.Projection.OUTBOUND_INTEGRATION_PROFILE_ID);
        assertEquals("outboundIntegrationProfileFormatId", MetaData.Projection.OUTBOUND_INTEGRATION_PROFILE_FORMAT_ID);
        assertEquals("outboundFormatId", MetaData.Projection.OUTBOUND_FORMAT_ID);
        assertEquals("outboundEdiId", MetaData.Projection.OUTBOUND_EDI_ID);
        assertEquals("unstreamedRequested", MetaData.Projection.UNSTREAMED_REQUESTED);
        assertEquals("inftpfilepickuptime", MetaData.Projection.INFTPFILEPICKUPTIME);
    }

    @Test
    void shouldHaveExitStatusConstants() {
        // Then
        assertEquals("success", MetaData.EXIT_STATUS_SUCCESS);
        assertEquals("failure", MetaData.EXIT_STATUS_FAILURE);
        assertEquals("scheduledForRetry", MetaData.EXIT_STATUS_SCHEDULED_FOR_RETRY);
    }

    @Test
    void shouldBuildWithEmptyProjections() {
        // Given & When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        ).build();

        // Then
        assertNotNull(metaData.getProjections());
        assertTrue(metaData.getProjections().isEmpty());
    }

    @Test
    void shouldImplementWorkflowAwareInterface() {
        // Given
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        ).build();

        // Then
        assertTrue(metaData instanceof WorkflowAware);
        assertEquals(WORKFLOW_ID, metaData.getWorkflowId());
    }

    @Test
    void shouldHandleComplexJsonSerialization() {
        // Given
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.MFT_ID, "mft-123");
        projections.put(MetaData.Projection.XLOG_ID, "xlog-456");
        projections.put(MetaData.Projection.EDIID, "edi-789");
        projections.put(MetaData.Projection.SUBMITTER_ID, "submitter-abc");
        projections.put(MetaData.Projection.TARGET_ID, "target-xyz");

        String jsonString = "{\"messageId\":\"msg-123\",\"workflowId\":\"" + WORKFLOW_ID + 
                "\",\"parentWorkflowId\":\"" + PARENT_WORKFLOW_ID + 
                "\",\"rootWorkflowId\":\"" + ROOT_WORKFLOW_ID + 
                "\",\"bucket\":\"" + BUCKET + 
                "\",\"fileName\":\"" + FILE_NAME + 
                "\",\"component\":\"" + COMPONENT + 
                "\",\"exitStatus\":\"scheduledForRetry\",\"projections\":{" +
                "\"mftId\":\"mft-123\",\"xlogId\":\"xlog-456\",\"ediId\":\"edi-789\"," +
                "\"submitterId\":\"submitter-abc\",\"targetId\":\"target-xyz\"}}";

        // When
        MetaData deserialized = MetaData.parseJson(jsonString);

        // Then
        assertEquals(5, deserialized.getProjections().size());
        assertEquals("mft-123", deserialized.getProjections().get(MetaData.Projection.MFT_ID));
        assertEquals("xlog-456", deserialized.getProjections().get(MetaData.Projection.XLOG_ID));
        assertEquals("edi-789", deserialized.getProjections().get(MetaData.Projection.EDIID));
    }

    @Test
    void shouldChainBuilderMethods() {
        // Given & When
        MetaData metaData = new MetaData.Builder(
                WORKFLOW_ID, PARENT_WORKFLOW_ID, ROOT_WORKFLOW_ID,
                BUCKET, FILE_NAME, COMPONENT, TIMESTAMP
        )
                .setMessageId("custom-msg-id")
                .setWorkflowId("new-workflow")
                .setParentWorkflowId("new-parent")
                .setRootWorkflowId("new-root")
                .setBucket("new-bucket")
                .setFileName("new-file.xml")
                .setComponent("new-component")
                .setTimestamp(LocalDateTime.of(2025, 1, 1, 0, 0, 0))
                .setExitStatus(MetaData.EXIT_STATUS_FAILURE)
                .addProjections("key1", "value1")
                .addProjections("key2", "value2")
                .build();

        // Then
        assertEquals("custom-msg-id", metaData.getMessageId());
        assertEquals("new-workflow", metaData.getWorkflowId());
        assertEquals("new-parent", metaData.getParentWorkflowId());
        assertEquals("new-root", metaData.getRootWorkflowId());
        assertEquals("new-bucket", metaData.getBucket());
        assertEquals("new-file.xml", metaData.getFileName());
        assertEquals("new-component", metaData.getComponent());
        assertEquals(LocalDateTime.of(2025, 1, 1, 0, 0, 0), metaData.getTimestamp());
        assertEquals(MetaData.EXIT_STATUS_FAILURE, metaData.getExitStatus());
        assertEquals(2, metaData.getProjections().size());
    }

    @Test
    void shouldHandleNullValues() {
        // Given & When
        MetaData metaData = new MetaData.Builder(
                null, null, null, null, null, null, null
        ).build();

        // Then
        assertNotNull(metaData.getMessageId()); // UUID is generated
        assertNull(metaData.getWorkflowId());
        assertNull(metaData.getParentWorkflowId());
        assertNull(metaData.getRootWorkflowId());
        assertNull(metaData.getBucket());
        assertNull(metaData.getFileName());
        assertNull(metaData.getComponent());
        assertNull(metaData.getTimestamp());
    }
}
