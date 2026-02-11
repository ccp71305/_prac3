package com.inttra.mercury.subscriptions.archive;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubscriptionsS3ArchiverTest {

    private AmazonS3 mockS3;
    private ObjectMapper mapper;
    private SubscriptionsS3Archiver archiver;

    @BeforeEach
    public void setup() {
        mockS3 = mock(AmazonS3.class);
        mapper = HandlerSupport.getObjectMapper();
        archiver = new SubscriptionsS3Archiver("test-bucket", mockS3, mapper);
    }

    private SQSEvent getSQSEvent(String jsonFile) throws Exception {
        // Load raw DynamoDB stream event JSON
        String dynamoJson = TestSupport.getResourceAsString("subscription_request_insert.json");

        // Wrap it in SNS envelope
        String snsWrapped = TestSupport.wrapInSnsEnvelope(dynamoJson);

        // Create SQS message with SNS-wrapped body
        SQSMessage sqsMessage = new SQSMessage();
        sqsMessage.setBody(snsWrapped);

        SQSEvent sqsEvent = new SQSEvent();
        sqsEvent.setRecords(Collections.singletonList(sqsMessage));

        return sqsEvent;
    }


    @Test
    public void testHandleRequestWithValidUpsert() throws Exception {
        SQSEvent sqsEvent = getSQSEvent("subscription_request_insert.json");

        // Invoke handler
        Boolean result = archiver.handleRequest(sqsEvent, mock(Context.class));

        // Verify
        assertTrue(result);
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);

        verify(mockS3).putObject(eq("test-bucket"), keyCaptor.capture(), contentCaptor.capture());

        String s3Key = keyCaptor.getValue();
        String s3Content = contentCaptor.getValue();

        assertTrue(s3Key.endsWith(".json"));
        assertTrue(s3Content.contains("\"action\":\"INSERT\""));
        assertTrue(s3Content.contains("\"hashKey\":\"262a85912aa84515a64fa08b7fbcac42\""));
    }

//    @Test
//    public void testHandleRequestWithValidRemove() throws Exception {
//        String dynamoJson = TestSupport.getResourceAsString("subscription_request_delete.json");
//        String snsWrapped = TestSupport.wrapInSnsEnvelope(dynamoJson);
//
//        SQSMessage sqsMessage = new SQSMessage();
//        sqsMessage.setBody(snsWrapped);
//
//        SQSEvent sqsEvent = new SQSEvent();
//        sqsEvent.setRecords(Collections.singletonList(sqsMessage));
//
//        Boolean result = archiver.handleRequest(sqsEvent, mock(Context.class));
//        assertTrue(result);
//
//        verify(mockS3).putObject(eq("test-bucket"), anyString(), contains("\"action\":\"REMOVE\""));
//        verify(mockS3).putObject(eq("test-bucket"), anyString(), contains("\"activeFlag\":\"false\""));
//    }

    @Test
    public void testExtractDynamoDbEvent() {
        var sns = new com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS();
        sns.setMessage(null);
        assertNull(archiver.extractDynamoDbEvent(mapper, sns));
    }

    @Test
    public void testIsValidRecord() {
        assertFalse(archiver.isValidRecord(null, new com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS()));
        var record = new com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord();
        assertFalse(archiver.isValidRecord(record, new com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS()));
        record.setEventName(" ");
        assertFalse(archiver.isValidRecord(record, new com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS()));
        record.setEventName("INSERT");
        assertFalse(archiver.isValidRecord(record, new com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS()));
        record.setDynamodb(new com.amazonaws.services.lambda.runtime.events.models.dynamodb.StreamRecord());
        assertFalse(archiver.isValidRecord(record, new com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS()));
    }


    @Test
    void testGenerateFileName() {
        String filename = archiver.generateFileName("seq123", "MODIFY", "sub456");
        assertEquals("seq123_MODIFY_sub456.json", filename);
    }


    @Test
    void testMapToString() {
        Map<String, Object> input = new HashMap<>();
        input.put("key", "value");
        String json = archiver.mapToString(input);
        assertTrue(json.contains("\"key\":\"value\""));
    }
}