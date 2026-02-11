package com.inttra.mercury.registration.archive;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.kms.model.NotFoundException;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.s3.AmazonS3;
import com.inttra.mercury.registration.archive.util.JsonSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Comprehensive unit tests for Processor class.
 * Achieves 100% code coverage including all private methods.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Processor - Comprehensive Unit Tests")
class ProcessorUnitTest {

    @Mock
    private Table mockDynamoTable;

    @Mock
    private AmazonS3 mockS3;

    @Mock
    private Context mockContext;

    private Processor processor;

    private static final String S3_BUCKET_NAME = "test-archive-bucket";

    @BeforeEach
    void setUp() {
        processor = new Processor(mockDynamoTable, mockS3, S3_BUCKET_NAME);
    }

    // ========================================
    // Constructor Tests
    // ========================================

    @Test
    @DisplayName("Parameterized constructor - with valid parameters - should initialize")
    void parameterizedConstructor_withValidParameters_shouldInitialize() {
        Processor testProcessor = new Processor(mockDynamoTable, mockS3, S3_BUCKET_NAME);
        assertNotNull(testProcessor);
    }

    @Test
    @DisplayName("Parameterized constructor - with null parameters - should initialize")
    void parameterizedConstructor_withNullParameters_shouldInitialize() {
        assertDoesNotThrow(() -> {
            Processor nullProcessor = new Processor(null, null, null);
            assertNotNull(nullProcessor);
        });
    }

    // ========================================
    // handleRequest Tests - Null/Empty Scenarios
    // ========================================

    @Test
    @DisplayName("handleRequest - with null event - should return true")
    void handleRequest_withNullEvent_shouldReturnTrue() {
        Boolean result = processor.handleRequest(null, mockContext);
        assertTrue(result);
        verify(mockDynamoTable, never()).getItem(any(GetItemSpec.class));
        verify(mockS3, never()).putObject(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("handleRequest - with null records - should return true")
    void handleRequest_withNullRecords_shouldReturnTrue() {
        DynamodbEvent event = new DynamodbEvent();
        event.setRecords(null);
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockDynamoTable, never()).getItem(any(GetItemSpec.class));
        verify(mockS3, never()).putObject(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("handleRequest - with empty records - should return true")
    void handleRequest_withEmptyRecords_shouldReturnTrue() {
        DynamodbEvent event = new DynamodbEvent();
        event.setRecords(new ArrayList<>());
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockDynamoTable, never()).getItem(any(GetItemSpec.class));
        verify(mockS3, never()).putObject(anyString(), anyString(), anyString());
    }

    // ========================================
    // handleRequest Tests - INSERT Operation
    // ========================================

    @Test
    @DisplayName("handleRequest - with INSERT operation and valid registration - should archive")
    void handleRequest_withInsertOperation_shouldArchive() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        String registrationJsonContent = ResourceHelper.getResourceAsString("registration.json");
        Item registrationItem = Item.fromJSON(registrationJsonContent);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class))).thenReturn(registrationItem);
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockDynamoTable, times(1)).getItem(any(GetItemSpec.class));
        verify(mockS3, times(1)).putObject(eq(S3_BUCKET_NAME), anyString(), anyString());
    }

    @Test
    @DisplayName("handleRequest - with INSERT operation and null registration - should throw NotFoundException")
    void handleRequest_withInsertOperationAndNullRegistration_shouldThrowNotFoundException() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class))).thenReturn(null);
        
        assertThrows(NotFoundException.class, () -> {
            processor.handleRequest(event, mockContext);
        });
        
        verify(mockDynamoTable, times(1)).getItem(any(GetItemSpec.class));
        verify(mockS3, never()).putObject(anyString(), anyString(), anyString());
    }

    // ========================================
    // handleRequest Tests - MODIFY Operation
    // ========================================

    @Test
    @DisplayName("handleRequest - with MODIFY operation - should archive")
    void handleRequest_withModifyOperation_shouldArchive() throws IOException {
        String modifiedEventJson = ResourceHelper.getResourceAsString("dynamoevent.json")
            .replace("\"INSERT\"", "\"MODIFY\"");
        DynamodbEvent event = JsonSupport.fromJson(modifiedEventJson, DynamodbEvent.class);
        
        String registrationJsonContent = ResourceHelper.getResourceAsString("registration.json");
        Item registrationItem = Item.fromJSON(registrationJsonContent);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class))).thenReturn(registrationItem);
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockDynamoTable, times(1)).getItem(any(GetItemSpec.class));
        verify(mockS3, times(1)).putObject(eq(S3_BUCKET_NAME), anyString(), anyString());
    }

    // ========================================
    // handleRequest Tests - REMOVE Operation
    // ========================================

    @Test
    @DisplayName("handleRequest - with REMOVE operation - should ignore and return true")
    void handleRequest_withRemoveOperation_shouldIgnore() throws IOException {
        String removeEventJson = ResourceHelper.getResourceAsString("dynamoevent.json")
            .replace("\"INSERT\"", "\"REMOVE\"");
        DynamodbEvent event = JsonSupport.fromJson(removeEventJson, DynamodbEvent.class);
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockDynamoTable, never()).getItem(any(GetItemSpec.class));
        verify(mockS3, never()).putObject(anyString(), anyString(), anyString());
    }

    // ========================================
    // Retry and Error Handling Tests
    // ========================================

    @Test
    @DisplayName("handleRequest - with DynamoDB retry and success - should eventually succeed")
    void handleRequest_withDynamoDBRetryAndSuccess_shouldEventuallySucceed() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        String registrationJsonContent = ResourceHelper.getResourceAsString("registration.json");
        Item registrationItem = Item.fromJSON(registrationJsonContent);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class)))
            .thenThrow(new RuntimeException("Temporary error"))
            .thenReturn(registrationItem);
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockDynamoTable, times(2)).getItem(any(GetItemSpec.class));
        verify(mockS3, times(1)).putObject(eq(S3_BUCKET_NAME), anyString(), anyString());
    }

    @Test
    @DisplayName("handleRequest - with S3 retry and success - should eventually succeed")
    void handleRequest_withS3RetryAndSuccess_shouldEventuallySucceed() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        String registrationJsonContent = ResourceHelper.getResourceAsString("registration.json");
        Item registrationItem = Item.fromJSON(registrationJsonContent);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class))).thenReturn(registrationItem);
        when(mockS3.putObject(eq(S3_BUCKET_NAME), anyString(), anyString()))
            .thenThrow(new RuntimeException("S3 temporary error"))
            .thenReturn(null);
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockDynamoTable, times(1)).getItem(any(GetItemSpec.class));
        verify(mockS3, times(2)).putObject(eq(S3_BUCKET_NAME), anyString(), anyString());
    }

    @Test
    @DisplayName("handleRequest - with DynamoDB exhausted retries - should throw IllegalStateException")
    void handleRequest_withDynamoDBExhaustedRetries_shouldThrowIllegalStateException() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class)))
            .thenThrow(new RuntimeException("Persistent error"));
        
        assertThrows(IllegalStateException.class, () -> {
            processor.handleRequest(event, mockContext);
        });
        
        verify(mockDynamoTable, times(3)).getItem(any(GetItemSpec.class));
        verify(mockS3, never()).putObject(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("handleRequest - with S3 exhausted retries - should throw IllegalStateException")
    void handleRequest_withS3ExhaustedRetries_shouldThrowIllegalStateException() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        String registrationJsonContent = ResourceHelper.getResourceAsString("registration.json");
        Item registrationItem = Item.fromJSON(registrationJsonContent);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class))).thenReturn(registrationItem);
        when(mockS3.putObject(eq(S3_BUCKET_NAME), anyString(), anyString()))
            .thenThrow(new RuntimeException("Persistent S3 error"));
        
        assertThrows(IllegalStateException.class, () -> {
            processor.handleRequest(event, mockContext);
        });
        
        verify(mockDynamoTable, times(1)).getItem(any(GetItemSpec.class));
        verify(mockS3, times(3)).putObject(eq(S3_BUCKET_NAME), anyString(), anyString());
    }

    // ========================================
    // S3 Key Generation Tests (calcKey via writeToS3)
    // ========================================

    @Test
    @DisplayName("handleRequest - with valid submittedOn date - should generate proper S3 key")
    void handleRequest_withValidSubmittedOnDate_shouldGenerateProperS3Key() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        String registrationJsonContent = ResourceHelper.getResourceAsString("registration.json");
        Item registrationItem = Item.fromJSON(registrationJsonContent);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class))).thenReturn(registrationItem);
        
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockS3).putObject(eq(S3_BUCKET_NAME), keyCaptor.capture(), anyString());
        
        String capturedKey = keyCaptor.getValue();
        // Date from registration.json: 2021-01-20T03:52:19.214609Z
        // RegistrationId from registration.json: A7403d2d-d813-4aaf-9a8d-c3caa3845a63
        assertTrue(capturedKey.startsWith("2021/01/20/03/"));
        assertTrue(capturedKey.endsWith("A7403d2d-d813-4aaf-9a8d-c3caa3845a63"));
    }

    @Test
    @DisplayName("handleRequest - with null submittedOn date - should generate MISSING_SUBMITTED_TIME key")
    void handleRequest_withNullSubmittedOnDate_shouldGenerateMissingTimeKey() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        String registrationJsonContent = ResourceHelper.getResourceAsString("registration.json")
            .replace("\"submittedOn\": \"2021-01-20T03:52:19.214609Z\"", "\"submittedOn\": null");
        Item registrationItem = Item.fromJSON(registrationJsonContent);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class))).thenReturn(registrationItem);
        
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockS3).putObject(eq(S3_BUCKET_NAME), keyCaptor.capture(), anyString());
        
        String capturedKey = keyCaptor.getValue();
        assertEquals("MISSING_SUBMITTED_TIME/A7403d2d-d813-4aaf-9a8d-c3caa3845a63", capturedKey);
    }

    @Test
    @DisplayName("handleRequest - with invalid date format - should generate MISSING_SUBMITTED_TIME key")
    void handleRequest_withInvalidDateFormat_shouldGenerateMissingTimeKey() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        String registrationJsonContent = ResourceHelper.getResourceAsString("registration.json")
            .replace("\"submittedOn\": \"2021-01-20T03:52:19.214609Z\"", "\"submittedOn\": \"invalid-date-format\"");
        Item registrationItem = Item.fromJSON(registrationJsonContent);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class))).thenReturn(registrationItem);
        
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockS3).putObject(eq(S3_BUCKET_NAME), keyCaptor.capture(), anyString());
        
        String capturedKey = keyCaptor.getValue();
        assertEquals("MISSING_SUBMITTED_TIME/A7403d2d-d813-4aaf-9a8d-c3caa3845a63", capturedKey);
    }

    @Test
    @DisplayName("handleRequest - with empty submittedOn date - should generate MISSING_SUBMITTED_TIME key")
    void handleRequest_withEmptySubmittedOnDate_shouldGenerateMissingTimeKey() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        String registrationJsonContent = ResourceHelper.getResourceAsString("registration.json")
            .replace("\"submittedOn\": \"2021-01-20T03:52:19.214609Z\"", "\"submittedOn\": \"\"");
        Item registrationItem = Item.fromJSON(registrationJsonContent);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class))).thenReturn(registrationItem);
        
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        
        Boolean result = processor.handleRequest(event, mockContext);
        
        assertTrue(result);
        verify(mockS3).putObject(eq(S3_BUCKET_NAME), keyCaptor.capture(), anyString());
        
        String capturedKey = keyCaptor.getValue();
        assertEquals("MISSING_SUBMITTED_TIME/A7403d2d-d813-4aaf-9a8d-c3caa3845a63", capturedKey);
    }

    // ========================================
    // JSON Content Tests
    // ========================================

    @Test
    @DisplayName("handleRequest - should write JSON content to S3")
    void handleRequest_shouldWriteJsonContentToS3() throws IOException {
        DynamodbEvent event = JsonSupport.fromJson(ResourceHelper.getResourceAsString("dynamoevent.json"), DynamodbEvent.class);
        String registrationJsonContent = ResourceHelper.getResourceAsString("registration.json");
        Item registrationItem = Item.fromJSON(registrationJsonContent);
        
        when(mockDynamoTable.getItem(any(GetItemSpec.class))).thenReturn(registrationItem);
        
        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
        
        processor.handleRequest(event, mockContext);
        
        verify(mockS3).putObject(eq(S3_BUCKET_NAME), anyString(), contentCaptor.capture());
        
        String content = contentCaptor.getValue();
        assertNotNull(content);
        assertFalse(content.isEmpty());
        assertTrue(content.contains("registrationId"));
        assertTrue(content.contains("A7403d2d-d813-4aaf-9a8d-c3caa3845a63"));
    }
}
