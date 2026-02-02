package com.inttra.mercury.optionalvalidations.archive;

import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.AttributeValue;
import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class OVS3Archiver implements RequestHandler<SQSEvent, Boolean> {

    private String s3ArchiveBucket;
    private AmazonS3 s3Client;
    private ObjectMapper mapper;


    public OVS3Archiver() {
        this(HandlerSupport.getS3ArchiveBucket(),
                HandlerSupport.newS3Client(),
                HandlerSupport.getObjectMapper());
    }

    public OVS3Archiver(String s3ArchiveBucket,
                                    AmazonS3 s3Client,
                                    ObjectMapper objectMapper) {
        try {
            this.s3ArchiveBucket = s3ArchiveBucket;
            this.s3Client = s3Client;
            this.mapper = objectMapper;
        } catch (Exception e) {
            log.error("Failed to initialize OVS3Archiver", e);
        }
    }


    @Override
    public Boolean handleRequest(SQSEvent sqsEvent, Context context) {
        try {
            for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
                SNS sns = mapper.readValue(sqsMessage.getBody(), SNS.class);
                DynamodbEvent dynamodbEvent = extractDynamoDbEvent(mapper, sns);

                for (DynamodbStreamRecord dynamodbStreamRecord : dynamodbEvent.getRecords()) {
                    if(!isValidRecord(dynamodbStreamRecord, sns)) {
                        return true;
                    }

                    Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
                    String sequenceNumber = dynamodbStreamRecord.getDynamodb().getSequenceNumber();
                    String dynamoDbId = keys.get("hashKey").getS();
                    String filename = generateFileName(sequenceNumber, dynamodbStreamRecord.getEventName(), dynamoDbId);

                    processRecordByType(dynamodbStreamRecord, filename);
                }
            }
        } catch (Exception ex) {
            log.error("Failed to process OV stream : {}\n", ex.getMessage(), ex);
            throw new RuntimeException(String.format("Failed to write OV to S3 %s", sqsEvent), ex);
        } finally {
            log.info("Time to run = {}ms", (System.currentTimeMillis()));
        }

        return true;
    }

    public String generateFileName(String sequenceNumber, String action, String dynamoDbId) {
        return String.format("%s_%s_%s.json", sequenceNumber, action, dynamoDbId);
    }

    private void processRecordByType(DynamodbStreamRecord record, String filename) {
        switch (OperationType.fromValue(record.getEventName())) {
            case INSERT:
            case MODIFY:
                handleUpsert(record, filename);
                break;

            case REMOVE:
                handleDelete(record, filename);
                break;
        }
    }

    private void handleUpsert(DynamodbStreamRecord record, String filename) {
        Map<String, Object> ov = getOptionalValidation(record.getDynamodb().getNewImage(), record.getEventName());
        String upsertRecordJson = mapToString(ov);
        writeToS3(s3ArchiveBucket, filename, upsertRecordJson);
    }

    private void handleDelete(DynamodbStreamRecord record, String filename) {
        // set activeFlag false to indicate that the optionalvalidation is deleted
        Map<String, AttributeValue> deletedRecord = record.getDynamodb().getOldImage();
        deletedRecord.put("activeFlag", new AttributeValue("false"));

        Map<String, Object> ov = getOptionalValidation(deletedRecord, record.getEventName());
        String upsertRecordJson = mapToString(ov);
        writeToS3(s3ArchiveBucket, filename, upsertRecordJson);
    }

    private Map<String, Object> getOptionalValidation(Map<String, AttributeValue> ov, String eventName) {
        Map<String, Object> result = new HashMap<>();
        result.put("action", eventName);
        result.put("timestamp", DateTime.now());
        result.put("hashKey", ov.get("hashKey").getS());
        result.put("optionalvalidation", flattenObject(ov));
        return result;
    }

    public DynamodbEvent extractDynamoDbEvent(ObjectMapper mapper, SNS sns) {

        try {
            if (sns == null || sns.getMessage() == null || sns.getMessage().trim().isEmpty()) {
                log.warn("OV SQS did not contain a valid SNS message");
                return null;
            }
            return mapper.readValue(sns.getMessage(), DynamodbEvent.class);
        } catch (IOException e) {
            log.error("Could not extract DynamoDb Event {}", sns.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    public boolean isValidRecord(DynamodbStreamRecord dynamodbStreamRecord, SNS sns) {
        if (null == dynamodbStreamRecord) {
            log.warn("Invalid OV DynamoDB Event {}", sns.getMessage());
            return false;
        } else if (null == dynamodbStreamRecord.getEventName() ||
                   dynamodbStreamRecord.getEventName().isEmpty() ||
                   dynamodbStreamRecord.getEventName().isBlank()) {
            log.warn("OV DynamoDB event name not provided: {}", sns.getMessage());
            return false;
        } else if (null == dynamodbStreamRecord.getDynamodb()) {
            log.warn("OV DynamoDB Record not provided {}", sns.getMessage());
            return false;
        } else if (null == dynamodbStreamRecord.getDynamodb().getKeys() ||
                   dynamodbStreamRecord.getDynamodb().getKeys().isEmpty()) {
            log.warn("No keys found for OV DynamoDB Record - {}", dynamodbStreamRecord.getDynamodb());
            return false;
        }
        return true;
    }

    public String mapToString(Map<String, Object> source) {
        if (source != null) {
            try {
                return mapper.writeValueAsString(source);
            } catch (IOException e) {
                log.warn("Could not convert source {}", source, e);
            }
        }
        return null;
    }

    private Map<String, Object> flattenObject(Map<String, AttributeValue> source) {
        Map<String, Object> result = new HashMap<>();
        for (Map.Entry<String, AttributeValue> entry : source.entrySet()) {
            result.put(entry.getKey(), extractValue(entry.getValue()));
        }
        return result;
    }

    private Object extractValue(AttributeValue attr) {
        if (attr.getS() != null) {
            return attr.getS();
        } else if (attr.getN() != null){
            return Integer.parseInt(attr.getN());
        } else if (attr.getBOOL() != null){
            return attr.getBOOL();
        } else if (attr.getM() != null) {
            Map<String, Object> nested = new HashMap<>();
            for (Map.Entry<String, AttributeValue> e : attr.getM().entrySet()) {
                if (e.getKey().equals("chargeTypes")) {
                    if (e.getValue().getNULL() != null) {
                        nested.put(e.getKey(), null);
                    } else if (e.getValue().getS() != null) {
                        try {
                            List<String> arrayValue = mapper.readValue(e.getValue().getS(), List.class);
                            nested.put(e.getKey(), arrayValue);
                        } catch (JsonProcessingException ex) {
                            throw new RuntimeException(ex);
                        }
                    }
                } else {
                    nested.put(e.getKey(), extractValue(e.getValue()));
                }
            }
            return nested;
        } else if (attr.getL() != null) {
            return attr.getL().stream().map(this::extractValue).toList();
        }
        return null;
    }

    private void writeToS3(String s3ArchiveBucketName, String fileName, String content) {
        String key = createS3Key(OffsetDateTime.now(ZoneOffset.UTC), fileName);
        String s3Path = String.format("s3://%s/%s", s3ArchiveBucketName, key);
        s3Client.putObject(s3ArchiveBucketName, key, content);
        log.info("Wrote content to location: {}", s3Path);
    }

    private String createS3Key(OffsetDateTime offsetDateTime, String fileName) {
        return String.format("%d/%02d/%02d/%s",
                offsetDateTime.getYear(),
                offsetDateTime.getMonth().getValue(),
                offsetDateTime.getDayOfMonth(),
                fileName);
    }
}
