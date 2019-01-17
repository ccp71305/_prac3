package com.inttra.mercury.auth.lambda;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.util.JsonSupport;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class AuthTokenSQStoS3Processor {

    public final String S3_ARCHIVE_BUCKET_PROPERTY;

    private ObjectMapper objectMapper;

    private AmazonS3 s3;

    public AuthTokenSQStoS3Processor() {
        this.s3 = AmazonS3ClientBuilder.standard().build();
        objectMapper = JsonHelper.newObjectMapper();
        S3_ARCHIVE_BUCKET_PROPERTY = System.getenv("s3BucketName");
    }

    /**
     * Listens to SQS, gets Dynamo Records from SQS and writes to S3 - token hashKey is the S3 file name
     */
    public boolean handle(SQSEvent sqsEvent, Context context) {
        LambdaLogger logger = context.getLogger();
        logger.log("Webhook runner started");

        try {
            for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
                SNS sns = extractSns(objectMapper, sqsMessage);
                DynamodbStreamRecord dynamodbStreamRecord = extractDynamoDbRecord(objectMapper, sns);

                Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
                String s3URL = writeToS3(keys.get("hashKey").getS(), JsonHelper.toJson(objectMapper, dynamodbStreamRecord));

                logger.log("Message Recorded" + s3URL);
            }
        } catch (Exception e) {
            logger.log("Failure to read SQS and Publish to S3" + e.getMessage());
        } finally {
            logger.log("Webhook runner terminated");
        }
        return true;
    }

    /**
     * Writes to S3 - Key = yyyy/mm/dd/hashKey (nested folders)
     */
    public String writeToS3(String hashKey, String dynamoRecord) {
        String key = getDate() + "/" + hashKey;
        s3.putObject(S3_ARCHIVE_BUCKET_PROPERTY, key, dynamoRecord);
        String url = String.format("s3://%s/%s", S3_ARCHIVE_BUCKET_PROPERTY, key);
        return url;
    }

    private String getDate() {
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
        Date date = new Date();
        return dateFormat.format(date);
    }

    /**
     * Extract a DynamoDB event from an SNS event using the supplied ObjectMapper to
     * parse the data.
     */
    static DynamodbStreamRecord extractDynamoDbRecord(ObjectMapper objectMapper, SNS sns) {
        return JsonSupport.fromJson(objectMapper, sns.getMessage(), DynamodbStreamRecord.class);
    }

    /**
     * Extract a SNS event from a SQS event using the supplied ObjectMapper to
     * parse the data.
     */
    static SNS extractSns(ObjectMapper objectMapper, SQSMessage sqsMessage) {
        return JsonSupport.fromJson(objectMapper, sqsMessage.getBody(), SNS.class);
    }

}
