package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.Map;

public class VisibilityS3Archiver implements RequestHandler<SQSEvent, Boolean> {
    private static final Logger log = LoggerFactory.getLogger(VisibilityS3Archiver.class);
    private String s3ArchiveBucket;
    private AmazonS3 s3Client;
    private ObjectMapper mapper;
    private DynamoDB dynamoDB;
    private String containerEventTableName;

    public VisibilityS3Archiver() {
        this(HandlerSupport.getS3ArchiveBucket(),
                HandlerSupport.getDynamodbEnvironment());
    }

    public VisibilityS3Archiver(String s3ArchiveBucket,
                                String dynamoDbEnvironment) {
        this(s3ArchiveBucket,
                dynamoDbEnvironment,
                HandlerSupport.getDynamoDB(),
                HandlerSupport.newS3Client(),
                HandlerSupport.getObjectMapper());
    }

    public VisibilityS3Archiver(String s3ArchiveBucket,
                                String dynamoDbEnvironment,
                                DynamoDB dynamoDB,
                                AmazonS3 s3Client,
                                ObjectMapper objectMapper) {
        try {
            this.s3ArchiveBucket = s3ArchiveBucket;
            this.s3Client = s3Client;
            this.mapper = objectMapper;
            this.dynamoDB = dynamoDB;
            this.containerEventTableName = dynamoDbEnvironment + "_container_events";
        } catch (Exception e) {
            log.error("Failed to initialize", e);
        }
    }

    @Override
    public Boolean handleRequest(SQSEvent sqsEvent, Context context) {
        String dynamoDbId = null;
        long st = System.currentTimeMillis();
        try {
            for (SQSEvent.SQSMessage sqsMessage : sqsEvent.getRecords()) {
                SNSEvent.SNS sns = mapper.readValue(sqsMessage.getBody(), SNSEvent.SNS.class);
                if (sns == null || sns.getMessage() == null || sns.getMessage().trim().isEmpty()) {
                    log.warn("SQS did not contain a valid SNS message");
                    return true;
                }

                DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = mapper.readValue(sns.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
                if (dynamodbStreamRecord == null) {
                    log.warn("Invalid DynamoDB Event {}", sns.getMessage());
                    return true;
                } else if (OperationType.REMOVE == OperationType.fromValue(dynamodbStreamRecord.getEventName()) ||
                        OperationType.INSERT == OperationType.fromValue(dynamodbStreamRecord.getEventName())) {
                    log.warn("Remove DynamoDB Event - skip archive");
                    return true;
                } else if (dynamodbStreamRecord.getDynamodb() == null) {
                    log.warn("DynamoDB Record not provided - Dynamodb Stream Record: {}, {}", dynamodbStreamRecord, sns.getMessage());
                    return true;
                } else if (dynamodbStreamRecord.getDynamodb().getKeys() == null || dynamodbStreamRecord.getDynamodb().getKeys().isEmpty()) {
                    log.warn("No keys found for DynamoDB Record - {}", dynamodbStreamRecord.getDynamodb());
                    return true;
                } else if (!dynamodbStreamRecord.getDynamodb().getKeys().containsKey(HandlerSupport.DYNAMODB_TABLE_PRIMARY_KEY)) {
                    log.warn("No primary key id found for DynamoDB Record Keys - {}", dynamodbStreamRecord.getDynamodb().getKeys());
                    return true;
                }

                dynamoDbId = dynamodbStreamRecord.getDynamodb().getKeys().get(HandlerSupport.DYNAMODB_TABLE_PRIMARY_KEY).getS();
                Table table = dynamoDB.getTable(containerEventTableName);
                GetItemSpec readSpec = new GetItemSpec().withPrimaryKey("id", dynamoDbId).withConsistentRead(true);
                Item item = table.getItem(readSpec);
                if (item != null) {
                    Map<String, Object> itemAsMap = item.asMap();

                    String containerEventSubmissionJson = (String) itemAsMap.getOrDefault("containerEventSubmission", null);
                    Map<String, Object> containerEventSubmission = stringToMap(containerEventSubmissionJson);
                    if (containerEventSubmission != null) {

                        String enrichedPropertiesJson = (String) itemAsMap.getOrDefault("enrichedProperties", null);
                        Map<String, Object> enrichedProperties = stringToMap(enrichedPropertiesJson);
                        String statusCode = getStatusCode(enrichedProperties);
                        if (ProcessingConstants.GPS_EVENT_CODE.equalsIgnoreCase(statusCode)) {
                            log.warn("GPS Event - Ignoring container event id {}", dynamoDbId);
                            return true;
                        }

                        String metaDataJson = (String) itemAsMap.getOrDefault("metaData", null);
                        Map<String, Object> metaData = stringToMap(metaDataJson);

                        if (enrichedProperties != null) {
                            Map<String, Object> transportationDetails = (Map<String, Object>) containerEventSubmission.getOrDefault("transportationDetails", null);
                            if (transportationDetails != null) {
                                Map<String, Object> resolvedTransportationLocation = (Map<String, Object>) enrichedProperties.getOrDefault("transportationLocationGeography", null);
                                if (resolvedTransportationLocation != null) {
                                    List<Map<String, Object>> transportationLocations = (List<Map<String, Object>>) transportationDetails.getOrDefault("transportationLocations", null);
                                    if (transportationLocations != null) {
                                        transportationLocations.forEach(transportationLocationMap -> {
                                            String locationType = (String) transportationLocationMap.getOrDefault("locationType", "null");
                                            String identifierType = (String) transportationLocationMap.getOrDefault("identifierType", "null");
                                            String identifierValue = (String) transportationLocationMap.getOrDefault("identifierValue", "null");
                                            String key = locationType + " : " + identifierType + " : " + identifierValue;
                                            Map<String, Object> resolvedLocation = (Map<String, Object>) resolvedTransportationLocation.getOrDefault(key, null);
                                            transportationLocationMap.put("resolvedLocation", resolvedLocation);
                                        });
                                    }
                                }
                            }
                            enrichedProperties.remove("transportationLocationGeography");
                        }
                        itemAsMap.put("containerEventSubmission", containerEventSubmission);
                        itemAsMap.put("enrichedProperties", enrichedProperties);
                        itemAsMap.put("metaData", metaData);

                        String containerEventJson = mapToString(itemAsMap);
                        String s3Key = createS3Key(OffsetDateTime.now(ZoneOffset.UTC), dynamoDbId);
                        writeToS3(s3ArchiveBucket, s3Key, containerEventJson);
                        return true;
                    }
                }
                log.warn("Invalid container event id {}", dynamoDbId);
            }
        } catch (Exception ex) {
            log.error("Failed to process transaction : {}\n", ex.getMessage(), ex);
            throw new VisibilityS3ArchiveException(String.format("Failed to write ContainerEvent to S3 for Key Id -> %s", dynamoDbId), ex);
        } finally {
            log.info("Time to run = {}ms", (System.currentTimeMillis() - st));
        }
        return true;
    }

    private void writeToS3(String s3ArchiveBucketName, String key, String content) {
        String s3Path = String.format("s3://%s/%s", s3ArchiveBucketName, key);
        s3Client.putObject(s3ArchiveBucketName, key, content);
        log.info("Wrote content to location: {}", s3Path);
    }

    private String createS3Key(OffsetDateTime offsetDateTime, String id) {
        return String.format("%d/%02d/%02d/%02d/%s",
                offsetDateTime.getYear(),
                offsetDateTime.getMonth().getValue(),
                offsetDateTime.getDayOfMonth(),
                offsetDateTime.getHour(),
                id);
    }

    private String getStatusCode(Map<String, Object> enrichmentProperties) {
        if (enrichmentProperties != null) {
            Map<String, Object> statusEventCode = (Map<String, Object>) enrichmentProperties.getOrDefault("statusEventCode", null);
            if (statusEventCode != null) {
                return (String) statusEventCode.getOrDefault("eventCode", null);
            }
        }
        return null;
    }

    private Map<String, Object> stringToMap(String source) {
        if (source != null && !source.trim().isEmpty()) {
            try {
                return mapper.readValue(source, new TypeReference<Map<String, Object>>() {
                });
            } catch (IOException e) {
                log.warn("Could not parse source {}", source, e);
            }
        }
        return null;
    }

    private String mapToString(Map<String, Object> source) {
        if (source != null) {
            try {
                return mapper.writeValueAsString(source);
            } catch (IOException e) {
                log.warn("Could not convert source {}", source, e);
            }
        }
        return null;
    }
}
