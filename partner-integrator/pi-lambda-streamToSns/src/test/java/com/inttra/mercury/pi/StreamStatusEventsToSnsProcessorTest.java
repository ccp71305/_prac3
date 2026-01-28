package com.inttra.mercury.pi;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.dynamodbv2.model.StreamRecord;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StreamStatusEventsToSnsProcessor Tests")
class StreamStatusEventsToSnsProcessorTest {

    private static final String TEST_TOPIC_ARN = "arn:aws:sns:us-east-1:123456789012:test-topic";
    private static final String TEST_ALL_EVENTS_TOPIC_ARN = "arn:aws:sns:us-east-1:123456789012:all-events-topic";

    @Mock
    private Context context;

    @Mock
    private LambdaLogger logger;

    @Mock
    private AmazonSNS snsClient;

    private StreamStatusEventsToSnsProcessor processor;

    private void injectSnsClient(StreamStatusEventsToSnsProcessor processor) throws Exception {
        Field snsClientField = StreamStatusEventsToSnsProcessor.class.getDeclaredField("snsClient");
        snsClientField.setAccessible(true);
        snsClientField.set(processor, snsClient);
    }

    @Test
    @DisplayName("Constructor should initialize successfully with valid topic ARNs")
    void shouldInitializeWithValidTopicArns() {
        processor = new StreamStatusEventsToSnsProcessor();
        assertNotNull(processor);
    }

    @Test
    @DisplayName("Should publish INSERT operation to both topics")
    void shouldPublishInsertOperationToBothTopics() throws Exception {
        // Given
        when(context.getLogger()).thenReturn(logger);
        processor = new StreamStatusEventsToSnsProcessor();
        injectSnsClient(processor);
        DynamodbEvent event = createDynamodbEvent(OperationType.INSERT);

        // When
        DynamodbEvent result = processor.handleRequest(event, context);

        // Then
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor started"));
        verify(logger, atLeastOnce()).log(contains("Record to publish"));
        verify(logger, atLeastOnce()).log(contains("Record Published"));
        verify(logger, atLeastOnce()).log(contains(TEST_TOPIC_ARN));
        verify(logger, atLeastOnce()).log(contains(TEST_ALL_EVENTS_TOPIC_ARN));
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor ended"));

        // Should publish twice (once to each topic)
        verify(snsClient, times(2)).publish(any(PublishRequest.class));

        ArgumentCaptor<PublishRequest> publishRequestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(snsClient, times(2)).publish(publishRequestCaptor.capture());

        List<PublishRequest> publishRequests = publishRequestCaptor.getAllValues();
        assertEquals(2, publishRequests.size());
        
        // Verify first publish to primary topic
        assertEquals(TEST_TOPIC_ARN, publishRequests.get(0).getTopicArn());
        assertTrue(publishRequests.get(0).getMessage().contains("INSERT"));
        
        // Verify second publish to all events topic
        assertEquals(TEST_ALL_EVENTS_TOPIC_ARN, publishRequests.get(1).getTopicArn());
        assertTrue(publishRequests.get(1).getMessage().contains("INSERT"));

        assertNull(result);
    }

    @Test
    @DisplayName("Should publish REMOVE operation to both topics")
    void shouldPublishRemoveOperationToBothTopics() throws Exception {
        // Given
        when(context.getLogger()).thenReturn(logger);
        processor = new StreamStatusEventsToSnsProcessor();
        injectSnsClient(processor);
        DynamodbEvent event = createDynamodbEvent(OperationType.REMOVE);

        // When
        DynamodbEvent result = processor.handleRequest(event, context);

        // Then
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor started"));
        verify(logger, atLeastOnce()).log(contains("Record to publish"));
        verify(logger, atLeastOnce()).log(contains("Record Published"));
        verify(logger, atLeastOnce()).log(contains(TEST_TOPIC_ARN));
        verify(logger, atLeastOnce()).log(contains(TEST_ALL_EVENTS_TOPIC_ARN));
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor ended"));

        // Should publish twice (once to each topic)
        verify(snsClient, times(2)).publish(any(PublishRequest.class));

        ArgumentCaptor<PublishRequest> publishRequestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(snsClient, times(2)).publish(publishRequestCaptor.capture());

        List<PublishRequest> publishRequests = publishRequestCaptor.getAllValues();
        assertEquals(2, publishRequests.size());
        
        assertEquals(TEST_TOPIC_ARN, publishRequests.get(0).getTopicArn());
        assertTrue(publishRequests.get(0).getMessage().contains("REMOVE"));
        
        assertEquals(TEST_ALL_EVENTS_TOPIC_ARN, publishRequests.get(1).getTopicArn());
        assertTrue(publishRequests.get(1).getMessage().contains("REMOVE"));

        assertNull(result);
    }

    @Test
    @DisplayName("Should publish MODIFY operation only to all events topic")
    void shouldPublishModifyOperationOnlyToAllEventsTopic() throws Exception {
        // Given
        when(context.getLogger()).thenReturn(logger);
        processor = new StreamStatusEventsToSnsProcessor();
        injectSnsClient(processor);
        DynamodbEvent event = createDynamodbEvent(OperationType.MODIFY);

        // When
        DynamodbEvent result = processor.handleRequest(event, context);

        // Then
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor started"));
        verify(logger, atLeastOnce()).log(contains("Record to publish"));
        verify(logger, atLeastOnce()).log(contains("Record Published: to " + TEST_ALL_EVENTS_TOPIC_ARN));
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor ended"));

        // Should publish only once (to all events topic)
        verify(snsClient, times(1)).publish(any(PublishRequest.class));

        ArgumentCaptor<PublishRequest> publishRequestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(snsClient).publish(publishRequestCaptor.capture());

        PublishRequest publishRequest = publishRequestCaptor.getValue();
        assertEquals(TEST_ALL_EVENTS_TOPIC_ARN, publishRequest.getTopicArn());
        assertTrue(publishRequest.getMessage().contains("MODIFY"));

        assertNull(result);
    }

    @Test
    @DisplayName("Should process multiple records with different operation types")
    void shouldProcessMultipleRecordsWithDifferentOperations() throws Exception {
        // Given
        when(context.getLogger()).thenReturn(logger);
        processor = new StreamStatusEventsToSnsProcessor();
        injectSnsClient(processor);
        DynamodbEvent event = new DynamodbEvent();
        List<DynamodbEvent.DynamodbStreamRecord> records = new ArrayList<>();
        
        records.add(createDynamodbStreamRecord(OperationType.INSERT, "key1"));
        records.add(createDynamodbStreamRecord(OperationType.MODIFY, "key2"));
        records.add(createDynamodbStreamRecord(OperationType.REMOVE, "key3"));
        records.add(createDynamodbStreamRecord(OperationType.INSERT, "key4"));
        
        event.setRecords(records);

        // When
        DynamodbEvent result = processor.handleRequest(event, context);

        // Then
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor started"));
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor ended"));

        // INSERT: 2 publishes, MODIFY: 1 publish, REMOVE: 2 publishes, INSERT: 2 publishes = 7 total
        verify(snsClient, times(7)).publish(any(PublishRequest.class));

        assertNull(result);
    }

    @Test
    @DisplayName("Should handle empty records list gracefully")
    void shouldHandleEmptyRecordsGracefully() throws Exception {
        // Given
        when(context.getLogger()).thenReturn(logger);
        processor = new StreamStatusEventsToSnsProcessor();
        injectSnsClient(processor);
        DynamodbEvent event = new DynamodbEvent();
        event.setRecords(new ArrayList<>());

        // When
        DynamodbEvent result = processor.handleRequest(event, context);

        // Then
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor started"));
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor ended"));

        verify(snsClient, never()).publish(any(PublishRequest.class));

        assertNull(result);
    }

    @Test
    @DisplayName("Should handle SNS publish exception and log error")
    void shouldHandleSnsPublishException() throws Exception {
        // Given
        when(context.getLogger()).thenReturn(logger);
        processor = new StreamStatusEventsToSnsProcessor();
        injectSnsClient(processor);
        when(snsClient.publish(any(PublishRequest.class)))
                .thenThrow(new RuntimeException("SNS publish failed"));

        DynamodbEvent event = createDynamodbEvent(OperationType.INSERT);

        // When
        DynamodbEvent result = processor.handleRequest(event, context);

        // Then
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor started"));
        verify(logger, atLeastOnce()).log(contains("Cannot send notification to SNS service due to error"));
        verify(logger, atLeastOnce()).log(contains("SNS publish failed"));
        verify(logger, atLeastOnce()).log(contains("DynamoDB Stream to SNS processor ended"));

        assertNull(result);
    }

    @Test
    @DisplayName("Should serialize DynamoDB record to JSON in SNS message")
    void shouldSerializeRecordToJsonInMessage() throws Exception {
        // Given
        when(context.getLogger()).thenReturn(logger);
        processor = new StreamStatusEventsToSnsProcessor();
        injectSnsClient(processor);
        DynamodbEvent event = createDynamodbEvent(OperationType.INSERT);

        // When
        processor.handleRequest(event, context);

        // Then
        ArgumentCaptor<PublishRequest> publishRequestCaptor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(snsClient, times(2)).publish(publishRequestCaptor.capture());

        List<PublishRequest> publishRequests = publishRequestCaptor.getAllValues();
        
        for (PublishRequest request : publishRequests) {
            String message = request.getMessage();
            assertNotNull(message);
            assertTrue(message.contains("eventName"));
            assertTrue(message.contains("INSERT"));
            assertTrue(message.contains("dynamodb"));
        }
    }

    // Helper methods

    private DynamodbEvent createDynamodbEvent(OperationType operationType) {
        DynamodbEvent event = new DynamodbEvent();
        List<DynamodbEvent.DynamodbStreamRecord> records = new ArrayList<>();
        records.add(createDynamodbStreamRecord(operationType, "testKey"));
        event.setRecords(records);
        return event;
    }

    private DynamodbEvent.DynamodbStreamRecord createDynamodbStreamRecord(OperationType operationType, String keyValue) {
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        record.setEventName(operationType.name());

        StreamRecord streamRecord = new StreamRecord();
        Map<String, AttributeValue> keys = new HashMap<>();
        keys.put("id", new AttributeValue(keyValue));
        streamRecord.setKeys(keys);

        Map<String, AttributeValue> newImage = new HashMap<>();
        newImage.put("id", new AttributeValue(keyValue));
        newImage.put("status", new AttributeValue("active"));
        newImage.put("data", new AttributeValue("test data"));
        streamRecord.setNewImage(newImage);

        record.setDynamodb(streamRecord);
        return record;
    }
}
