package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.lambda.runtime.ClientContext;
import com.amazonaws.services.lambda.runtime.CognitoIdentity;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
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
import com.google.common.collect.Lists;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertTrue;

public class VisibilityS3ArchiverTest {
    private ObjectMapper mapper = new ObjectMapper();
    private String containerEventId = "ce:ca07f5c9-6651-43a9-9ba7-c84144ae8a77";
    private OffsetDateTime lastModifyDateTime = OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);

    private String s3ArchiveBucket = "bucket";

    @Mocked
    private DynamoDBMapper dynamoDBMapper;

    @Mocked
    private AmazonS3 s3Client;

    @Mocked
    private LambdaLogger logger;

    private VisibilityS3Archiver visibilityS3Archiver;

    @Before
    public void setup() {
        visibilityS3Archiver = new VisibilityS3Archiver(s3ArchiveBucket, dynamoDBMapper, s3Client);
    }

    @Test
    public void successfulArchiveTest() {
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(containerEventId);
        containerEvent.setLastModifiedDateUtc(lastModifyDateTime);
        containerEvent.setContainerEventSubmission(new ContainerEventSubmission());
        new Expectations() {{
            dynamoDBMapper.load(ContainerEvent.class, containerEventId);
            result = containerEvent;

            s3Client.putObject(anyString, anyString, anyString);
            result = new PutObjectResult();
        }};
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.INSERT, containerEventId), newContext()));
    }

    @Test
    public void modifiedItemTest() {
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(containerEventId);
        containerEvent.setLastModifiedDateUtc(lastModifyDateTime);
        containerEvent.setContainerEventSubmission(new ContainerEventSubmission());
        new Expectations() {{
            dynamoDBMapper.load(ContainerEvent.class, containerEventId);
            result = containerEvent;

            s3Client.putObject(anyString, anyString, anyString);
            result = new PutObjectResult();
        }};
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.MODIFY, containerEventId), newContext()));
    }

    @Test
    public void removedItemTest() {
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(containerEventId);
        containerEvent.setLastModifiedDateUtc(lastModifyDateTime);
        containerEvent.setContainerEventSubmission(new ContainerEventSubmission());
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.REMOVE, containerEventId), newContext()));
        new Verifications() {{
            dynamoDBMapper.load(ContainerEvent.class, containerEventId); times = 0;
            s3Client.putObject(anyString, anyString, anyString); times = 0;
        }};
    }

    @Test
    public void notCorrectContainerEventModel() {
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(containerEventId);
        new Expectations() {{
            dynamoDBMapper.load(ContainerEvent.class, containerEventId);
            result = containerEvent;
        }};
        assertTrue(visibilityS3Archiver.handleRequest(newSQSEvent(OperationType.INSERT, containerEventId), newContext()));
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
            sqsEvent.setRecords(Lists.newArrayList(sqsMessage));
        } catch(IOException e) {
            e.printStackTrace();
        }

        return sqsEvent;
    }

    private Context newContext() {
        return new Context() {
            @Override
            public String getAwsRequestId() {
                return null;
            }

            @Override
            public String getLogGroupName() {
                return null;
            }

            @Override
            public String getLogStreamName() {
                return null;
            }

            @Override
            public String getFunctionName() {
                return null;
            }

            @Override
            public String getFunctionVersion() {
                return null;
            }

            @Override
            public String getInvokedFunctionArn() {
                return null;
            }

            @Override
            public CognitoIdentity getIdentity() {
                return null;
            }

            @Override
            public ClientContext getClientContext() {
                return null;
            }

            @Override
            public int getRemainingTimeInMillis() {
                return 0;
            }

            @Override
            public int getMemoryLimitInMB() {
                return 0;
            }

            @Override
            public LambdaLogger getLogger() {
                return logger;
            }
        };
    }
}