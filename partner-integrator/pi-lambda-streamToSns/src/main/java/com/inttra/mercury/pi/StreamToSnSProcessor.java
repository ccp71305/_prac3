package com.inttra.mercury.pi;

import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sns.model.PublishRequest;
import com.amazonaws.util.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;


public class StreamToSnSProcessor implements RequestHandler<DynamodbEvent, DynamodbEvent> {

    private String topicArn;
    private AmazonSNS snsClient;
    private ObjectMapper jsonMapper;

    public StreamToSnSProcessor() {
        snsClient = AmazonSNSClientBuilder.defaultClient();
        jsonMapper = JsonHelper.newObjectMapper();
        topicArn = System.getenv("snsTopicArn");
        if(StringUtils.isNullOrEmpty(topicArn)) {
            throw new RuntimeException("sns topic arn is missing. please check the environment parameters.");
        }
    }

    @Override
    public DynamodbEvent handleRequest(DynamodbEvent dynamodbEvent, Context context) {
        LambdaLogger logger = context.getLogger();
        logger.log("DynamoDB Stream to SNS processor started....START");

        try {
            for (DynamodbEvent.DynamodbStreamRecord record : dynamodbEvent.getRecords()) {
                logger.log("OperationType.fromValue(record.getEventName() -> " + OperationType.fromValue(record.getEventName()));
                if (OperationType.INSERT.equals(OperationType.fromValue(record.getEventName()))) {
                    logger.log("Insert .....");
                    String message = JsonHelper.toJson(jsonMapper, record);
                    logger.log("Record to publish: " + message);
                    PublishRequest publishReq = new PublishRequest().withTopicArn(topicArn).withMessage(message);
                    snsClient.publish(publishReq);
                    logger.log("Record Published: ");
                }
                logger.log("Exit .....");
            }
        } catch (Exception e) {
            logger.log("Cannot send notification to SNS service due to error :" + e.getMessage());
        } finally {
            logger.log("DynamoDB Stream to SNS processor ended...END");
        }

        return null;
    }
}
