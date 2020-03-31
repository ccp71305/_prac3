package com.inttra.mercury.csbooking.lambda;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class CargoScreenHandler {

    static {
        HandlerSupport.configureLogging();
    }

    public static final String MAX_RETRIES_PROPERTY = "maxRetries";

    public static final String CONN_TIMEOUT_MILLIS_PROPERTY = "connTimeoutMillis";

    public static final String READ_TIMEOUT_MILLIS_PROPERTY = "readTimeoutMillis";

    public static final String AWS_DEFAULT_REGION_PROPERTY = "AWS_DEFAULT_REGION";

    public static final String ELASTICSEARCH_ENDPOINT_URL_PROPERTY = "elasticsearchEndpointUrl";

    public static final String DYNAMODB_ENVIRONMENT_PROPERTY = "dynamoDbEnvironment";

    private ObjectMapper objectMapper = HandlerSupport.newObjectMapper();

    private int maxRetries = 5;

    public CargoScreenHandler() {
        this.maxRetries = HandlerSupport.getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5);
    }

    public boolean handle(SQSEvent sqsEvent) {
        for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
            SNS sns = HandlerSupport.extractSns(objectMapper, sqsMessage);
            DynamodbStreamRecord dynamodbStreamRecord = HandlerSupport.extractDynamoDbStreamRecord(objectMapper, sns);

            Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
            if (!keys.keySet().contains("id")) {
                throw new RuntimeException("id key not found.");
            }
            try {
                log.info("Id -> " + keys.get("id").getS());
                log.info("SequenceNumber -> " + keys.get("sequenceNumber").getS());
                switch (OperationType.fromValue(dynamodbStreamRecord.getEventName())) {
                    case INSERT:
                    case MODIFY:
                        /*
                        TODO : Add Code here
                         */
                        break;
                    case REMOVE:
                        break;
                }
            } catch (Exception ex) {
                log.error("Error in CargoScreenHandler, Keys - " + keys.get("id").getS()
                        + ", SequenceNumber - " + keys.get("sequenceNumber").getS(), ex);
            }
        }
        return true;
    }
}