package com.inttra.mercury.csbooking.lambda;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.csbooking.service.CargoScreening;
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

    public static final String AMBER_ROAD_USERID_PROPERTY = "amberRoadUserId";

    public static final String AMBER_ROAD_PASSWORD_PROPERTY = "amberRoadPassword";

    public static final String AMBER_ROAD_ENDPOINT_URL_PROPERTY = "amberRoadEndPoint";

    private ObjectMapper objectMapper = HandlerSupport.newObjectMapper();

    private int maxRetries = 5;

    private CargoScreening cargoScreening;

    public CargoScreenHandler() {
        this(new CargoScreening());
    }

    public CargoScreenHandler(CargoScreening cargoScreening) {
        this.cargoScreening = cargoScreening;
        this.maxRetries = HandlerSupport.getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5);
    }

    public boolean handle(SQSEvent sqsEvent) {
        for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
            SNS sns = HandlerSupport.extractSns(objectMapper, sqsMessage);
            DynamodbEvent dynamoDbEvent = HandlerSupport.extractDynamoDbEvent(objectMapper, sns);
            for (DynamodbStreamRecord dynamoDbRecord : dynamoDbEvent.getRecords()) {
                Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getKeys();
                String bookingId = keys.get("bookingId").getS();
                String sequenceNumber = keys.get("sequenceNumber").getS();

                switch (OperationType.fromValue(dynamoDbRecord.getEventName())) {
                    case INSERT:
                    case MODIFY:
                        cargoScreening.process(bookingId, sequenceNumber);
                        break;
                    case REMOVE:
                        break;
                }
            }
        }
        return true;
    }
}