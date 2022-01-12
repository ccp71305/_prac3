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


public class StreamStatusEventsToSnsProcessor implements RequestHandler<DynamodbEvent, DynamodbEvent> {

    private String topicArn;
    private String allEventsTopicArn;
    private AmazonSNS snsClient;
    private ObjectMapper jsonMapper;

    public StreamStatusEventsToSnsProcessor() {
        snsClient = AmazonSNSClientBuilder.defaultClient();
        jsonMapper = JsonHelper.newObjectMapper();
        topicArn = System.getenv("snsTopicArn");
        allEventsTopicArn = System.getenv("allEventsSnsTopicArn");
        if (StringUtils.isNullOrEmpty(topicArn)) {
            throw new RuntimeException("sns topic arn is missing. please check the environment parameters.");
        }
        if (StringUtils.isNullOrEmpty(allEventsTopicArn)) {
            throw new RuntimeException("sns topic arn for all events is missing. please check the environment parameters.");
        }
    }

    @Override
    public DynamodbEvent handleRequest(DynamodbEvent dynamodbEvent, Context context) {
        LambdaLogger logger = context.getLogger();
        logger.log("DynamoDB Stream to SNS processor started.");

        try {
            for (DynamodbEvent.DynamodbStreamRecord record : dynamodbEvent.getRecords()) {
                String message = JsonHelper.toJson(jsonMapper, record);
                logger.log("Record to publish: " + message);
                PublishRequest publishReq = null;
                switch (OperationType.fromValue(record.getEventName())) {
                    case INSERT:
                    case REMOVE:
                        publishReq = new PublishRequest().withTopicArn(topicArn).withMessage(message);
                        snsClient.publish(publishReq);

                        publishReq = new PublishRequest().withTopicArn(allEventsTopicArn).withMessage(message);
                        snsClient.publish(publishReq);
                        logger.log(String.format("Record Published: to %s and %s", topicArn, allEventsTopicArn));
                        break;

                    case MODIFY:
                        publishReq = new PublishRequest().withTopicArn(allEventsTopicArn).withMessage(message);
                        snsClient.publish(publishReq);
                        logger.log("Record Published: to " + allEventsTopicArn);
                        break;
                }
            }
        } catch (Exception e) {
            logger.log("Cannot send notification to SNS service due to error :" + e.getMessage());
        } finally {
            logger.log("DynamoDB Stream to SNS processor ended.");
        }

        return null;
    }
}
