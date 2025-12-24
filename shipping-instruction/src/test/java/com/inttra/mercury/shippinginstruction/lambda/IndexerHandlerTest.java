package com.inttra.mercury.shippinginstruction.lambda;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.dynamodbv2.model.StreamRecord;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.elasticsearch.Indexer;
import com.inttra.mercury.shippinginstruction.model.SIContract;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IndexerHandlerTest {
    private SIDao siDao;
    private Indexer indexer;
    private IndexerHandler handler;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        siDao = mock(SIDao.class);
        indexer = mock(Indexer.class);
        handler = new IndexerHandler(siDao, indexer);
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("Handle SQS event with INSERT operation")
    void testHandleInsert() throws Exception {
        SQSEvent sqsEvent = new SQSEvent();
        SQSMessage sqsMessage = new SQSMessage();
        SNSEvent.SNS sns = new SNSEvent.SNS();
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        Map<String, com.amazonaws.services.dynamodbv2.model.AttributeValue> keys = new HashMap<>();
        keys.put("id", new com.amazonaws.services.dynamodbv2.model.AttributeValue().withS("id1"));
        keys.put("sequenceNumber", new com.amazonaws.services.dynamodbv2.model.AttributeValue().withS("seq1"));
        record.setDynamodb(new StreamRecord());
        record.getDynamodb().setKeys(keys);
        record.setEventName("INSERT");
        sns.setMessage(objectMapper.writeValueAsString(record));
        sqsMessage.setBody(objectMapper.writeValueAsString(sns));
        sqsEvent.setRecords(java.util.Collections.singletonList(sqsMessage));

        SIVersion siVersion = mock(SIVersion.class);
        when(siDao.load("id1", "seq1")).thenReturn(siVersion);
        when(siVersion.getContract()).thenReturn("{}\n");
        when(siVersion.getId()).thenReturn("id1");
        when(indexer.index(any(SIContract.class), eq("id1"))).thenReturn(null);

        boolean result = handler.handle(sqsEvent);
        assertTrue(result);
        verify(siDao, times(1)).load("id1", "seq1");
        verify(indexer, times(1)).index(any(SIContract.class), eq("id1"));
    }

    @Test
    @DisplayName("Handle SQS event with REMOVE operation")
    void testHandleRemove() throws Exception {
        SQSEvent sqsEvent = new SQSEvent();
        SQSMessage sqsMessage = new SQSMessage();
        SNSEvent.SNS sns = new SNSEvent.SNS();
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        Map<String, com.amazonaws.services.dynamodbv2.model.AttributeValue> keys = new HashMap<>();
        keys.put("id", new com.amazonaws.services.dynamodbv2.model.AttributeValue().withS("id2"));
        keys.put("sequenceNumber", new com.amazonaws.services.dynamodbv2.model.AttributeValue().withS("seq2"));
        record.setDynamodb(new StreamRecord());
        record.getDynamodb().setKeys(keys);
        record.setEventName("REMOVE");
        sns.setMessage(objectMapper.writeValueAsString(record));
        sqsMessage.setBody(objectMapper.writeValueAsString(sns));
        sqsEvent.setRecords(java.util.Collections.singletonList(sqsMessage));

        when(indexer.findInttraRefBySiId("id2")).thenReturn("ref2");
        doNothing().when(indexer).delete("ref2");

        boolean result = handler.handle(sqsEvent);
        assertTrue(result);
        verify(indexer, times(1)).findInttraRefBySiId("id2");
        verify(indexer, times(1)).delete("ref2");
    }

    @Test
    @DisplayName("Handle SQS event with missing id key throws")
    void testHandleMissingIdKey() throws Exception {
        SQSEvent sqsEvent = new SQSEvent();
        SQSMessage sqsMessage = new SQSMessage();
        SNSEvent.SNS sns = new SNSEvent.SNS();
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        Map<String, com.amazonaws.services.dynamodbv2.model.AttributeValue> keys = new HashMap<>();
        // No id key
        keys.put("sequenceNumber", new com.amazonaws.services.dynamodbv2.model.AttributeValue().withS("seq3"));
        record.setDynamodb(new StreamRecord());
        record.getDynamodb().setKeys(keys);
        record.setEventName("INSERT");
        sns.setMessage(objectMapper.writeValueAsString(record));
        sqsMessage.setBody(objectMapper.writeValueAsString(sns));
        sqsEvent.setRecords(java.util.Collections.singletonList(sqsMessage));

        assertThrows(RuntimeException.class, () -> handler.handle(sqsEvent));
    }

    @Test
    @DisplayName("Handle SQS event with exception in indexer")
    void testHandleIndexerException() throws Exception {
        SQSEvent sqsEvent = new SQSEvent();
        SQSMessage sqsMessage = new SQSMessage();
        SNSEvent.SNS sns = new SNSEvent.SNS();
        DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
        Map<String, com.amazonaws.services.dynamodbv2.model.AttributeValue> keys = new HashMap<>();
        keys.put("id", new com.amazonaws.services.dynamodbv2.model.AttributeValue().withS("id4"));
        keys.put("sequenceNumber", new com.amazonaws.services.dynamodbv2.model.AttributeValue().withS("seq4"));
        record.setDynamodb(new StreamRecord());
        record.getDynamodb().setKeys(keys);
        record.setEventName("INSERT");
        sns.setMessage(objectMapper.writeValueAsString(record));
        sqsMessage.setBody(objectMapper.writeValueAsString(sns));
        sqsEvent.setRecords(java.util.Collections.singletonList(sqsMessage));

        SIVersion siVersion = mock(SIVersion.class);
        when(siDao.load("id4", "seq4")).thenReturn(siVersion);
        when(siVersion.getContract()).thenReturn("{}\n");
        when(siVersion.getId()).thenReturn("id4");
        when(indexer.index(any(SIContract.class), eq("id4"))).thenThrow(new RuntimeException("index error"));

        boolean result = handler.handle(sqsEvent);
        assertTrue(result);
        // Retry logic will call indexer.index up to maxRetries times (default 5)
        verify(indexer, atLeastOnce()).index(any(SIContract.class), eq("id4"));
    }
}
