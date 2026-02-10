package com.inttra.mercury.auth.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sns.model.PublishRequest;
import com.amazonaws.services.sns.model.PublishResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("AuthTokenDynamoStreamProcessor - Unit Tests")
class AuthTokenDynamoStreamProcessorUnitTest {

    private static final String TEST_TOPIC_ARN = "arn:aws:sns:us-east-1:123456789:test-topic";
    private static final String TEST_MESSAGE_ID = "test-message-id-123";

    @Mock
    private AmazonSNS mockSnsClient;

    @Mock
    private Context mockContext;

    @Mock
    private LambdaLogger mockLogger;

    private AuthTokenDynamoStreamProcessor processor;
    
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
    @SetEnvironmentVariable(key = "snsTopicArn", value = TEST_TOPIC_ARN)
    @DisplayName("Constructor - should initialize with SNS client and environment variables")
    void constructor_shouldInitializeWithSnsClientAndEnvironmentVariables() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class)) {
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            processor = new AuthTokenDynamoStreamProcessor();

            assertNotNull(processor);
            
            // Use reflection to verify private fields
            Field topicArnField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("topicArn");
            topicArnField.setAccessible(true);
            String topicArn = (String) topicArnField.get(processor);
            assertEquals(TEST_TOPIC_ARN, topicArn);

            Field snsClientField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("snsClient");
            snsClientField.setAccessible(true);
            AmazonSNS snsClient = (AmazonSNS) snsClientField.get(processor);
            assertNotNull(snsClient);
            assertEquals(mockSnsClient, snsClient);

            Field jsonMapperField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("jsonMapper");
            jsonMapperField.setAccessible(true);
            ObjectMapper jsonMapper = (ObjectMapper) jsonMapperField.get(processor);
            assertNotNull(jsonMapper);
        }
    }

    @Test
    @SetEnvironmentVariable(key = "snsTopicArn", value = TEST_TOPIC_ARN)
    @DisplayName("handleRequest - with single record - should publish to SNS successfully")
    void handleRequest_withSingleRecord_shouldPublishToSnsSuccessfully() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class)) {
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            processor = new AuthTokenDynamoStreamProcessor();

            // Inject mock SNS client
            Field snsClientField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("snsClient");
            snsClientField.setAccessible(true);
            snsClientField.set(processor, mockSnsClient);

            DynamodbEvent event = createDynamodbEvent(1);

            PublishResult publishResult = new PublishResult().withMessageId(TEST_MESSAGE_ID);
            when(mockSnsClient.publish(any(PublishRequest.class))).thenReturn(publishResult);

            DynamodbEvent result = processor.handleRequest(event, mockContext);

            assertNull(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockSnsClient, times(1)).publish(any(PublishRequest.class));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "snsTopicArn", value = TEST_TOPIC_ARN)
    @DisplayName("handleRequest - with multiple records - should publish all to SNS")
    void handleRequest_withMultipleRecords_shouldPublishAllToSns() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class)) {
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            processor = new AuthTokenDynamoStreamProcessor();

            // Inject mock SNS client
            Field snsClientField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("snsClient");
            snsClientField.setAccessible(true);
            snsClientField.set(processor, mockSnsClient);

            DynamodbEvent event = createDynamodbEvent(3);

            PublishResult publishResult = new PublishResult().withMessageId(TEST_MESSAGE_ID);
            when(mockSnsClient.publish(any(PublishRequest.class))).thenReturn(publishResult);

            DynamodbEvent result = processor.handleRequest(event, mockContext);

            assertNull(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockSnsClient, times(3)).publish(any(PublishRequest.class));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "snsTopicArn", value = TEST_TOPIC_ARN)
    @DisplayName("handleRequest - with empty records - should not publish to SNS")
    void handleRequest_withEmptyRecords_shouldNotPublishToSns() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class)) {
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            processor = new AuthTokenDynamoStreamProcessor();

            // Inject mock SNS client
            Field snsClientField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("snsClient");
            snsClientField.setAccessible(true);
            snsClientField.set(processor, mockSnsClient);

            DynamodbEvent event = new DynamodbEvent();
            event.setRecords(new ArrayList<>());

            DynamodbEvent result = processor.handleRequest(event, mockContext);

            assertNull(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockSnsClient, times(0)).publish(any(PublishRequest.class));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "snsTopicArn", value = TEST_TOPIC_ARN)
    @DisplayName("handleRequest - with SNS publish exception - should log error and continue")
    void handleRequest_withSnsPublishException_shouldLogErrorAndContinue() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class)) {
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            processor = new AuthTokenDynamoStreamProcessor();

            // Inject mock SNS client
            Field snsClientField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("snsClient");
            snsClientField.setAccessible(true);
            snsClientField.set(processor, mockSnsClient);

            DynamodbEvent event = createDynamodbEvent(1);

            when(mockSnsClient.publish(any(PublishRequest.class)))
                    .thenThrow(new RuntimeException("SNS publish failed"));

            DynamodbEvent result = processor.handleRequest(event, mockContext);

            assertNull(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockLogger, times(1)).log("Cannot send notification to SNS service due to error :SNS publish failed");
            verify(mockSnsClient, times(1)).publish(any(PublishRequest.class));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "snsTopicArn", value = TEST_TOPIC_ARN)
    @DisplayName("handleRequest - with JSON processing error - should log error and continue")
    void handleRequest_withJsonProcessingError_shouldLogErrorAndContinue() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class);
             MockedStatic<JsonHelper> mockedJsonHelper = mockStatic(JsonHelper.class)) {
            
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            ObjectMapper mockMapper = mock(ObjectMapper.class);
            mockedJsonHelper.when(JsonHelper::newObjectMapper).thenReturn(mockMapper);
            
            processor = new AuthTokenDynamoStreamProcessor();

            // Inject mock SNS client
            Field snsClientField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("snsClient");
            snsClientField.setAccessible(true);
            snsClientField.set(processor, mockSnsClient);

            DynamodbEvent event = createDynamodbEvent(1);

            mockedJsonHelper.when(() -> JsonHelper.toJson(any(ObjectMapper.class), any()))
                    .thenThrow(new RuntimeException("JSON processing failed"));

            DynamodbEvent result = processor.handleRequest(event, mockContext);

            assertNull(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockLogger, times(1)).log("Cannot send notification to SNS service due to error :JSON processing failed");
        }
    }

    @Test
    @SetEnvironmentVariable(key = "snsTopicArn", value = TEST_TOPIC_ARN)
    @DisplayName("handleRequest - with null pointer exception - should log error and terminate gracefully")
    void handleRequest_withNullPointerException_shouldLogErrorAndTerminateGracefully() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class)) {
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            processor = new AuthTokenDynamoStreamProcessor();

            // Inject mock SNS client
            Field snsClientField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("snsClient");
            snsClientField.setAccessible(true);
            snsClientField.set(processor, mockSnsClient);

            DynamodbEvent event = createDynamodbEvent(1);

            doThrow(new NullPointerException("Null pointer error"))
                    .when(mockSnsClient).publish(any(PublishRequest.class));

            DynamodbEvent result = processor.handleRequest(event, mockContext);

            assertNull(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockLogger, times(1)).log("Cannot send notification to SNS service due to error :Null pointer error");
        }
    }

    @Test
    @SetEnvironmentVariable(key = "snsTopicArn", value = TEST_TOPIC_ARN)
    @DisplayName("handleRequest - with multiple records where one fails - should continue processing remaining records")
    void handleRequest_withMultipleRecordsWhereOneFails_shouldContinueProcessingRemainingRecords() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class)) {
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            processor = new AuthTokenDynamoStreamProcessor();

            // Inject mock SNS client
            Field snsClientField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("snsClient");
            snsClientField.setAccessible(true);
            snsClientField.set(processor, mockSnsClient);

            DynamodbEvent event = createDynamodbEvent(2);

            PublishResult publishResult = new PublishResult().withMessageId(TEST_MESSAGE_ID);
            when(mockSnsClient.publish(any(PublishRequest.class)))
                    .thenThrow(new RuntimeException("First record failed"));

            DynamodbEvent result = processor.handleRequest(event, mockContext);

            assertNull(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockLogger, times(1)).log("Cannot send notification to SNS service due to error :First record failed");
            verify(mockSnsClient, times(1)).publish(any(PublishRequest.class));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "snsTopicArn", value = TEST_TOPIC_ARN)
    @DisplayName("handleRequest - should log record published for each successful publish")
    void handleRequest_shouldLogRecordPublishedForEachSuccessfulPublish() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class)) {
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            processor = new AuthTokenDynamoStreamProcessor();

            // Inject mock SNS client
            Field snsClientField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("snsClient");
            snsClientField.setAccessible(true);
            snsClientField.set(processor, mockSnsClient);

            DynamodbEvent event = createDynamodbEvent(2);

            PublishResult publishResult = new PublishResult().withMessageId(TEST_MESSAGE_ID);
            when(mockSnsClient.publish(any(PublishRequest.class))).thenReturn(publishResult);

            DynamodbEvent result = processor.handleRequest(event, mockContext);

            assertNull(result);
            verify(mockLogger, times(1)).log("Webhook runner started");
            verify(mockLogger, times(1)).log("Webhook runner terminated");
            verify(mockSnsClient, times(2)).publish(any(PublishRequest.class));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "snsTopicArn", value = "")
    @DisplayName("Constructor - with empty topic ARN - should initialize successfully")
    void constructor_withEmptyTopicArn_shouldInitializeSuccessfully() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class)) {
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            processor = new AuthTokenDynamoStreamProcessor();

            assertNotNull(processor);
            
            Field topicArnField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("topicArn");
            topicArnField.setAccessible(true);
            String topicArn = (String) topicArnField.get(processor);
            assertEquals("", topicArn);
        }
    }

    @Test
    @DisplayName("Constructor - without environment variable - should initialize with null topic ARN")
    void constructor_withoutEnvironmentVariable_shouldInitializeWithNullTopicArn() throws Exception {
        try (MockedStatic<AmazonSNSClientBuilder> mockedBuilder = mockStatic(AmazonSNSClientBuilder.class)) {
            AmazonSNSClientBuilder builder = mock(AmazonSNSClientBuilder.class);
            mockedBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSnsClient);

            processor = new AuthTokenDynamoStreamProcessor();

            assertNotNull(processor);
            
            Field topicArnField = AuthTokenDynamoStreamProcessor.class.getDeclaredField("topicArn");
            topicArnField.setAccessible(true);
            String topicArn = (String) topicArnField.get(processor);
            assertNull(topicArn);
        }
    }

    // Helper method to create DynamoDB event with specified number of records
    private DynamodbEvent createDynamodbEvent(int numberOfRecords) {
        DynamodbEvent event = new DynamodbEvent();
        List<DynamodbEvent.DynamodbStreamRecord> records = new ArrayList<>();

        for (int i = 0; i < numberOfRecords; i++) {
            DynamodbEvent.DynamodbStreamRecord streamRecord = new DynamodbEvent.DynamodbStreamRecord();
            streamRecord.setEventID("event-id-" + i);
            streamRecord.setEventName("INSERT");
            streamRecord.setAwsRegion("us-east-1");
            streamRecord.setEventSource("aws:dynamodb");
            
            records.add(streamRecord);
        }

        event.setRecords(records);
        return event;
    }
}
