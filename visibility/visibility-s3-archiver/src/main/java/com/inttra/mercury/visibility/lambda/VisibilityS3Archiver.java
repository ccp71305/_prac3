package com.inttra.mercury.visibility.lambda;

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
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;
import java.util.Map;

public class VisibilityS3Archiver implements RequestHandler<SQSEvent, Boolean> {
    private static final Logger log = LoggerFactory.getLogger(VisibilityS3Archiver.class);
    private static final AttributeValue EMPTY_ATTRIBUTE = new AttributeValue();

    private final String s3ArchiveBucket;
    private final ContainerEventDao containerEventDao;
    private final AmazonS3 s3Client;
    private final ObjectMapper mapper;

    public VisibilityS3Archiver() {
        this(HandlerSupport.getS3ArchiveBucket(),
                HandlerSupport.getContainerEventDao(),
                HandlerSupport.newS3Client(log));
    }

    public VisibilityS3Archiver(String s3ArchiveBucket, ContainerEventDao containerEventDao, AmazonS3 s3Client) {
        this.s3ArchiveBucket = s3ArchiveBucket;
        this.containerEventDao = containerEventDao;
        this.s3Client = s3Client;
        this.mapper = new ObjectMapper();
        mapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        JodaModule jodaModule = new JodaModule();
        mapper.registerModule(jodaModule);
    }

    @Override
    public Boolean handleRequest(SQSEvent sqsEvent, Context context) {
        String dynamoDbId = null;
        ContainerEvent containerEvent = null;
        try {
            log.info("sqsEvent = {}", sqsEvent);
            log.info("sqsEvent json = {}", mapper.writeValueAsString(sqsEvent));
            for (SQSEvent.SQSMessage sqsMessage : sqsEvent.getRecords()) {
                log.info("sqsMessage = {}", sqsMessage);
                log.info("sqsMessage body = {}", sqsMessage.getBody());
                log.info("sqsMessage json = {}", mapper.writeValueAsString(sqsMessage));

                SNSEvent.SNS sns = mapper.readValue(sqsMessage.getBody(), SNSEvent.SNS.class);
                log.info("sns = {}", mapper.writeValueAsString(sns));
                DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = mapper.readValue(sns.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
                log.info("dynamodbStreamRecord = {}", dynamodbStreamRecord);
                Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
                log.info("keys = {}", keys);
                dynamoDbId = keys.getOrDefault(HandlerSupport.DYNAMODB_TABLE_PRIMARY_KEY, EMPTY_ATTRIBUTE).getS();
                log.info("dynamoDbId = {}", dynamoDbId);
                if (dynamoDbId != null &&
                        dynamoDbId.trim().length() > 0 &&
                        OperationType.INSERT == OperationType.fromValue(dynamodbStreamRecord.getEventName())) {
                    log.info("Key Id -> {}", dynamoDbId);
                    List<ContainerEvent> containerEvents = containerEventDao.findById(dynamoDbId);
                    if (!(containerEvents == null
                            || containerEvents.isEmpty()
                            || containerEvents.get(0) == null
                            || containerEvents.get(0).getContainerEventSubmission() == null)) {
                        containerEvent = containerEvents.get(0);
                        String containerEventJson = mapper.writeValueAsString(containerEvent);
                        String key = HandlerSupport.createS3Key(containerEvent.getLastModifiedDateUtc(), containerEvent.getHashKey());
                        writeToS3(s3ArchiveBucket, key, containerEventJson);
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Failed to process transaction : {}", ex.getMessage(), ex);
            throw new VisibilityS3ArchiveException(String.format("Failed to write ContainerEvent to S3 for Key Id -> %s", containerEvent), ex);
        }
        return true;
    }

    private void writeToS3(String s3ArchiveBucketName, String key, String content) {
        s3Client.putObject(s3ArchiveBucketName, key, content);
        String s3Path = String.format("s3://%s/%s", s3ArchiveBucketName, key);
        log.info("Wrote content to location: {}", s3Path);
    }

}
