package com.inttra.mercury.bouncebackemail;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.bouncebackemail.model.BounceNotification;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.BlacklistService;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model.BlacklistEmail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Processor - Unit Tests")
class ProcessorUnitTest {

    private Processor processor;
    private Context mockContext;
    private LambdaLogger mockLogger;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        processor = new Processor();
        mockContext = mock(Context.class);
        mockLogger = mock(LambdaLogger.class);
        objectMapper = new ObjectMapper();
        
        when(mockContext.getLogger()).thenReturn(mockLogger);
        doNothing().when(mockLogger).log(anyString());
    }

    @Test
    @DisplayName("handleRequest - with null SNSEvent - should not throw")
    void handleRequest_withNullSNSEvent_shouldNotThrow() throws Exception {
        // When & Then
        processor.handleRequest(null, mockContext);
        
        verify(mockLogger, never()).log(anyString());
    }

    @Test
    @DisplayName("handleRequest - with SNSEvent having null records - should not throw")
    void handleRequest_withSNSEventHavingNullRecords_shouldNotThrow() throws Exception {
        // Given
        SNSEvent snsEvent = new SNSEvent();
        snsEvent.setRecords(null);
        
        // When & Then
        processor.handleRequest(snsEvent, mockContext);
        
        verify(mockLogger, never()).log(anyString());
    }

    @Test
    @DisplayName("handleRequest - with empty records list - should not throw")
    void handleRequest_withEmptyRecordsList_shouldNotThrow() throws Exception {
        // Given
        SNSEvent snsEvent = new SNSEvent();
        snsEvent.setRecords(Collections.emptyList());
        
        // When & Then
        processor.handleRequest(snsEvent, mockContext);
        
        verify(mockLogger, never()).log(anyString());
    }

    @Test
    @DisplayName("handleRequest - with null SNSRecord in list - should filter it out")
    void handleRequest_withNullSNSRecordInList_shouldFilterItOut() throws Exception {
        // Given
        SNSEvent snsEvent = new SNSEvent();
        List<SNSEvent.SNSRecord> records = new ArrayList<>();
        records.add(null);
        snsEvent.setRecords(records);
        
        // When & Then
        processor.handleRequest(snsEvent, mockContext);
        
        verify(mockLogger, never()).log(anyString());
    }

    @Test
    @SetEnvironmentVariable(key = "S3_BUCKET_NAME", value = "test-bucket")
    @SetEnvironmentVariable(key = "S3_LOCATION_KEY", value = "bouncebacks")
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = "http://test-api")
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "/test/secret")
    @DisplayName("handleRequest - with valid permanent bounce notification - should process successfully")
    void handleRequest_withValidPermanentBounceNotification_shouldProcessSuccessfully() throws Exception {
        // Given
        String snsEventJson = TestSupport.getResourceAsString("bounceNotification_permanent.json");
        SNSEvent snsEvent = objectMapper.readValue(snsEventJson, SNSEvent.class);

        try (MockedConstruction<BlacklistService> mockBlacklistService = mockConstruction(BlacklistService.class,
                (mock, context) -> {
                    when(mock.addToBlacklist(any(BlacklistEmail.class))).thenReturn(new BlacklistEmail());
                });
             MockedStatic<AmazonS3ClientBuilder> mockS3Builder = mockStatic(AmazonS3ClientBuilder.class)) {

            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            AmazonS3 mockS3Client = mock(AmazonS3.class);
            
            mockS3Builder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);
            when(mockS3Client.putObject(anyString(), anyString(), anyString())).thenReturn(null);

            // When
            processor.handleRequest(snsEvent, mockContext);

            // Then
            verify(mockLogger, times(5)).log(anyString());
            assertEquals(1, mockBlacklistService.constructed().size());
        }
    }

    @Test
    @SetEnvironmentVariable(key = "S3_BUCKET_NAME", value = "test-bucket")
    @SetEnvironmentVariable(key = "S3_LOCATION_KEY", value = "bouncebacks")
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = "http://test-api")
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "/test/secret")
    @DisplayName("handleRequest - with transient bounce - should not add to blacklist")
    void handleRequest_withTransientBounce_shouldNotAddToBlacklist() throws Exception {
        // Given
        String snsEventJson = TestSupport.getResourceAsString("bounceNotification_transient.json");
        SNSEvent snsEvent = objectMapper.readValue(snsEventJson, SNSEvent.class);

        try (MockedConstruction<BlacklistService> mockBlacklistService = mockConstruction(BlacklistService.class)) {
            // When
            processor.handleRequest(snsEvent, mockContext);

            // Then - BlacklistService is created but no items are added since it's a transient bounce
            assertEquals(1, mockBlacklistService.constructed().size());
        }
    }

    @Test
    @DisplayName("processSESMessage - with null message - should not process")
    void processSESMessage_withNullMessage_shouldNotProcess() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage(null);
        sns.setMessageId("test-message-id");

        Method method = Processor.class.getDeclaredMethod("processSESMessage", SNSEvent.SNS.class, LambdaLogger.class);
        method.setAccessible(true);

        // When
        method.invoke(processor, sns, mockLogger);

        // Then
        verify(mockLogger, never()).log(anyString());
    }

    @Test
    @DisplayName("processSESMessage - with empty message - should not process")
    void processSESMessage_withEmptyMessage_shouldNotProcess() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("");
        sns.setMessageId("test-message-id");

        Method method = Processor.class.getDeclaredMethod("processSESMessage", SNSEvent.SNS.class, LambdaLogger.class);
        method.setAccessible(true);

        // When
        method.invoke(processor, sns, mockLogger);

        // Then
        verify(mockLogger, never()).log(anyString());
    }

    @Test
    @DisplayName("processSESMessage - with null messageId - should not process")
    void processSESMessage_withNullMessageId_shouldNotProcess() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("test message");
        sns.setMessageId(null);

        Method method = Processor.class.getDeclaredMethod("processSESMessage", SNSEvent.SNS.class, LambdaLogger.class);
        method.setAccessible(true);

        // When
        method.invoke(processor, sns, mockLogger);

        // Then
        verify(mockLogger, never()).log(anyString());
    }

    @Test
    @DisplayName("processSESMessage - with empty messageId - should not process")
    void processSESMessage_withEmptyMessageId_shouldNotProcess() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("test message");
        sns.setMessageId("");

        Method method = Processor.class.getDeclaredMethod("processSESMessage", SNSEvent.SNS.class, LambdaLogger.class);
        method.setAccessible(true);

        // When
        method.invoke(processor, sns, mockLogger);

        // Then
        verify(mockLogger, never()).log(anyString());
    }

    @Test
    @SetEnvironmentVariable(key = "S3_BUCKET_NAME", value = "test-bucket")
    @SetEnvironmentVariable(key = "S3_LOCATION_KEY", value = "bouncebacks")
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = "http://test-api")
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "/test/secret")
    @DisplayName("processSESMessage - with valid message and empty blacklist - should not persist")
    void processSESMessage_withValidMessageAndEmptyBlacklist_shouldNotPersist() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("{\"notificationType\":\"Bounce\",\"bounce\":{\"bounceType\":\"Transient\",\"bouncedRecipients\":[]}}");
        sns.setMessageId("test-message-id");

        Method method = Processor.class.getDeclaredMethod("processSESMessage", SNSEvent.SNS.class, LambdaLogger.class);
        method.setAccessible(true);

        try (MockedConstruction<BlacklistService> mockBlacklistService = mockConstruction(BlacklistService.class)) {
            // When
            method.invoke(processor, sns, mockLogger);

            // Then - BlacklistService is created but no emails are added to blacklist
            verify(mockLogger, times(2)).log(anyString());
            assertEquals(1, mockBlacklistService.constructed().size());
        }
    }

    @Test
    @SetEnvironmentVariable(key = "S3_BUCKET_NAME", value = "test-bucket")
    @SetEnvironmentVariable(key = "S3_LOCATION_KEY", value = "bouncebacks")
    @DisplayName("processSESMessage - when exception occurs - should rethrow")
    void processSESMessage_whenExceptionOccurs_shouldRethrow() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("invalid json");
        sns.setMessageId("test-message-id");

        Method method = Processor.class.getDeclaredMethod("processSESMessage", SNSEvent.SNS.class, LambdaLogger.class);
        method.setAccessible(true);

        // When & Then
        Exception exception = assertThrows(Exception.class, () -> {
            try {
                method.invoke(processor, sns, mockLogger);
            } catch (java.lang.reflect.InvocationTargetException e) {
                throw (Exception) e.getCause();
            }
        });
        
        assertNotNull(exception);
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with null message - should return empty list")
    void getBlacklistEmailRequests_withNullMessage_shouldReturnEmptyList() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage(null);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with empty message - should return empty list")
    void getBlacklistEmailRequests_withEmptyMessage_shouldReturnEmptyList() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("");

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with permanent bounce - should return blacklist email")
    void getBlacklistEmailRequests_withPermanentBounce_shouldReturnBlacklistEmail() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Bounce\",\"bounce\":{\"bounceType\":\"Permanent\",\"bounceSubType\":\"General\",\"bouncedRecipients\":[{\"emailAddress\":\"test@example.com\"}]}}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("test@example.com", result.get(0).getEmailAddress());
        assertEquals("Bounce", result.get(0).getType());
        assertEquals("Permanent", result.get(0).getSubType());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with transient bounce - should return empty list")
    void getBlacklistEmailRequests_withTransientBounce_shouldReturnEmptyList() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Bounce\",\"bounce\":{\"bounceType\":\"Transient\",\"bounceSubType\":\"General\",\"bouncedRecipients\":[{\"emailAddress\":\"test@example.com\"}]}}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with complaint notification - should return blacklist email")
    void getBlacklistEmailRequests_withComplaintNotification_shouldReturnBlacklistEmail() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Complaint\",\"complaint\":{\"complaintFeedbackType\":\"abuse\",\"complainedRecipients\":[{\"emailAddress\":\"complaint@example.com\"}]}}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("complaint@example.com", result.get(0).getEmailAddress());
        assertEquals("Complaint", result.get(0).getType());
        assertEquals("abuse", result.get(0).getSubType());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with null bounce object - should return empty list")
    void getBlacklistEmailRequests_withNullBounceObject_shouldReturnEmptyList() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Bounce\",\"bounce\":null}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with null bounced recipients - should return empty list")
    void getBlacklistEmailRequests_withNullBouncedRecipients_shouldReturnEmptyList() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Bounce\",\"bounce\":{\"bounceType\":\"Permanent\",\"bouncedRecipients\":null}}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with null recipient in list - should filter it out")
    void getBlacklistEmailRequests_withNullRecipientInList_shouldFilterItOut() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Bounce\",\"bounce\":{\"bounceType\":\"Permanent\",\"bouncedRecipients\":[null,{\"emailAddress\":\"test@example.com\"}]}}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("test@example.com", result.get(0).getEmailAddress());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with empty email address - should skip")
    void getBlacklistEmailRequests_withEmptyEmailAddress_shouldSkip() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Bounce\",\"bounce\":{\"bounceType\":\"Permanent\",\"bouncedRecipients\":[{\"emailAddress\":\"\"}]}}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with null email address - should skip")
    void getBlacklistEmailRequests_withNullEmailAddress_shouldSkip() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Bounce\",\"bounce\":{\"bounceType\":\"Permanent\",\"bouncedRecipients\":[{\"emailAddress\":null}]}}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with null complaint object - should return empty list")
    void getBlacklistEmailRequests_withNullComplaintObject_shouldReturnEmptyList() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Complaint\",\"complaint\":null}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with null complained recipients - should return empty list")
    void getBlacklistEmailRequests_withNullComplainedRecipients_shouldReturnEmptyList() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Complaint\",\"complaint\":{\"complainedRecipients\":null}}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with null complained recipient in list - should filter it out")
    void getBlacklistEmailRequests_withNullComplainedRecipientInList_shouldFilterItOut() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Complaint\",\"complaint\":{\"complainedRecipients\":[null,{\"emailAddress\":\"test@example.com\"}]}}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with invalid JSON - should throw IOException")
    void getBlacklistEmailRequests_withInvalidJSON_shouldThrowIOException() {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("invalid json {");

        // When & Then
        assertThrows(IOException.class, () -> processor.getBlacklistEmailRequests(sns, mockLogger));
    }

    @Test
    @DisplayName("getBlacklistEmailRequests - with multiple permanent bounces - should return all")
    void getBlacklistEmailRequests_withMultiplePermanentBounces_shouldReturnAll() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        String message = "{\"notificationType\":\"Bounce\",\"bounce\":{\"bounceType\":\"Permanent\",\"bouncedRecipients\":[{\"emailAddress\":\"test1@example.com\"},{\"emailAddress\":\"test2@example.com\"}]}}";
        sns.setMessage(message);

        // When
        List<BlacklistEmail> result = processor.getBlacklistEmailRequests(sns, mockLogger);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @SetEnvironmentVariable(key = "S3_BUCKET_NAME", value = "test-bucket")
    @SetEnvironmentVariable(key = "S3_LOCATION_KEY", value = "bouncebacks")
    @DisplayName("uploadToS3 - with valid parameters - should return S3 URL")
    void uploadToS3_withValidParameters_shouldReturnS3URL() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("test message");
        sns.setMessageId("test-message-id");

        try (MockedStatic<AmazonS3ClientBuilder> mockS3Builder = mockStatic(AmazonS3ClientBuilder.class)) {
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            AmazonS3 mockS3Client = mock(AmazonS3.class);
            
            mockS3Builder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);
            when(mockS3Client.putObject(anyString(), anyString(), anyString())).thenReturn(null);

            // When
            String result = processor.uploadToS3(sns, mockLogger);

            // Then
            assertNotNull(result);
            assertTrue(result.startsWith("s3://test-bucket/bouncebacks/"));
            assertTrue(result.endsWith("test-message-id.json"));
            verify(mockLogger, times(1)).log(anyString());
        }
    }

    @Test
    @SetEnvironmentVariable(key = "S3_BUCKET_NAME", value = "test-bucket")
    @DisplayName("uploadToS3 - with null S3_LOCATION_KEY - should use null prefix")
    void uploadToS3_withNullS3LocationKey_shouldUseNullPrefix() throws Exception {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("test message");
        sns.setMessageId("test-message-id");

        try (MockedStatic<AmazonS3ClientBuilder> mockS3Builder = mockStatic(AmazonS3ClientBuilder.class)) {
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            AmazonS3 mockS3Client = mock(AmazonS3.class);
            
            mockS3Builder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);
            when(mockS3Client.putObject(anyString(), anyString(), anyString())).thenReturn(null);

            // When
            String result = processor.uploadToS3(sns, mockLogger);

            // Then
            assertNotNull(result);
            assertTrue(result.contains("test-message-id.json"));
        }
    }

    @Test
    @DisplayName("uploadToS3 - with null S3_BUCKET_NAME - should throw Exception")
    void uploadToS3_withNullS3BucketName_shouldThrowException() {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("test message");
        sns.setMessageId("test-message-id");

        // When & Then
        Exception exception = assertThrows(Exception.class, () -> processor.uploadToS3(sns, mockLogger));
        assertEquals("S3 bucket name cannot be empty.", exception.getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "S3_BUCKET_NAME", value = "")
    @DisplayName("uploadToS3 - with empty S3_BUCKET_NAME - should throw Exception")
    void uploadToS3_withEmptyS3BucketName_shouldThrowException() {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("test message");
        sns.setMessageId("test-message-id");

        // When & Then
        Exception exception = assertThrows(Exception.class, () -> processor.uploadToS3(sns, mockLogger));
        assertEquals("S3 bucket name cannot be empty.", exception.getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "S3_BUCKET_NAME", value = "test-bucket")
    @SetEnvironmentVariable(key = "S3_LOCATION_KEY", value = "bouncebacks")
    @DisplayName("uploadToS3 - when S3 putObject fails - should rethrow exception")
    void uploadToS3_whenS3PutObjectFails_shouldRethrowException() {
        // Given
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("test message");
        sns.setMessageId("test-message-id");

        try (MockedStatic<AmazonS3ClientBuilder> mockS3Builder = mockStatic(AmazonS3ClientBuilder.class)) {
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            AmazonS3 mockS3Client = mock(AmazonS3.class);
            
            mockS3Builder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);
            
            AmazonServiceException s3Exception = new AmazonServiceException("S3 Error");
            when(mockS3Client.putObject(anyString(), anyString(), anyString())).thenThrow(s3Exception);

            // When & Then
            Exception exception = assertThrows(Exception.class, () -> processor.uploadToS3(sns, mockLogger));
            assertNotNull(exception);
        }
    }

    @Test
    @DisplayName("constructor - should create instance successfully")
    void constructor_shouldCreateInstanceSuccessfully() {
        // When
        Processor newProcessor = new Processor();

        // Then
        assertNotNull(newProcessor);
    }

    @Test
    @DisplayName("ObjectMapper field - should be initialized")
    void objectMapperField_shouldBeInitialized() throws Exception {
        // Given
        Field omField = Processor.class.getDeclaredField("om");
        omField.setAccessible(true);

        // When
        ObjectMapper om = (ObjectMapper) omField.get(null);

        // Then
        assertNotNull(om);
    }
}
