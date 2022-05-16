package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.AttributeValue;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.OperationType;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.StreamRecord;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.StreamViewType;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertTrue;

public class VisibilityS3ArchiverTest {
    private ObjectMapper mapper = new ObjectMapper();
    private String containerEventId = "ce:ca07f5c9-6651-43a9-9ba7-c84144ae8a77";
    private OffsetDateTime lastModifyDateTime = OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);

    private String s3ArchiveBucket = "bucket";

    @Mocked
    private AmazonS3 s3Client;

    @Mocked
    ContainerEventDao containerEventDao;

    private VisibilityS3Archiver visibilityS3Archiver;

    @Before
    public void setup() {
        visibilityS3Archiver = new VisibilityS3Archiver(s3ArchiveBucket, containerEventDao, s3Client, mapper);
    }

    @Test
    public void successfulArchiveTest() {
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(containerEventId);
        containerEvent.setLastModifiedDateUtc(lastModifyDateTime);
        containerEvent.setContainerEventSubmission(new ContainerEventSubmission());
        new Expectations() {{
            containerEventDao.getSingleById(containerEventId);
            result = containerEvent;

            s3Client.putObject(anyString, anyString, anyString);
            result = new PutObjectResult();
        }};
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.INSERT, containerEventId), null));
    }

    @Test
    public void modifiedItemTest() {
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(containerEventId);
        containerEvent.setLastModifiedDateUtc(lastModifyDateTime);
        containerEvent.setContainerEventSubmission(new ContainerEventSubmission());
        new Expectations() {{
            containerEventDao.getSingleById(containerEventId);
            result = containerEvent;

            s3Client.putObject(anyString, anyString, anyString);
            result = new PutObjectResult();
        }};
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.MODIFY, containerEventId), null));
    }

    @Test
    public void removedItemTest() {
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(containerEventId);
        containerEvent.setLastModifiedDateUtc(lastModifyDateTime);
        containerEvent.setContainerEventSubmission(new ContainerEventSubmission());
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.REMOVE, containerEventId), null));
        new Verifications() {{
            containerEventDao.getSingleById(containerEventId); times = 0;
            s3Client.putObject(anyString, anyString, anyString); times = 0;
        }};
    }

    @Test
    public void notCorrectContainerEventModel() {
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(containerEventId);
        new Expectations() {{
            containerEventDao.getSingleById(containerEventId);
            result = containerEvent;
        }};
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.INSERT, containerEventId), null));
        new Verifications() {{
            s3Client.putObject(anyString, anyString, anyString); times = 0;
        }};
    }

    @Test
    public void ignoreGPSEvent() {
        StatusEventCode statusEventCode = new StatusEventCode();
        statusEventCode.setEventCode(ProcessingConstants.GPS_EVENT_CODE);

        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(containerEventId);
        containerEvent.setEnrichedProperties(new ContainerEventEnrichedProperties());
        containerEvent.getEnrichedProperties().setStatusEventCode(statusEventCode);

        new Expectations() {{
            containerEventDao.getSingleById(containerEventId);
            result = containerEvent;
        }};
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.INSERT, containerEventId), null));
        new Verifications() {{
            s3Client.putObject(anyString, anyString, anyString); times = 0;
        }};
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

}