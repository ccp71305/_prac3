package com.inttra.mercury.auth.lambda;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.util.JsonSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("AuthTokenSQStoS3Processor - Unit Tests")
class AuthTokenSQStoS3ProcessorUnitTest {

    private static final String TEST_S3_BUCKET_NAME = "test-auth-tokens-bucket";
    private static final String TEST_HASH_KEY = "test-hash-key-12345";
    private static final String TEST_SNS_MESSAGE = "{\"eventID\":\"test-event-id\"}";
    private static final String TEST_DYNAMO_RECORD = "{\"dynamodb\":{\"Keys\":{\"hashKey\":{\"S\":\"test-key\"}}}}";

    @Mock
    private AmazonS3 mockS3Client;

    @Mock
    private Context mockContext;

    @Mock
    private LambdaLogger mockLogger;

    private AuthTokenSQStoS3Processor processor;
    
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        when(mockContext.getLogger()).thenReturn(mockLogger);
    }
    
    @AfterEach
    void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = TEST_S3_BUCKET_NAME)
    @DisplayName("Constructor - should initialize with S3 client and environment variables")
    void constructor_shouldInitializeWithS3ClientAndEnvironmentVariables() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class)) {
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            assertNotNull(processor);
            
            // Use reflection to verify private fields
            Field s3BucketNameField = AuthTokenSQStoS3Processor.class.getDeclaredField("s3BucketName");
            s3BucketNameField.setAccessible(true);
            String s3BucketName = (String) s3BucketNameField.get(processor);
            assertEquals(TEST_S3_BUCKET_NAME, s3BucketName);

            Field s3Field = AuthTokenSQStoS3Processor.class.getDeclaredField("s3");
            s3Field.setAccessible(true);
            AmazonS3 s3Client = (AmazonS3) s3Field.get(processor);
            assertNotNull(s3Client);
            assertEquals(mockS3Client, s3Client);

            Field objectMapperField = AuthTokenSQStoS3Processor.class.getDeclaredField("objectMapper");
            objectMapperField.setAccessible(true);
            ObjectMapper objectMapper = (ObjectMapper) objectMapperField.get(processor);
            assertNotNull(objectMapper);
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = TEST_S3_BUCKET_NAME)
    @DisplayName("handle - with single SQS message - should process and write to S3")
    void handle_withSingleSqsMessage_shouldProcessAndWriteToS3() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class);
             MockedStatic<JsonSupport> mockedJsonSupport = mockStatic(JsonSupport.class)) {
            
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            // Inject mock S3 client
            Field s3Field = AuthTokenSQStoS3Processor.class.getDeclaredField("s3");
            s3Field.setAccessible(true);
            s3Field.set(processor, mockS3Client);

            SQSEvent event = createSqsEvent(1);
            
            SNSEvent.SNS mockSns = mock(SNSEvent.SNS.class);
            when(mockSns.getMessage()).thenReturn(TEST_DYNAMO_RECORD);
            
            DynamodbEvent.DynamodbStreamRecord mockDynamoRecord = createMockDynamoRecord(TEST_HASH_KEY);
            
            mockedJsonSupport.when(() -> JsonSupport.fromJson(any(ObjectMapper.class), anyString(), eq(SNSEvent.SNS.class)))
                    .thenReturn(mockSns);
            mockedJsonSupport.when(() -> JsonSupport.fromJson(any(ObjectMapper.class), anyString(), eq(DynamodbEvent.DynamodbStreamRecord.class)))
                    .thenReturn(mockDynamoRecord);

            PutObjectResult putResult = new PutObjectResult();
            when(mockS3Client.putObject(anyString(), anyString(), anyString())).thenReturn(putResult);

            boolean result = processor.handle(event, mockContext);

            assertTrue(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockS3Client, times(1)).putObject(anyString(), anyString(), anyString());
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = TEST_S3_BUCKET_NAME)
    @DisplayName("handle - with multiple SQS messages - should process all and write to S3")
    void handle_withMultipleSqsMessages_shouldProcessAllAndWriteToS3() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class);
             MockedStatic<JsonSupport> mockedJsonSupport = mockStatic(JsonSupport.class)) {
            
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            // Inject mock S3 client
            Field s3Field = AuthTokenSQStoS3Processor.class.getDeclaredField("s3");
            s3Field.setAccessible(true);
            s3Field.set(processor, mockS3Client);

            SQSEvent event = createSqsEvent(3);
            
            SNSEvent.SNS mockSns = mock(SNSEvent.SNS.class);
            when(mockSns.getMessage()).thenReturn(TEST_DYNAMO_RECORD);
            
            DynamodbEvent.DynamodbStreamRecord mockDynamoRecord = createMockDynamoRecord(TEST_HASH_KEY);
            
            mockedJsonSupport.when(() -> JsonSupport.fromJson(any(ObjectMapper.class), anyString(), eq(SNSEvent.SNS.class)))
                    .thenReturn(mockSns);
            mockedJsonSupport.when(() -> JsonSupport.fromJson(any(ObjectMapper.class), anyString(), eq(DynamodbEvent.DynamodbStreamRecord.class)))
                    .thenReturn(mockDynamoRecord);

            PutObjectResult putResult = new PutObjectResult();
            when(mockS3Client.putObject(anyString(), anyString(), anyString())).thenReturn(putResult);

            boolean result = processor.handle(event, mockContext);

            assertTrue(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockS3Client, times(3)).putObject(anyString(), anyString(), anyString());
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = TEST_S3_BUCKET_NAME)
    @DisplayName("handle - with empty SQS messages - should complete without processing")
    void handle_withEmptySqsMessages_shouldCompleteWithoutProcessing() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class)) {
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            // Inject mock S3 client
            Field s3Field = AuthTokenSQStoS3Processor.class.getDeclaredField("s3");
            s3Field.setAccessible(true);
            s3Field.set(processor, mockS3Client);

            SQSEvent event = new SQSEvent();
            event.setRecords(new ArrayList<>());

            boolean result = processor.handle(event, mockContext);

            assertTrue(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockS3Client, times(0)).putObject(anyString(), anyString(), anyString());
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = TEST_S3_BUCKET_NAME)
    @DisplayName("handle - with processing exception - should log error and continue")
    void handle_withProcessingException_shouldLogErrorAndContinue() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class);
             MockedStatic<JsonSupport> mockedJsonSupport = mockStatic(JsonSupport.class)) {
            
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            // Inject mock S3 client
            Field s3Field = AuthTokenSQStoS3Processor.class.getDeclaredField("s3");
            s3Field.setAccessible(true);
            s3Field.set(processor, mockS3Client);

            SQSEvent event = createSqsEvent(1);
            
            mockedJsonSupport.when(() -> JsonSupport.fromJson(any(ObjectMapper.class), anyString(), eq(SNSEvent.SNS.class)))
                    .thenThrow(new RuntimeException("JSON parsing failed"));

            boolean result = processor.handle(event, mockContext);

            assertTrue(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = TEST_S3_BUCKET_NAME)
    @DisplayName("handle - with S3 write failure - should log error and continue")
    void handle_withS3WriteFailure_shouldLogErrorAndContinue() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class);
             MockedStatic<JsonSupport> mockedJsonSupport = mockStatic(JsonSupport.class)) {
            
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            // Inject mock S3 client
            Field s3Field = AuthTokenSQStoS3Processor.class.getDeclaredField("s3");
            s3Field.setAccessible(true);
            s3Field.set(processor, mockS3Client);

            SQSEvent event = createSqsEvent(1);
            
            SNSEvent.SNS mockSns = mock(SNSEvent.SNS.class);
            when(mockSns.getMessage()).thenReturn(TEST_DYNAMO_RECORD);
            
            DynamodbEvent.DynamodbStreamRecord mockDynamoRecord = createMockDynamoRecord(TEST_HASH_KEY);
            
            mockedJsonSupport.when(() -> JsonSupport.fromJson(any(ObjectMapper.class), anyString(), eq(SNSEvent.SNS.class)))
                    .thenReturn(mockSns);
            mockedJsonSupport.when(() -> JsonSupport.fromJson(any(ObjectMapper.class), anyString(), eq(DynamodbEvent.DynamodbStreamRecord.class)))
                    .thenReturn(mockDynamoRecord);

            when(mockS3Client.putObject(anyString(), anyString(), anyString()))
                    .thenThrow(new RuntimeException("S3 write failed"));

            boolean result = processor.handle(event, mockContext);

            assertTrue(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = TEST_S3_BUCKET_NAME)
    @DisplayName("writeToS3 - with valid inputs - should write to S3 and return URL")
    void writeToS3_withValidInputs_shouldWriteToS3AndReturnUrl() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class)) {
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            // Inject mock S3 client
            Field s3Field = AuthTokenSQStoS3Processor.class.getDeclaredField("s3");
            s3Field.setAccessible(true);
            s3Field.set(processor, mockS3Client);

            PutObjectResult putResult = new PutObjectResult();
            when(mockS3Client.putObject(anyString(), anyString(), anyString())).thenReturn(putResult);

            String result = processor.writeToS3(TEST_HASH_KEY, TEST_DYNAMO_RECORD);

            assertNotNull(result);
            assertTrue(result.startsWith("s3://"));
            assertTrue(result.contains(TEST_S3_BUCKET_NAME));
            assertTrue(result.contains(TEST_HASH_KEY));
            verify(mockS3Client, times(1)).putObject(eq(TEST_S3_BUCKET_NAME), anyString(), eq(TEST_DYNAMO_RECORD));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = TEST_S3_BUCKET_NAME)
    @DisplayName("writeToS3 - should include date prefix in S3 key")
    void writeToS3_shouldIncludeDatePrefixInS3Key() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class)) {
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            // Inject mock S3 client
            Field s3Field = AuthTokenSQStoS3Processor.class.getDeclaredField("s3");
            s3Field.setAccessible(true);
            s3Field.set(processor, mockS3Client);

            PutObjectResult putResult = new PutObjectResult();
            when(mockS3Client.putObject(anyString(), anyString(), anyString())).thenReturn(putResult);

            String expectedDatePrefix = new SimpleDateFormat("yyyy/MM/dd").format(new Date());

            String result = processor.writeToS3(TEST_HASH_KEY, TEST_DYNAMO_RECORD);

            assertNotNull(result);
            assertTrue(result.contains(expectedDatePrefix));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = TEST_S3_BUCKET_NAME)
    @DisplayName("getDate - private method - should return current date in yyyy/MM/dd format")
    void getDate_privateMethod_shouldReturnCurrentDateInCorrectFormat() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class)) {
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            // Use reflection to test private method
            Method getDateMethod = AuthTokenSQStoS3Processor.class.getDeclaredMethod("getDate");
            getDateMethod.setAccessible(true);
            String result = (String) getDateMethod.invoke(processor);

            assertNotNull(result);
            // Verify format yyyy/MM/dd
            assertTrue(result.matches("\\d{4}/\\d{2}/\\d{2}"));
            
            String expectedDate = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            assertEquals(expectedDate, result);
        }
    }

    @Test
    @DisplayName("extractDynamoDbRecord - with valid SNS - should return DynamoDB record")
    void extractDynamoDbRecord_withValidSns_shouldReturnDynamoDbRecord() throws Exception {
        try (MockedStatic<JsonSupport> mockedJsonSupport = mockStatic(JsonSupport.class)) {
            ObjectMapper objectMapper = JsonHelper.newObjectMapper();
            SNSEvent.SNS mockSns = mock(SNSEvent.SNS.class);
            when(mockSns.getMessage()).thenReturn(TEST_DYNAMO_RECORD);
            
            DynamodbEvent.DynamodbStreamRecord expectedRecord = createMockDynamoRecord(TEST_HASH_KEY);
            
            mockedJsonSupport.when(() -> JsonSupport.fromJson(any(ObjectMapper.class), eq(TEST_DYNAMO_RECORD), eq(DynamodbEvent.DynamodbStreamRecord.class)))
                    .thenReturn(expectedRecord);

            DynamodbEvent.DynamodbStreamRecord result = AuthTokenSQStoS3Processor.extractDynamoDbRecord(objectMapper, mockSns);

            assertNotNull(result);
            assertEquals(expectedRecord, result);
        }
    }

    @Test
    @DisplayName("extractSns - with valid SQS message - should return SNS event")
    void extractSns_withValidSqsMessage_shouldReturnSnsEvent() throws Exception {
        try (MockedStatic<JsonSupport> mockedJsonSupport = mockStatic(JsonSupport.class)) {
            ObjectMapper objectMapper = JsonHelper.newObjectMapper();
            SQSEvent.SQSMessage sqsMessage = new SQSEvent.SQSMessage();
            sqsMessage.setBody(TEST_SNS_MESSAGE);
            
            SNSEvent.SNS expectedSns = mock(SNSEvent.SNS.class);
            
            mockedJsonSupport.when(() -> JsonSupport.fromJson(any(ObjectMapper.class), eq(TEST_SNS_MESSAGE), eq(SNSEvent.SNS.class)))
                    .thenReturn(expectedSns);

            SNSEvent.SNS result = AuthTokenSQStoS3Processor.extractSns(objectMapper, sqsMessage);

            assertNotNull(result);
            assertEquals(expectedSns, result);
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = "")
    @DisplayName("Constructor - with empty bucket name - should initialize successfully")
    void constructor_withEmptyBucketName_shouldInitializeSuccessfully() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class)) {
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            assertNotNull(processor);
            
            Field s3BucketNameField = AuthTokenSQStoS3Processor.class.getDeclaredField("s3BucketName");
            s3BucketNameField.setAccessible(true);
            String s3BucketName = (String) s3BucketNameField.get(processor);
            assertEquals("", s3BucketName);
        }
    }

    @Test
    @DisplayName("Constructor - without environment variable - should initialize with null bucket name")
    void constructor_withoutEnvironmentVariable_shouldInitializeWithNullBucketName() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class)) {
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            assertNotNull(processor);
            
            Field s3BucketNameField = AuthTokenSQStoS3Processor.class.getDeclaredField("s3BucketName");
            s3BucketNameField.setAccessible(true);
            String s3BucketName = (String) s3BucketNameField.get(processor);
            // Will be null if environment variable is not set
            assertTrue(s3BucketName == null || s3BucketName.isEmpty());
        }
    }

    @Test
    @SetEnvironmentVariable(key = "s3BucketName", value = TEST_S3_BUCKET_NAME)
    @DisplayName("handle - with null pointer exception - should log error and return true")
    void handle_withNullPointerException_shouldLogErrorAndReturnTrue() throws Exception {
        try (MockedStatic<AmazonS3ClientBuilder> mockedBuilder = mockStatic(AmazonS3ClientBuilder.class);
             MockedStatic<JsonSupport> mockedJsonSupport = mockStatic(JsonSupport.class)) {
            
            AmazonS3ClientBuilder builder = mock(AmazonS3ClientBuilder.class);
            mockedBuilder.when(AmazonS3ClientBuilder::standard).thenReturn(builder);
            when(builder.build()).thenReturn(mockS3Client);

            processor = new AuthTokenSQStoS3Processor();

            // Inject mock S3 client
            Field s3Field = AuthTokenSQStoS3Processor.class.getDeclaredField("s3");
            s3Field.setAccessible(true);
            s3Field.set(processor, mockS3Client);

            SQSEvent event = createSqsEvent(1);
            
            mockedJsonSupport.when(() -> JsonSupport.fromJson(any(ObjectMapper.class), anyString(), any()))
                    .thenThrow(new NullPointerException("NPE in processing"));

            boolean result = processor.handle(event, mockContext);

            assertTrue(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
        }
    }

    // Helper method to create SQS event with specified number of messages
    private SQSEvent createSqsEvent(int numberOfMessages) {
        SQSEvent event = new SQSEvent();
        List<SQSEvent.SQSMessage> messages = new ArrayList<>();

        for (int i = 0; i < numberOfMessages; i++) {
            SQSEvent.SQSMessage message = new SQSEvent.SQSMessage();
            message.setMessageId("message-id-" + i);
            message.setBody("{\"Message\":\"Test SNS message " + i + "\"}");
            message.setReceiptHandle("receipt-handle-" + i);
            messages.add(message);
        }

        event.setRecords(messages);
        return event;
    }

    // Helper method to create mock DynamoDB record
    private DynamodbEvent.DynamodbStreamRecord createMockDynamoRecord(String hashKey) {
        DynamodbEvent.DynamodbStreamRecord record = mock(DynamodbEvent.DynamodbStreamRecord.class);
        
        com.amazonaws.services.dynamodbv2.model.StreamRecord streamRecord = 
                new com.amazonaws.services.dynamodbv2.model.StreamRecord();
        
        Map<String, AttributeValue> keys = new HashMap<>();
        AttributeValue keyValue = new AttributeValue();
        keyValue.setS(hashKey);
        keys.put("hashKey", keyValue);
        streamRecord.setKeys(keys);
        
        when(record.getDynamodb()).thenReturn(streamRecord);
        
        return record;
    }
}
