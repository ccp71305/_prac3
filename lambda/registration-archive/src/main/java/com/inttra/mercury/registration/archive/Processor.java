package com.inttra.mercury.registration.archive;


import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.kms.model.NotFoundException;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.inttra.mercury.registration.archive.util.HandlerSupport;
import com.inttra.mercury.registration.archive.util.JsonSupport;
import com.inttra.mercury.registration.archive.util.Retry;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;

@Slf4j
public class Processor implements RequestHandler<DynamodbEvent, Boolean> {

    private static final int MAX_RETRY_PROP = 3;
    private Table dymoDBTable;
    private AmazonS3 s3;
    private String s3bucketName;

    private static final String HASHKEY_REGISTRATION_ID = "registrationId";
    private static final String ATTR_SUBMITTED_ON = "submittedOn";

    private Processor() {
        this(new DynamoDB(AmazonDynamoDBClientBuilder.standard()
                        .withClientConfiguration(new ClientConfiguration().withMaxErrorRetry(MAX_RETRY_PROP))
                        .withRegion(HandlerSupport.getAWSRegion())
                        .build()).getTable(HandlerSupport.getTableName()),
                AmazonS3ClientBuilder.standard()
                .withClientConfiguration(new ClientConfiguration().withMaxErrorRetry(MAX_RETRY_PROP))
                .build(), HandlerSupport.getS3BucketName());

    }

    public Processor(Table dynamoTable, AmazonS3 s3, String s3bucketName) {
        this.dymoDBTable = dynamoTable;
        this.s3 = s3;
        this.s3bucketName = s3bucketName;
    }


    /**
     * Handles a Lambda Function request
     *
     * @param input   The Lambda Function input
     * @param context The Lambda execution environment context object.
     * @return The Lambda Function output
     */
    @Override
    public Boolean handleRequest(DynamodbEvent dynamodbEvent, Context context) {
        if(dynamodbEvent != null && dynamodbEvent.getRecords() != null) {
            for (DynamodbEvent.DynamodbStreamRecord record : dynamodbEvent.getRecords()) {
                OperationType recordOperationType = OperationType.fromValue(record.getEventName());
                if(recordOperationType == OperationType.INSERT || recordOperationType == OperationType.MODIFY) {
                    String registrationId = record.getDynamodb().getKeys().get(HASHKEY_REGISTRATION_ID).getS();
                    log.debug("Archiving registration started: " + registrationId);
                    Item registrationItem = getRegistration(registrationId);
                    if(registrationItem == null) {
                        throw new NotFoundException("No record found for registrationId: " + registrationId);
                    }
                    archiveRegistration(registrationItem);
                }
            }
        }
        return true;
    }


    private Item getRegistration(String registrationId) {


        return new Retry<GetItemSpec, Item>(MAX_RETRY_PROP, dymoDBTable::getItem)
                .apply(new GetItemSpec().withPrimaryKey(HASHKEY_REGISTRATION_ID, registrationId));
    }

    private void archiveRegistration(Item registrationItem) {
        Retry<Item, String> retryS3Write = new Retry<>(MAX_RETRY_PROP, this::writeToS3);
        String s3Url = retryS3Write.apply(registrationItem);
        log.info("Registration archived: " + s3Url);
    }

    private String writeToS3(Item registrationItem) {
        OffsetDateTime submittedOn = unconvert(registrationItem.getString(ATTR_SUBMITTED_ON));
        String registrationId = registrationItem.getString(HASHKEY_REGISTRATION_ID);
        String key = calcKey(submittedOn,registrationId);
        s3.putObject(s3bucketName, key , JsonSupport.toJsonString(registrationItem.asMap()));
        return String.format("s3://%s/%s", s3bucketName, key);
    }

    private OffsetDateTime unconvert(String date) {
        try {
            return date != null ? OffsetDateTime.parse(date, DateTimeFormatter.ISO_DATE_TIME) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private final String calcKey(OffsetDateTime instant, String registrationId) {
        if(instant != null) {
            return String.format("%d/%02d/%02d/%02d/%s",
                    instant.get(ChronoField.YEAR),
                    instant.get(ChronoField.MONTH_OF_YEAR),
                    instant.get(ChronoField.DAY_OF_MONTH),
                    instant.get(ChronoField.HOUR_OF_DAY),
                    registrationId);
        }
        else {
            return String.format("MISSING_SUBMITTED_TIME/%s", registrationId);
        }
    }
}
