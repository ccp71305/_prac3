package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.AttributeValue;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.OperationType;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.StreamRecord;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.StreamViewType;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.util.IOUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class VisibilityS3ArchiverTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final String containerEventId = "ce:ca07f5c9-6651-43a9-9ba7-c84144ae8a77";

    @Mock
    private AmazonS3 s3Client;

    @Mock
    DynamoDB dynamoDB;

    @Mock
    Table table;

    @Mock
    Item containerEventItem;
    private VisibilityS3Archiver visibilityS3Archiver;

    @BeforeEach
    public void setup() {
        String s3ArchiveBucket = "bucket";
        String containerEventTableName = "table";
        visibilityS3Archiver = new VisibilityS3Archiver(s3ArchiveBucket, containerEventTableName, dynamoDB, s3Client, mapper);
    }

    @Test
    public void successfulArchiveTest() {
        Map<String, Object> containerEventMap = creatContainerEventMap("ce.json");
        doReturn(table).when(dynamoDB).getTable(anyString());
        doReturn(containerEventItem).when(table).getItem(any(GetItemSpec.class));
        doReturn(containerEventMap).when(containerEventItem).asMap();
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.MODIFY, containerEventId), null));
        verify(s3Client, times(1)).putObject(anyString(), anyString(), anyString());
    }

    @Test
    public void insertItemTest() {
        Map<String, Object> containerEventMap = creatContainerEventMap("ce.json");
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.INSERT, containerEventId), null));
        verify(s3Client, never()).putObject(anyString(), anyString(), anyString());
    }

    @Test
    public void modifiedItemTest() {
        Map<String, Object> containerEventMap = creatContainerEventMap("ce.json");
        doReturn(table).when(dynamoDB).getTable(anyString());
        doReturn(containerEventItem).when(table).getItem(any(GetItemSpec.class));
        doReturn(containerEventMap).when(containerEventItem).asMap();
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.MODIFY, containerEventId), null));
        verify(s3Client, times(1)).putObject(anyString(), anyString(), anyString());
    }

    @Test
    public void removedItemTest() {
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.REMOVE, containerEventId), null));
        verify(s3Client, never()).putObject(anyString(), anyString(), anyString());
    }

    @Test
    public void notCorrectContainerEventModel() {
        Map<String, Object> containerEventMap = creatContainerEventMap("ce.json");
        containerEventMap.remove("containerEventSubmission");
        doReturn(table).when(dynamoDB).getTable(anyString());
        doReturn(containerEventItem).when(table).getItem(any(GetItemSpec.class));
        doReturn(containerEventMap).when(containerEventItem).asMap();
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.MODIFY, containerEventId), null));
        verify(s3Client, never()).putObject(anyString(), anyString(), anyString());
    }

    @Test
    public void ignoreGPSEvent() {
        Map<String, Object> containerEventMap = creatContainerEventMap("ce.json");
        String enrichedPropertiesJson = (String)containerEventMap.get("enrichedProperties");
        String newEnrichedPropertiesJson = enrichedPropertiesJson.replace("\"statusEventCode\":{\"eventCode\":\"A\"", "\"statusEventCode\":{\"eventCode\":\"" + ProcessingConstants.GPS_EVENT_CODE + "\"");
        containerEventMap.put("enrichedProperties", newEnrichedPropertiesJson);
        doReturn(table).when(dynamoDB).getTable(anyString());
        doReturn(containerEventItem).when(table).getItem(any(GetItemSpec.class));
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.MODIFY, containerEventId), null));
        verify(s3Client, never()).putObject(anyString(), anyString(), anyString());
    }

    @Test
    public void noTransportationPlan() {
        Map<String, Object> containerEventMap = creatContainerEventMap("no_transportation.json");
        doReturn(table).when(dynamoDB).getTable(anyString());
        doReturn(containerEventItem).when(table).getItem(any(GetItemSpec.class));
        doReturn(containerEventMap).when(containerEventItem).asMap();
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.MODIFY, "ce:d83c70be-b46a-4b64-8087-950d4307bdf2"), null));
        verify(s3Client, times(1)).putObject(anyString(), anyString(), anyString());
    }

    @Test
    public void testConstructors(){
        DynamoDB dynamoDB = Mockito.mock(DynamoDB.class);
        AmazonS3 s3Client = Mockito.mock(AmazonS3.class);
        try(MockedStatic<HandlerSupport> handlerSupportMockedStatic = Mockito.mockStatic(HandlerSupport.class)) {
            handlerSupportMockedStatic.when(HandlerSupport::getS3ArchiveBucket).thenReturn("bucketName");
            handlerSupportMockedStatic.when(HandlerSupport::getDynamodbEnvironment).thenReturn("bucketName");
            handlerSupportMockedStatic.when(HandlerSupport::getDynamoDB).thenReturn(dynamoDB);
            handlerSupportMockedStatic.when(HandlerSupport::newS3Client).thenReturn(s3Client);
            assertNotNull(new VisibilityS3Archiver());
            handlerSupportMockedStatic.verify(HandlerSupport::getS3ArchiveBucket);
            handlerSupportMockedStatic.verify(HandlerSupport::getDynamodbEnvironment);
            handlerSupportMockedStatic.verify(HandlerSupport::getDynamoDB);
            handlerSupportMockedStatic.verify(HandlerSupport::newS3Client);

        }
    }

    private SQSEvent newSQSEvent(OperationType operationType, String containerEventId) {
        SQSEvent sqsEvent = new SQSEvent();
        try {
            Map<String, AttributeValue> attributeValueMap = new HashMap<>();
            attributeValueMap.put(HandlerSupport.DYNAMODB_TABLE_PRIMARY_KEY, new AttributeValue(containerEventId));
            StreamRecord streamRecord = new StreamRecord();
            streamRecord.setKeys(attributeValueMap);
            streamRecord.setStreamViewType(StreamViewType.KEYS_ONLY);
            DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = new DynamodbEvent.DynamodbStreamRecord();
            dynamodbStreamRecord.setEventName(operationType);
            dynamodbStreamRecord.setDynamodb(streamRecord);

            SNSEvent.SNS sns = new SNSEvent.SNS();
            sns.setMessage(mapper.writeValueAsString(dynamodbStreamRecord));

            SQSEvent.SQSMessage sqsMessage = new SQSEvent.SQSMessage();
            sqsMessage.setBody(mapper.writeValueAsString(sns));
            sqsEvent.setRecords(List.of(sqsMessage));
        } catch(IOException e) {
            e.printStackTrace();
        }

        return sqsEvent;
    }

    private Map<String, Object> creatContainerEventMap(String file) {
        Map<String, Object> map = null;
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(file)) {
            if (inputStream != null) {
                String json = IOUtils.toString(inputStream);
                map = mapper.readValue(json, new TypeReference<Map<String, Object>>() {});
            }
        } catch (Exception e) {
            map = null;
        }
        return map;
    }


}