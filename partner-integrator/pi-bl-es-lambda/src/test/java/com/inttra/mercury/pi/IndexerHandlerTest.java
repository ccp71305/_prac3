package com.inttra.mercury.pi;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.dynamodbv2.model.StreamRecord;
import com.amazonaws.services.dynamodbv2.model.StreamViewType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.pi.dao.BLDynamoDao;
import com.inttra.mercury.pi.elasticsearch.IndexedBL;
import com.inttra.mercury.pi.elasticsearch.Indexer;
import com.inttra.mercury.pi.lambda.IndexerHandler;
import com.inttra.mercury.pi.lambda.HandlerSupport;
import com.inttra.mercury.pi.lambda.Retry;
import com.inttra.mercury.pi.model.BLContract;
import com.inttra.mercury.pi.model.BLVersion;
import com.inttra.mercury.pi.model.types.State;
import com.inttra.mercury.pi.model.types.DocumentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class IndexerHandlerTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private SQSEvent.SQSMessage sqsMessage;

    @Mock
    private SNSEvent.SNS sns;

    @Mock
    private DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord;

    @Mock
    private BLDynamoDao blDao;

    @Mock
    private Indexer indexer;

    @Mock
    private BLVersion blVersion;

    @Mock
    private BLContract blContract;

    @Mock
    private Retry<BLContract, IndexedBL> retryBLContract;

    @Mock
    private Retry<String, Boolean> retryString;

    private IndexerHandler indexerHandler;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        indexerHandler = new IndexerHandler(blDao, indexer);
    }

    @Test
    void testHandle_insertCase() throws Exception {
        SQSEvent sqsEvent = newSQSEvent(OperationType.INSERT);
        blVersion = new BLVersion();
        String messageJson = "{ \"state\": \"Replace\", \"documentType\": \"BillOfLading\", \"inttraReference\": \"intRef123\" }"; // Adjust based on your BLContract fields
        blVersion.setId("123");
        blVersion.setMessage(messageJson);

        Map<String, AttributeValue> keys = Map.of(
                "id", new AttributeValue("123"),
                "sequenceNumber", new AttributeValue("456")
        );

        blContract = new BLContract();
        blContract.setState(State.Replace); // Set appropriate values here
        blContract.setDocumentType(DocumentType.BillOfLading);
        blContract.setInttraReference("intRef123");
        when(blDao.load(keys.get("id").getS(), keys.get("sequenceNumber").getS())).thenReturn(blVersion);

        when(indexer.index(blContract, "123")).thenReturn(new IndexedBL());

        when(retryBLContract.apply(blContract)).thenReturn(new IndexedBL());

        boolean result = indexerHandler.handle(sqsEvent);

        verify(indexer).index(blContract, blVersion.getId());
        assertTrue(result);
    }

    @Test
    void testHandle_removeCase() throws Exception {
        SQSEvent sqsEvent = newSQSEvent(OperationType.REMOVE);

        // Mock other service calls
        String inttraReference = "ref123";
        when(indexer.findInttraRefBySiId("123")).thenReturn(inttraReference);
        when(retryString.apply(inttraReference)).thenReturn(true);

        boolean result = indexerHandler.handle(sqsEvent);

        // Assert that the delete method was called
        verify(indexer, times(1)).delete(inttraReference);
        assertTrue(result);
    }

    @Test
    void testHandle_modifyCase() throws Exception {

        SQSEvent sqsEvent = newSQSEvent(OperationType.MODIFY);
        blVersion = new BLVersion();
        String messageJson = "{ \"state\": \"Replace\", \"documentType\": \"BillOfLading\", \"inttraReference\": \"intRef123\" }"; // Adjust based on your BLContract fields
        blVersion.setId("123");
        blVersion.setMessage(messageJson);

        Map<String, AttributeValue> keys = Map.of(
                "id", new AttributeValue("123"),
                "sequenceNumber", new AttributeValue("456")
        );

        blContract = new BLContract();
        blContract.setState(State.Replace); // Set appropriate values here
        blContract.setDocumentType(DocumentType.BillOfLading);
        blContract.setInttraReference("intRef123");
        when(blDao.load(keys.get("id").getS(), keys.get("sequenceNumber").getS())).thenReturn(blVersion);

        when(indexer.index(blContract, "123")).thenReturn(new IndexedBL());

        when(retryBLContract.apply(blContract)).thenReturn(new IndexedBL());

        boolean result = indexerHandler.handle(sqsEvent);

        verify(indexer).index(blContract, blVersion.getId());
        assertTrue(result);
    }

    private SQSEvent newSQSEvent(OperationType operationType) {
        SQSEvent sqsEvent = new SQSEvent();
        try {
            Map<String, AttributeValue> keys = Map.of(
                    "id", new AttributeValue("123"),
                    "sequenceNumber", new AttributeValue("456")
            );
            StreamRecord streamRecord = new StreamRecord();
            streamRecord.setKeys(keys);
            streamRecord.setStreamViewType(StreamViewType.KEYS_ONLY);
            DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = new DynamodbEvent.DynamodbStreamRecord();
            dynamodbStreamRecord.setEventName(operationType);
            dynamodbStreamRecord.setDynamodb(streamRecord);

            SNSEvent.SNS sns = new SNSEvent.SNS();
            sns.setMessage(objectMapper.writeValueAsString(dynamodbStreamRecord));

            SQSEvent.SQSMessage sqsMessage = new SQSEvent.SQSMessage();
            sqsMessage.setBody(objectMapper.writeValueAsString(sns));
            sqsEvent.setRecords(List.of(sqsMessage));
        } catch(IOException e) {
            e.printStackTrace();
        }

        return sqsEvent;
    }
}
