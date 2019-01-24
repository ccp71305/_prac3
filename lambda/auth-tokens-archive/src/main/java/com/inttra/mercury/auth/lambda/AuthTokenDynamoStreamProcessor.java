package com.inttra.mercury.auth.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sns.model.PublishRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public class AuthTokenDynamoStreamProcessor implements RequestHandler<DynamodbEvent, DynamodbEvent> {

    private String topicArn;
    private AmazonSNS snsClient;
    private ObjectMapper jsonMapper;

    public AuthTokenDynamoStreamProcessor() {
        snsClient = AmazonSNSClientBuilder.defaultClient();
        jsonMapper = JsonHelper.newObjectMapper();
        topicArn = System.getenv("snsTopicArn");
    }

    /**
     * Captures Dynamo Streams from the token auth token table and writes to SNS
     */
    @Override
    public DynamodbEvent handleRequest(DynamodbEvent dynamodbEvent, Context context) {
        LambdaLogger logger = context.getLogger();
        logger.log("Webhook runner started");

        final List<DynamodbEvent.DynamodbStreamRecord> records = dynamodbEvent.getRecords();

        try {
            for (DynamodbStreamRecord record : records) {
                PublishRequest publishReq = new PublishRequest().withTopicArn(topicArn).withMessage(JsonHelper.toJson(jsonMapper, record));
                snsClient.publish(publishReq);
                logger.log("Record Published: " + record.toString());
            }
        } catch (Exception e) {
            logger.log("Cannot send notification to SNS service due to error :" + e.getMessage());
        } finally {
            logger.log("Webhook runner terminated");
        }

        return null;
    }

}
