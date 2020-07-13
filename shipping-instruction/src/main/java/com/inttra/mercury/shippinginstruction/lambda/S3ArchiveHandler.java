package com.inttra.mercury.shippinginstruction.lambda;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.model.SIContract;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.temporal.ChronoField;
import java.util.Map;

@Slf4j
public class S3ArchiveHandler {
    public static final String S3_ARCHIVE_BUCKET_PROPERTY = "s3ArchiveBucket";
    public static final String DYNAMODB_KEY_ID = "id";
    public static final String DYNAMODB_KEY_SEQUENCE_NUMBER = "sequenceNumber";
    public static final int DEFAULT_MAX_RETRIES = 5;
    private static final ObjectMapper OBJECT_MAPPER = HandlerSupport.newObjectMapper();
    static {
        HandlerSupport.configureLogging();
    }

    private final SIDao siDao;
    private final AmazonS3 s3Client;
    private final String s3ArchiveBucket;

    public S3ArchiveHandler() {
        this(HandlerSupport.getenv(S3_ARCHIVE_BUCKET_PROPERTY, x -> x)
                , HandlerSupport.newSIDao()
                , AmazonS3ClientBuilder.standard()
                        .withClientConfiguration(
                                new ClientConfiguration()
                                        .withMaxErrorRetry(HandlerSupport.getenv(HandlerSupport.MAX_RETRIES_PROPERTY, Integer::parseInt, DEFAULT_MAX_RETRIES))
                        ).build()
        );
    }

    public S3ArchiveHandler(String s3ArchiveBucket, SIDao siDao, AmazonS3 s3Client) {
        this.s3ArchiveBucket = s3ArchiveBucket;
        this.siDao = siDao;
        this.s3Client = s3Client;
    }

    public boolean handle(SQSEvent sqsEvent) {
        for (SQSEvent.SQSMessage sqsMessage : sqsEvent.getRecords()) {
            SNSEvent.SNS sns = HandlerSupport.extractSns(OBJECT_MAPPER, sqsMessage);
            DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = HandlerSupport.extractDynamoDbStreamRecord(OBJECT_MAPPER, sns);

            Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
            String id = keys.containsKey(DYNAMODB_KEY_ID) ? keys.get(DYNAMODB_KEY_ID) .getS() : null;
            String sequenceNumber =  keys.containsKey(DYNAMODB_KEY_SEQUENCE_NUMBER) ? keys.get(DYNAMODB_KEY_SEQUENCE_NUMBER) .getS() : null;
            if (id == null) {
                throw new S3ArchiveHandlerException(String.format("DynamoDB Key '%s' was not found in Keys.",DYNAMODB_KEY_ID));
            }
            if (sequenceNumber == null) {
                throw new S3ArchiveHandlerException(String.format("DynamoDB Key '%s' was not found in Keys.",DYNAMODB_KEY_SEQUENCE_NUMBER));
            }
            try {
                log.info("Key Id -> {}", id);
                log.info("SequenceNumber -> {}", sequenceNumber);

                SIVersion siVersion = siDao.load(id, sequenceNumber);
                String siJson = siVersion.getContract();
                SIContract siContract = OBJECT_MAPPER.readValue(siJson, SIContract.class);

                switch (OperationType.fromValue(dynamodbStreamRecord.getEventName())) {
                    case INSERT:
                        String key = calcKey(siContract.getCreationDatetime().getLocalDateTime(), siContract.getInttraReference(), siContract.getVersionId());
                        writeToS3(s3ArchiveBucket, key, siJson);
                        break;

                    case MODIFY:
                        log.warn("Received a modified SI - not writing to S3");
                        break;

                    case REMOVE:
                        log.warn("Received a deleted SI - not writing to S3");
                        break;
                }
            } catch (Exception ex) {
                log.error("Error writing SI to S3. Key Id -> {}, SequenceNumber -> {}", id, sequenceNumber, ex);
                throw new S3ArchiveHandlerException("Failed to write SI to S3", ex);
            }
        }
        return true;
    }

    private String calcKey(LocalDateTime createDate, String parentSiId, String siId) {
        return String.format("%d/%02d/%02d/%02d/%s_%s",
                createDate.get(ChronoField.YEAR),
                createDate.get(ChronoField.MONTH_OF_YEAR),
                createDate.get(ChronoField.DAY_OF_MONTH),
                createDate.get(ChronoField.HOUR_OF_DAY),
                parentSiId,
                siId);
    }

    private String writeToS3(String s3BucketName, String key, String content) {
        s3Client.putObject(s3BucketName, key, content);
        String url = String.format("s3://%s/%s", s3BucketName, key);
        log.info("wrote content to location: {}", url);
        return url;
    }
}
