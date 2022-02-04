package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.AttributeValue;
import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoField;
import java.util.Map;

public class VisibilityS3Archiver implements RequestHandler<SQSEvent, Boolean> {
    private static final Logger log = LoggerFactory.getLogger(VisibilityS3Archiver.class);
    private static final AttributeValue EMPTY_ATTRIBUTE = new AttributeValue();
    private String s3ArchiveBucket;
    private DynamoDBMapper dynamoDBMapper;
    private AmazonS3 s3Client;
    private ObjectMapper mapper;

    public VisibilityS3Archiver() {
        this(HandlerSupport.getS3ArchiveBucket(),
                HandlerSupport.getDynamodbEnvironment());
    }

    public VisibilityS3Archiver(String s3ArchiveBucket,
                                String dynamoDbEnvironment) {
        this(s3ArchiveBucket,
                HandlerSupport.getDynamoDBMapper(dynamoDbEnvironment),
                HandlerSupport.newS3Client());
    }

    public VisibilityS3Archiver(String s3ArchiveBucket,
                                DynamoDBMapper dynamoDBMapper,
                                AmazonS3 s3Client) {
        try {
            this.s3ArchiveBucket = s3ArchiveBucket;
            this.dynamoDBMapper = dynamoDBMapper;
            this.s3Client = s3Client;
            this.mapper = new ObjectMapper();
            mapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            JodaModule jodaModule = new JodaModule();
            mapper.registerModule(jodaModule);
        } catch (Exception e) {
            log.error("Failed to initialize", e);
        }
    }

    @Override
    public Boolean handleRequest(SQSEvent sqsEvent, Context context) {
        String dynamoDbId = null;
        ContainerEvent containerEvent = null;
        try {
            for (SQSEvent.SQSMessage sqsMessage : sqsEvent.getRecords()) {
                SNSEvent.SNS sns = mapper.readValue(sqsMessage.getBody(), SNSEvent.SNS.class);
                DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = mapper.readValue(sns.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
                if (OperationType.REMOVE == OperationType.fromValue(dynamodbStreamRecord.getEventName())) {
                    log.warn("REMOVE requested. Skipping");
                    return true;
                }

                Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
                dynamoDbId = keys.getOrDefault(HandlerSupport.DYNAMODB_TABLE_PRIMARY_KEY, EMPTY_ATTRIBUTE).getS();
                if (dynamoDbId == null || dynamoDbId.trim().length() == 0) {
                    log.warn("Missing container event id");
                    return true;
                }

                log.info("Received DDB Id -> {}", dynamoDbId);
                containerEvent = dynamoDBMapper.load(ContainerEvent.class, dynamoDbId);
                if (containerEvent == null || containerEvent.getContainerEventSubmission() == null) {
                    log.warn("Invalid container event id {}", dynamoDbId);
                    return true;
                }

                String containerEventJson = mapper.writeValueAsString(containerEvent);
                String key = createS3Key(containerEvent.getLastModifiedDateUtc(), containerEvent.getHashKey());
                writeToS3(s3ArchiveBucket, key, containerEventJson);
            }
        } catch (Exception ex) {
            log.error("Failed to process transaction : {}\n", ex.getMessage(), ex);
            throw new VisibilityS3ArchiveException(String.format("Failed to write ContainerEvent to S3 for Key Id -> %s", containerEvent), ex);
        }
        return true;
    }

    private void writeToS3(String s3ArchiveBucketName, String key, String content) {
        String s3Path = String.format("s3://%s/%s", s3ArchiveBucketName, key);
        s3Client.putObject(s3ArchiveBucketName, key, content);
        log.info("Wrote content to location: {}", s3Path);
    }

    private String createS3Key(OffsetDateTime lastModifiedDateTime, String id) {
        return String.format("%d/%02d/%02d/%02d/%s",
                lastModifiedDateTime.get(ChronoField.YEAR),
                lastModifiedDateTime.get(ChronoField.MONTH_OF_YEAR),
                lastModifiedDateTime.get(ChronoField.DAY_OF_MONTH),
                lastModifiedDateTime.get(ChronoField.HOUR_OF_DAY),
                id);
    }
}
