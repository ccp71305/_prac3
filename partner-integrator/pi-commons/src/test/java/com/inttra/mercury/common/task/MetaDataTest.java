package com.inttra.mercury.common.task;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetaDataTest {

    @Test
    void builder_WithAllParameters_ShouldCreateMetaDataWithAllFields() {
        // Arrange
        String workflowId = "workflow-123";
        String parentWorkflowId = "parent-456";
        String rootWorkflowId = "root-789";
        String bucket = "test-bucket";
        String fileName = "test-file.xml";
        String component = "test-component";
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 29, 10, 30, 45, 120000000);

        // Act
        MetaData metaData = new MetaData.Builder(workflowId, parentWorkflowId, rootWorkflowId,
                bucket, fileName, component, timestamp)
                .build();

        // Assert
        assertNotNull(metaData.getMessageId());
        assertEquals(workflowId, metaData.getWorkflowId());
        assertEquals(parentWorkflowId, metaData.getParentWorkflowId());
        assertEquals(rootWorkflowId, metaData.getRootWorkflowId());
        assertEquals(bucket, metaData.getBucket());
        assertEquals(fileName, metaData.getFileName());
        assertEquals(component, metaData.getComponent());
        assertEquals(timestamp, metaData.getTimestamp());
    }

    @Test
    void builder_WithCopyConstructor_ShouldCopyAllFields() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 29, 10, 30, 45, 120000000);
        Map<String, String> projections = new HashMap<>();
        projections.put("key1", "value1");
        projections.put("key2", "value2");

        MetaData original = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file1.xml", "comp-1", timestamp)
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();

        // Act
        MetaData copy = new MetaData.Builder(original).build();

        // Assert
        assertEquals(original.getMessageId(), copy.getMessageId());
        assertEquals(original.getWorkflowId(), copy.getWorkflowId());
        assertEquals(original.getParentWorkflowId(), copy.getParentWorkflowId());
        assertEquals(original.getRootWorkflowId(), copy.getRootWorkflowId());
        assertEquals(original.getBucket(), copy.getBucket());
        assertEquals(original.getFileName(), copy.getFileName());
        assertEquals(original.getComponent(), copy.getComponent());
        assertEquals(original.getExitStatus(), copy.getExitStatus());
        assertEquals(original.getTimestamp(), copy.getTimestamp());
        assertEquals(original.getProjections(), copy.getProjections());
    }

    @Test
    void builder_SetMessageId_ShouldOverrideGeneratedMessageId() {
        // Arrange
        String customMessageId = "custom-msg-id-123";
        LocalDateTime timestamp = LocalDateTime.now();

        // Act
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setMessageId(customMessageId)
                .build();

        // Assert
        assertEquals(customMessageId, metaData.getMessageId());
    }

    @Test
    void builder_SetExitStatus_ShouldSetExitStatusCorrectly() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();

        // Act
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setExitStatus(MetaData.EXIT_STATUS_FAILURE)
                .build();

        // Assert
        assertEquals(MetaData.EXIT_STATUS_FAILURE, metaData.getExitStatus());
    }

    @Test
    void builder_SetExitStatusSuccess_ShouldSetSuccessStatus() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();

        // Act
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        // Assert
        assertEquals(MetaData.EXIT_STATUS_SUCCESS, metaData.getExitStatus());
    }

    @Test
    void builder_SetExitStatusScheduledForRetry_ShouldSetScheduledForRetryStatus() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();

        // Act
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setExitStatus(MetaData.EXIT_STATUS_SCHEDULED_FOR_RETRY)
                .build();

        // Assert
        assertEquals(MetaData.EXIT_STATUS_SCHEDULED_FOR_RETRY, metaData.getExitStatus());
    }

    @Test
    void builder_SetProjections_ShouldAddAllProjections() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();
        Map<String, String> projections = new HashMap<>();
        projections.put(MetaData.Projection.MFT_ID, "mft-123");
        projections.put(MetaData.Projection.FILE_TYPE, "xml");
        projections.put(MetaData.Projection.XLOG_ID, "xlog-456");

        // Act
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setProjections(projections)
                .build();

        // Assert
        assertEquals(3, metaData.getProjections().size());
        assertEquals("mft-123", metaData.getProjections().get(MetaData.Projection.MFT_ID));
        assertEquals("xml", metaData.getProjections().get(MetaData.Projection.FILE_TYPE));
        assertEquals("xlog-456", metaData.getProjections().get(MetaData.Projection.XLOG_ID));
    }

    @Test
    void builder_AddProjections_ShouldAddSingleProjection() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();

        // Act
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .addProjections(MetaData.Projection.EDIID, "edi-789")
                .build();

        // Assert
        assertEquals(1, metaData.getProjections().size());
        assertEquals("edi-789", metaData.getProjections().get(MetaData.Projection.EDIID));
    }

    @Test
    void builder_AddMultipleProjections_ShouldAddAllProjections() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();

        // Act
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .addProjections(MetaData.Projection.SUBMITTER_ID, "sub-123")
                .addProjections(MetaData.Projection.TARGET_ID, "target-456")
                .addProjections(MetaData.Projection.FORMAT_ID, "format-789")
                .build();

        // Assert
        assertEquals(3, metaData.getProjections().size());
        assertEquals("sub-123", metaData.getProjections().get(MetaData.Projection.SUBMITTER_ID));
        assertEquals("target-456", metaData.getProjections().get(MetaData.Projection.TARGET_ID));
        assertEquals("format-789", metaData.getProjections().get(MetaData.Projection.FORMAT_ID));
    }

    @Test
    void builder_CombineSetAndAddProjections_ShouldMergeAllProjections() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();
        Map<String, String> initialProjections = new HashMap<>();
        initialProjections.put(MetaData.Projection.MFT_ID, "mft-123");
        initialProjections.put(MetaData.Projection.FILE_TYPE, "xml");

        // Act
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setProjections(initialProjections)
                .addProjections(MetaData.Projection.XLOG_ID, "xlog-456")
                .addProjections(MetaData.Projection.EDIID, "edi-789")
                .build();

        // Assert
        assertEquals(4, metaData.getProjections().size());
        assertEquals("mft-123", metaData.getProjections().get(MetaData.Projection.MFT_ID));
        assertEquals("xml", metaData.getProjections().get(MetaData.Projection.FILE_TYPE));
        assertEquals("xlog-456", metaData.getProjections().get(MetaData.Projection.XLOG_ID));
        assertEquals("edi-789", metaData.getProjections().get(MetaData.Projection.EDIID));
    }

    @Test
    void builder_SetAllBuilderMethods_ShouldSetAllFields() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();

        // Act
        MetaData metaData = new MetaData.Builder("initial-wf", "initial-parent", "initial-root",
                "initial-bucket", "initial-file", "initial-comp", timestamp)
                .setMessageId("msg-custom")
                .setWorkflowId("wf-new")
                .setParentWorkflowId("parent-new")
                .setRootWorkflowId("root-new")
                .setBucket("bucket-new")
                .setFileName("file-new.xml")
                .setComponent("comp-new")
                .setTimestamp(LocalDateTime.of(2025, 12, 31, 23, 59, 59))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        // Assert
        assertEquals("msg-custom", metaData.getMessageId());
        assertEquals("wf-new", metaData.getWorkflowId());
        assertEquals("parent-new", metaData.getParentWorkflowId());
        assertEquals("root-new", metaData.getRootWorkflowId());
        assertEquals("bucket-new", metaData.getBucket());
        assertEquals("file-new.xml", metaData.getFileName());
        assertEquals("comp-new", metaData.getComponent());
        assertEquals(MetaData.EXIT_STATUS_SUCCESS, metaData.getExitStatus());
        assertEquals(LocalDateTime.of(2025, 12, 31, 23, 59, 59), metaData.getTimestamp());
    }

    @Test
    void parseJson_ShouldDeserializeFromJson() {
        // Arrange
        String json = "{\"messageId\":\"msg-456\",\"workflowId\":\"wf-2\",\"parentWorkflowId\":\"parent-2\"," +
                "\"rootWorkflowId\":\"root-2\",\"bucket\":\"bucket-2\",\"fileName\":\"file2.xml\"," +
                "\"component\":\"comp-2\",\"exitStatus\":\"failure\",\"timestamp\":\"2026-01-29 15:45:30.50\"," +
                "\"projections\":{\"mftId\":\"mft-456\",\"fileType\":\"json\"}}";

        // Act
        MetaData metaData = MetaData.parseJson(json);

        // Assert
        assertNotNull(metaData);
        assertEquals("msg-456", metaData.getMessageId());
        assertEquals("wf-2", metaData.getWorkflowId());
        assertEquals("parent-2", metaData.getParentWorkflowId());
        assertEquals("root-2", metaData.getRootWorkflowId());
        assertEquals("bucket-2", metaData.getBucket());
        assertEquals("file2.xml", metaData.getFileName());
        assertEquals("comp-2", metaData.getComponent());
        assertEquals("failure", metaData.getExitStatus());
        assertEquals(LocalDateTime.of(2026, 1, 29, 15, 45, 30, 500000000), metaData.getTimestamp());
        assertEquals(2, metaData.getProjections().size());
        assertEquals("mft-456", metaData.getProjections().get("mftId"));
        assertEquals("json", metaData.getProjections().get("fileType"));
    }

    @Test
    void getTimestampAsString_ShouldReturnFormattedTimestamp() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 29, 14, 25, 35, 750000000);
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .build();

        // Act
        String timestampString = metaData.getTimestampAsString();

        // Assert
        assertEquals("2026-01-29 14:25:35.75", timestampString);
    }

    @Test
    void equals_WithSameValues_ShouldReturnTrue() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 29, 10, 0, 0, 0);
        MetaData metaData1 = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setMessageId("msg-1")
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        MetaData metaData2 = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setMessageId("msg-1")
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        // Act & Assert
        assertEquals(metaData1, metaData2);
        assertEquals(metaData1.hashCode(), metaData2.hashCode());
    }

    @Test
    void equals_WithDifferentMessageId_ShouldReturnFalse() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 29, 10, 0, 0, 0);
        MetaData metaData1 = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setMessageId("msg-1")
                .build();

        MetaData metaData2 = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setMessageId("msg-2")
                .build();

        // Act & Assert
        assertNotEquals(metaData1, metaData2);
    }

    @Test
    void equals_WithDifferentProjections_ShouldReturnFalse() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 29, 10, 0, 0, 0);
        MetaData metaData1 = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setMessageId("msg-1")
                .addProjections(MetaData.Projection.MFT_ID, "mft-1")
                .build();

        MetaData metaData2 = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setMessageId("msg-1")
                .addProjections(MetaData.Projection.MFT_ID, "mft-2")
                .build();

        // Act & Assert
        assertNotEquals(metaData1, metaData2);
    }

    @Test
    void projectionConstants_ShouldHaveCorrectValues() {
        // Assert - Verify all projection constants exist and have correct values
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
    void exitStatusConstants_ShouldHaveCorrectValues() {
        // Assert - Verify all exit status constants
        assertEquals("success", MetaData.EXIT_STATUS_SUCCESS);
        assertEquals("failure", MetaData.EXIT_STATUS_FAILURE);
        assertEquals("scheduledForRetry", MetaData.EXIT_STATUS_SCHEDULED_FOR_RETRY);
    }

    @Test
    void builder_WithEmptyProjections_ShouldCreateMetaDataWithEmptyProjectionsMap() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();

        // Act
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .build();

        // Assert
        assertNotNull(metaData.getProjections());
        assertTrue(metaData.getProjections().isEmpty());
    }

    @Test
    void getWorkflowId_ShouldImplementWorkflowAwareInterface() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();
        MetaData metaData = new MetaData.Builder("wf-123", "parent-123", "root-123",
                "bucket-123", "file.xml", "comp-123", timestamp)
                .build();

        // Act
        WorkflowAware workflowAware = metaData;

        // Assert
        assertEquals("wf-123", workflowAware.getWorkflowId());
    }

    @Test
    void toString_ShouldReturnStringRepresentation() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 29, 10, 0, 0, 0);
        MetaData metaData = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .setMessageId("msg-123")
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .build();

        // Act
        String toString = metaData.toString();

        // Assert
        assertNotNull(toString);
        assertTrue(toString.contains("msg-123"));
        assertTrue(toString.contains("wf-1"));
        assertTrue(toString.contains("bucket-1"));
        assertTrue(toString.contains("file.xml"));
    }

    @Test
    void builder_GeneratesUniqueMessageIds_ForDifferentInstances() {
        // Arrange & Act
        LocalDateTime timestamp = LocalDateTime.now();
        MetaData metaData1 = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .build();

        MetaData metaData2 = new MetaData.Builder("wf-1", "parent-1", "root-1",
                "bucket-1", "file.xml", "comp-1", timestamp)
                .build();

        // Assert
        assertNotEquals(metaData1.getMessageId(), metaData2.getMessageId(),
                "Each builder should generate a unique message ID");
    }
}
