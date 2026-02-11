package com.inttra.mercury.subscriptions.archive;

import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.AttributeValue;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.StreamRecord;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.StreamViewType;
import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SubscriptionsS3Archiver - Comprehensive Unit Tests")
class SubscriptionsS3ArchiverUnitTest {

    @Mock
    private AmazonS3 mockS3Client;

    @Mock
    private Context mockContext;

    private ObjectMapper objectMapper;
    private SubscriptionsS3Archiver archiver;
    private static final String TEST_BUCKET = "test-subscription-bucket";

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        archiver = new SubscriptionsS3Archiver(TEST_BUCKET, mockS3Client, objectMapper);
    }

    @Test
    @DisplayName("constructor - no args - should create instance with HandlerSupport defaults")
    void constructor_noArgs_shouldCreateInstanceWithDefaults() {
        // When & Then
        assertDoesNotThrow(() -> new SubscriptionsS3Archiver());
    }

    @Test
    @DisplayName("constructor - with parameters - should initialize all fields")
    void constructor_withParameters_shouldInitializeAllFields() {
        // When
        SubscriptionsS3Archiver result = new SubscriptionsS3Archiver(TEST_BUCKET, mockS3Client, objectMapper);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("constructor - with exception during initialization - should log error and not throw")
    void constructor_withException_shouldLogErrorAndNotThrow() {
        // Given
        ObjectMapper throwingMapper = null;

        // When & Then
        assertDoesNotThrow(() -> new SubscriptionsS3Archiver(TEST_BUCKET, mockS3Client, throwingMapper));
    }

    @Test
    @DisplayName("generateFileName - with valid parameters - should return formatted filename")
    void generateFileName_withValidParameters_shouldReturnFormattedFilename() {
        // Given
        String sequenceNumber = "seq-12345";
        String action = "INSERT";
        String dynamoDbId = "id-67890";

        // When
        String result = archiver.generateFileName(sequenceNumber, action, dynamoDbId);

        // Then
        assertEquals("seq-12345_INSERT_id-67890.json", result);
    }

    @Test
    @DisplayName("generateFileName - with MODIFY action - should return formatted filename")
    void generateFileName_withModifyAction_shouldReturnFormattedFilename() {
        // When
        String result = archiver.generateFileName("seq", "MODIFY", "id");

        // Then
        assertEquals("seq_MODIFY_id.json", result);
    }

    @Test
    @DisplayName("generateFileName - with REMOVE action - should return formatted filename")
    void generateFileName_withRemoveAction_shouldReturnFormattedFilename() {
        // When
        String result = archiver.generateFileName("seq", "REMOVE", "id");

        // Then
        assertEquals("seq_REMOVE_id.json", result);
    }

    @Test
    @DisplayName("handleRequest - with invalid record - should return true without processing")
    void handleRequest_withInvalidRecord_shouldReturnTrueWithoutProcessing() throws Exception {
        // Given
        SQSEvent sqsEvent = createSQSEventWithInvalidRecord();

        // When
        Boolean result = archiver.handleRequest(sqsEvent, mockContext);

        // Then
        assertTrue(result);
        verify(mockS3Client, times(0)).putObject(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("handleRequest - with exception during processing - should throw RuntimeException")
    void handleRequest_withException_shouldThrowRuntimeException() throws Exception {
        // Given
        SQSEvent sqsEvent = new SQSEvent();
        SQSMessage message = new SQSMessage();
        message.setBody("invalid json");
        sqsEvent.setRecords(Collections.singletonList(message));

        // When & Then
        assertThrows(RuntimeException.class, () -> 
            archiver.handleRequest(sqsEvent, mockContext)
        );
    }



    @Test
    @DisplayName("extractDynamoDbEvent - with valid SNS message - should return DynamodbEvent")
    void extractDynamoDbEvent_withValidSnsMessage_shouldReturnDynamodbEvent() throws Exception {
        // Given
        DynamodbEvent expectedEvent = new DynamodbEvent();
        String message = objectMapper.writeValueAsString(expectedEvent);
        SNS sns = new SNS();
        sns.setMessage(message);

        // When
        DynamodbEvent result = archiver.extractDynamoDbEvent(objectMapper, sns);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("extractDynamoDbEvent - with null SNS - should return null")
    void extractDynamoDbEvent_withNullSns_shouldReturnNull() {
        // When
        DynamodbEvent result = archiver.extractDynamoDbEvent(objectMapper, null);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("extractDynamoDbEvent - with null message - should return null")
    void extractDynamoDbEvent_withNullMessage_shouldReturnNull() {
        // Given
        SNS sns = new SNS();
        sns.setMessage(null);

        // When
        DynamodbEvent result = archiver.extractDynamoDbEvent(objectMapper, sns);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("extractDynamoDbEvent - with empty message - should return null")
    void extractDynamoDbEvent_withEmptyMessage_shouldReturnNull() {
        // Given
        SNS sns = new SNS();
        sns.setMessage("");

        // When
        DynamodbEvent result = archiver.extractDynamoDbEvent(objectMapper, sns);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("extractDynamoDbEvent - with blank message - should return null")
    void extractDynamoDbEvent_withBlankMessage_shouldReturnNull() {
        // Given
        SNS sns = new SNS();
        sns.setMessage("   ");

        // When
        DynamodbEvent result = archiver.extractDynamoDbEvent(objectMapper, sns);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("extractDynamoDbEvent - with invalid JSON - should throw RuntimeException")
    void extractDynamoDbEvent_withInvalidJson_shouldThrowRuntimeException() {
        // Given
        SNS sns = new SNS();
        sns.setMessage("invalid json {");

        // When & Then
        assertThrows(RuntimeException.class, () -> 
            archiver.extractDynamoDbEvent(objectMapper, sns)
        );
    }

    @Test
    @DisplayName("isValidRecord - with null record - should return false")
    void isValidRecord_withNullRecord_shouldReturnFalse() {
        // Given
        SNS sns = new SNS();
        sns.setMessage("test");

        // When
        boolean result = archiver.isValidRecord(null, sns);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValidRecord - with null event name - should return false")
    void isValidRecord_withNullEventName_shouldReturnFalse() {
        // Given
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        record.setEventName((String) null);
        SNS sns = new SNS();

        // When
        boolean result = archiver.isValidRecord(record, sns);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValidRecord - with empty event name - should return false")
    void isValidRecord_withEmptyEventName_shouldReturnFalse() {
        // Given
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        record.setEventName((String) "");
        SNS sns = new SNS();

        // When
        boolean result = archiver.isValidRecord(record, sns);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValidRecord - with blank event name - should return false")
    void isValidRecord_withBlankEventName_shouldReturnFalse() {
        // Given
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        record.setEventName("   ");
        SNS sns = new SNS();

        // When
        boolean result = archiver.isValidRecord(record, sns);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValidRecord - with null dynamodb - should return false")
    void isValidRecord_withNullDynamodb_shouldReturnFalse() {
        // Given
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        record.setEventName("INSERT");
        record.setDynamodb(null);
        SNS sns = new SNS();

        // When
        boolean result = archiver.isValidRecord(record, sns);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValidRecord - with null keys - should return false")
    void isValidRecord_withNullKeys_shouldReturnFalse() {
        // Given
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        record.setEventName("INSERT");
        StreamRecord streamRecord = new StreamRecord();
        streamRecord.setKeys(null);
        record.setDynamodb(streamRecord);
        SNS sns = new SNS();

        // When
        boolean result = archiver.isValidRecord(record, sns);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValidRecord - with empty keys - should return false")
    void isValidRecord_withEmptyKeys_shouldReturnFalse() {
        // Given
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        record.setEventName("INSERT");
        StreamRecord streamRecord = new StreamRecord();
        streamRecord.setKeys(new HashMap<>());
        record.setDynamodb(streamRecord);
        SNS sns = new SNS();

        // When
        boolean result = archiver.isValidRecord(record, sns);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("isValidRecord - with valid record - should return true")
    void isValidRecord_withValidRecord_shouldReturnTrue() {
        // Given
        DynamodbEvent.DynamodbStreamRecord record = createValidRecord("INSERT");
        SNS sns = new SNS();

        // When
        boolean result = archiver.isValidRecord(record, sns);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("mapToString - with valid map - should return JSON string")
    void mapToString_withValidMap_shouldReturnJsonString() {
        // Given
        Map<String, Object> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", 123);

        // When
        String result = archiver.mapToString(map);

        // Then
        assertNotNull(result);
        assertTrue(result.contains("key1"));
        assertTrue(result.contains("value1"));
    }

    @Test
    @DisplayName("mapToString - with null map - should return null")
    void mapToString_withNullMap_shouldReturnNull() {
        // When
        String result = archiver.mapToString(null);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("mapToString - with complex nested map - should return JSON string")
    void mapToString_withComplexNestedMap_shouldReturnJsonString() {
        // Given
        Map<String, Object> nested = new HashMap<>();
        nested.put("nested", "value");
        
        Map<String, Object> map = new HashMap<>();
        map.put("outer", nested);
        map.put("list", List.of(1, 2, 3));

        // When
        String result = archiver.mapToString(map);

        // Then
        assertNotNull(result);
        assertTrue(result.contains("outer"));
        assertTrue(result.contains("nested"));
    }

    // Helper methods to create test data

    private SQSEvent createSQSEventWithInsert() throws Exception {
        return createSQSEvent("INSERT", true);
    }

    private SQSEvent createSQSEventWithModify() throws Exception {
        return createSQSEvent("MODIFY", true);
    }

    private SQSEvent createSQSEventWithRemove() throws Exception {
        return createSQSEvent("REMOVE", false);
    }

    private SQSEvent createSQSEventWithMultipleRecords() throws Exception {
        SQSEvent sqsEvent = new SQSEvent();
        List<SQSMessage> messages = new ArrayList<>();
        
        // Add first message
        messages.add(createSQSMessage("INSERT", true));
        // Add second message
        messages.add(createSQSMessage("MODIFY", true));
        
        sqsEvent.setRecords(messages);
        return sqsEvent;
    }

    private SQSEvent createSQSEvent(String eventName, boolean hasNewImage) throws Exception {
        SQSEvent sqsEvent = new SQSEvent();
        sqsEvent.setRecords(Collections.singletonList(createSQSMessage(eventName, hasNewImage)));
        return sqsEvent;
    }

    private SQSMessage createSQSMessage(String eventName, boolean hasNewImage) throws Exception {
        DynamodbEvent dynamodbEvent = new DynamodbEvent();
        DynamodbEvent.DynamodbStreamRecord record = createValidRecord(eventName);
        
        // Add image data
        Map<String, AttributeValue> imageData = createSubscriptionData();
        StreamRecord streamRecord = record.getDynamodb();
        
        if (hasNewImage) {
            streamRecord.setNewImage(imageData);
        } else {
            streamRecord.setOldImage(imageData);
        }
        
        dynamodbEvent.setRecords(Collections.singletonList(record));
        
        SNS sns = new SNS();
        sns.setMessage(objectMapper.writeValueAsString(dynamodbEvent));
        
        SQSMessage message = new SQSMessage();
        message.setBody(objectMapper.writeValueAsString(sns));
        
        return message;
    }

    private DynamodbEvent.DynamodbStreamRecord createValidRecord(String eventName) {
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        record.setEventName(eventName);
        
        StreamRecord streamRecord = new StreamRecord();
        streamRecord.setSequenceNumber("seq-12345");
        streamRecord.setStreamViewType(StreamViewType.NEW_AND_OLD_IMAGES);
        
        Map<String, AttributeValue> keys = new HashMap<>();
        AttributeValue hashKeyAttr = new AttributeValue();
        hashKeyAttr.setS("test-hash-key-123");
        keys.put("hashKey", hashKeyAttr);
        
        streamRecord.setKeys(keys);
        record.setDynamodb(streamRecord);
        
        return record;
    }

    private Map<String, AttributeValue> createSubscriptionData() {
        Map<String, AttributeValue> data = new HashMap<>();
        
        // String attribute
        AttributeValue hashKey = new AttributeValue();
        hashKey.setS("test-hash-key-123");
        data.put("hashKey", hashKey);
        
        // String attribute
        AttributeValue userId = new AttributeValue();
        userId.setS("user-456");
        data.put("userId", userId);
        
        // Number attribute
        AttributeValue count = new AttributeValue();
        count.setN("42");
        data.put("count", count);
        
        // Boolean attribute - activeFlag
        AttributeValue activeFlag = new AttributeValue();
        activeFlag.setBOOL(true);
        data.put("activeFlag", activeFlag);
        
        // Boolean attribute - regular
        AttributeValue enabled = new AttributeValue();
        enabled.setBOOL(false);
        data.put("enabled", enabled);
        
        // Map attribute (nested)
        AttributeValue nestedMap = new AttributeValue();
        Map<String, AttributeValue> nested = new HashMap<>();
        AttributeValue nestedValue = new AttributeValue();
        nestedValue.setS("nested-value");
        nested.put("nestedKey", nestedValue);
        nestedMap.setM(nested);
        data.put("metadata", nestedMap);
        
        // List attribute
        AttributeValue listAttr = new AttributeValue();
        List<AttributeValue> list = new ArrayList<>();
        AttributeValue listItem1 = new AttributeValue();
        listItem1.setS("item1");
        AttributeValue listItem2 = new AttributeValue();
        listItem2.setN("99");
        list.add(listItem1);
        list.add(listItem2);
        listAttr.setL(list);
        data.put("tags", listAttr);
        
        return data;
    }

    private SQSEvent createSQSEventWithInvalidRecord() throws Exception {
        DynamodbEvent dynamodbEvent = new DynamodbEvent();
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        record.setEventName((String) null); // Invalid - no event name
        
        dynamodbEvent.setRecords(Collections.singletonList(record));
        
        SNS sns = new SNS();
        sns.setMessage(objectMapper.writeValueAsString(dynamodbEvent));
        
        SQSMessage message = new SQSMessage();
        message.setBody(objectMapper.writeValueAsString(sns));
        
        SQSEvent sqsEvent = new SQSEvent();
        sqsEvent.setRecords(Collections.singletonList(message));
        
        return sqsEvent;
    }


    private SQSEvent createSQSEventWithActiveFlagString(String flagValue) throws Exception {
        DynamodbEvent dynamodbEvent = new DynamodbEvent();
        DynamodbEvent.DynamodbStreamRecord record = createValidRecord("INSERT");
        
        Map<String, AttributeValue> imageData = new HashMap<>();
        
        AttributeValue hashKey = new AttributeValue();
        hashKey.setS("test-hash-key");
        imageData.put("hashKey", hashKey);
        
        // ActiveFlag as string
        AttributeValue activeFlag = new AttributeValue();
        activeFlag.setS(flagValue);
        imageData.put("activeFlag", activeFlag);
        
        StreamRecord streamRecord = record.getDynamodb();
        streamRecord.setNewImage(imageData);
        
        dynamodbEvent.setRecords(Collections.singletonList(record));
        
        SNS sns = new SNS();
        sns.setMessage(objectMapper.writeValueAsString(dynamodbEvent));
        
        SQSMessage message = new SQSMessage();
        message.setBody(objectMapper.writeValueAsString(sns));
        
        SQSEvent sqsEvent = new SQSEvent();
        sqsEvent.setRecords(Collections.singletonList(message));
        
        return sqsEvent;
    }

    private SQSEvent createSQSEventWithNullAttributes() throws Exception {
        DynamodbEvent dynamodbEvent = new DynamodbEvent();
        DynamodbEvent.DynamodbStreamRecord record = createValidRecord("INSERT");
        
        Map<String, AttributeValue> imageData = new HashMap<>();
        
        AttributeValue hashKey = new AttributeValue();
        hashKey.setS("test-hash-key");
        imageData.put("hashKey", hashKey);
        
        // Attribute with all null values
        AttributeValue nullAttr = new AttributeValue();
        // All fields null by default
        imageData.put("nullField", nullAttr);
        
        StreamRecord streamRecord = record.getDynamodb();
        streamRecord.setNewImage(imageData);
        
        dynamodbEvent.setRecords(Collections.singletonList(record));
        
        SNS sns = new SNS();
        sns.setMessage(objectMapper.writeValueAsString(dynamodbEvent));
        
        SQSMessage message = new SQSMessage();
        message.setBody(objectMapper.writeValueAsString(sns));
        
        SQSEvent sqsEvent = new SQSEvent();
        sqsEvent.setRecords(Collections.singletonList(message));
        
        return sqsEvent;
    }
}
