package com.inttra.mercury.sifeed.outprocessor.resource;

import com.inttra.mercury.sifeed.outprocessor.processor.OutboundProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SIResourceTest {

    @Mock
    private OutboundProcessor outboundProcessor;

    private SIResource siResource;

    private static final String TEST_KEY_ID = "test-key-id-123";
    private static final String TEST_SEQUENCE = "test-sequence-001";

    @BeforeEach
    void setUp() {
        siResource = new SIResource(outboundProcessor);
    }

    @Test
    void testConstructor_WithValidProcessor_CreatesInstance() {
        // Arrange & Act
        SIResource resource = new SIResource(outboundProcessor);

        // Assert
        assertNotNull(resource);
    }

    @Test
    void testProcessFeedMessage_Success_ReturnsOk() throws Exception {
        // Arrange
        doNothing().when(outboundProcessor).processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Act
        Response response = siResource.processFeedMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(outboundProcessor).processMessage(TEST_KEY_ID, TEST_SEQUENCE);
    }

    @Test
    void testProcessFeedMessage_ProcessorThrowsException_ReturnsBadRequest() throws Exception {
        // Arrange
        RuntimeException exception = new RuntimeException("Processing failed");
        doThrow(exception).when(outboundProcessor).processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Act
        Response response = siResource.processFeedMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertEquals(exception, response.getEntity());
        verify(outboundProcessor).processMessage(TEST_KEY_ID, TEST_SEQUENCE);
    }

    @Test
    void testProcessFeedMessage_ProcessorThrowsIllegalArgumentException_ReturnsBadRequest() throws Exception {
        // Arrange
        IllegalArgumentException exception = new IllegalArgumentException("Invalid argument");
        doThrow(exception).when(outboundProcessor).processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Act
        Response response = siResource.processFeedMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertEquals(exception, response.getEntity());
        verify(outboundProcessor).processMessage(TEST_KEY_ID, TEST_SEQUENCE);
    }

    @Test
    void testProcessFeedMessage_WithNullKeyId_ProcessesRequest() throws Exception {
        // Arrange
        doNothing().when(outboundProcessor).processMessage(null, TEST_SEQUENCE);

        // Act
        Response response = siResource.processFeedMessage(null, TEST_SEQUENCE);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(outboundProcessor).processMessage(null, TEST_SEQUENCE);
    }

    @Test
    void testProcessFeedMessage_WithNullSequence_ProcessesRequest() throws Exception {
        // Arrange
        doNothing().when(outboundProcessor).processMessage(TEST_KEY_ID, null);

        // Act
        Response response = siResource.processFeedMessage(TEST_KEY_ID, null);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(outboundProcessor).processMessage(TEST_KEY_ID, null);
    }

    @Test
    void testProcessFeedMessage_WithNullParameters_ProcessesRequest() throws Exception {
        // Arrange
        doNothing().when(outboundProcessor).processMessage(null, null);

        // Act
        Response response = siResource.processFeedMessage(null, null);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(outboundProcessor).processMessage(null, null);
    }

    @Test
    void testProcessFeedMessage_WithEmptyKeyId_ProcessesRequest() throws Exception {
        // Arrange
        String emptyKeyId = "";
        doNothing().when(outboundProcessor).processMessage(emptyKeyId, TEST_SEQUENCE);

        // Act
        Response response = siResource.processFeedMessage(emptyKeyId, TEST_SEQUENCE);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(outboundProcessor).processMessage(emptyKeyId, TEST_SEQUENCE);
    }

    @Test
    void testProcessFeedMessage_WithEmptySequence_ProcessesRequest() throws Exception {
        // Arrange
        String emptySequence = "";
        doNothing().when(outboundProcessor).processMessage(TEST_KEY_ID, emptySequence);

        // Act
        Response response = siResource.processFeedMessage(TEST_KEY_ID, emptySequence);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(outboundProcessor).processMessage(TEST_KEY_ID, emptySequence);
    }

    @Test
    void testProcessFeedMessage_WithEmptyParameters_ProcessesRequest() throws Exception {
        // Arrange
        String emptyKeyId = "";
        String emptySequence = "";
        doNothing().when(outboundProcessor).processMessage(emptyKeyId, emptySequence);

        // Act
        Response response = siResource.processFeedMessage(emptyKeyId, emptySequence);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(outboundProcessor).processMessage(emptyKeyId, emptySequence);
    }

    @Test
    void testProcessFeedMessage_WithSpecialCharactersInKeyId_ProcessesRequest() throws Exception {
        // Arrange
        String specialKeyId = "test-key-123!@#$%";
        doNothing().when(outboundProcessor).processMessage(specialKeyId, TEST_SEQUENCE);

        // Act
        Response response = siResource.processFeedMessage(specialKeyId, TEST_SEQUENCE);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(outboundProcessor).processMessage(specialKeyId, TEST_SEQUENCE);
    }

    @Test
    void testProcessFeedMessage_WithLongParameters_ProcessesRequest() throws Exception {
        // Arrange
        String longKeyId = "a".repeat(1000);
        String longSequence = "b".repeat(1000);
        doNothing().when(outboundProcessor).processMessage(longKeyId, longSequence);

        // Act
        Response response = siResource.processFeedMessage(longKeyId, longSequence);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(outboundProcessor).processMessage(longKeyId, longSequence);
    }

    @Test
    void testProcessFeedMessage_MultipleSuccessfulCalls_ProcessesAll() throws Exception {
        // Arrange
        doNothing().when(outboundProcessor).processMessage(anyString(), anyString());

        // Act
        Response response1 = siResource.processFeedMessage("key1", "seq1");
        Response response2 = siResource.processFeedMessage("key2", "seq2");
        Response response3 = siResource.processFeedMessage("key3", "seq3");

        // Assert
        assertEquals(Response.Status.OK.getStatusCode(), response1.getStatus());
        assertEquals(Response.Status.OK.getStatusCode(), response2.getStatus());
        assertEquals(Response.Status.OK.getStatusCode(), response3.getStatus());
        verify(outboundProcessor).processMessage("key1", "seq1");
        verify(outboundProcessor).processMessage("key2", "seq2");
        verify(outboundProcessor).processMessage("key3", "seq3");
    }

    @Test
    void testProcessFeedMessage_ResponseHasNoBody_OnSuccess() throws Exception {
        // Arrange
        doNothing().when(outboundProcessor).processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Act
        Response response = siResource.processFeedMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNull(response.getEntity());
        verify(outboundProcessor).processMessage(TEST_KEY_ID, TEST_SEQUENCE);
    }

    @Test
    void testProcessFeedMessage_ResponseContainsException_OnFailure() throws Exception {
        // Arrange
        RuntimeException exception = new RuntimeException("Test error message");
        doThrow(exception).when(outboundProcessor).processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Act
        Response response = siResource.processFeedMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        assertTrue(response.getEntity() instanceof RuntimeException);
        assertEquals("Test error message", ((RuntimeException) response.getEntity()).getMessage());
        verify(outboundProcessor).processMessage(TEST_KEY_ID, TEST_SEQUENCE);
    }
}
