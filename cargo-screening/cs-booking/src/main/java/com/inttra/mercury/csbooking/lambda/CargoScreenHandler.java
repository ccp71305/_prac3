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
import com.inttra.mercury.csbooking.service.NonRecoverableException;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class CargoScreenHandler {

    static {
        HandlerSupport.configureLogging();
    }

    public static final String CONN_TIMEOUT_MILLIS_PROPERTY = "connTimeoutMillis";
    public static final String READ_TIMEOUT_MILLIS_PROPERTY = "readTimeoutMillis";
    public static final String AWS_DEFAULT_REGION_PROPERTY = "AWS_DEFAULT_REGION";
    public static final String ELASTICSEARCH_ENDPOINT_URL_PROPERTY = "elasticsearchEndpointUrl";
    private static final String AMBER_ROAD_CALL_ENABLE_PROPERTY = "amberRoadCallEnabled";
    public static final String AMBER_ROAD_USERID_PROPERTY = "amberRoadUserId";
    public static final String AMBER_ROAD_PASSWORD_PROPERTY = "amberRoadPassword";
    public static final String AMBER_ROAD_ENDPOINT_URL_PROPERTY = "amberRoadEndPoint";
    public static final String AMBER_ROAD_CONN_TIMEOUT_MILLIS = "amberRoadConnTimeoutMillis";
    public static final String AMBER_ROAD_READ_TIMEOUT_MILLIS = "amberRoadReadTimeoutMillis";

    private ObjectMapper objectMapper = HandlerSupport.newObjectMapper();
    private boolean enableCargoScreen;
    private CargoScreening cargoScreeningService;

    public CargoScreenHandler() {
        this(new CargoScreening(), HandlerSupport.getenv(AMBER_ROAD_CALL_ENABLE_PROPERTY, x -> x));
    }

    public CargoScreenHandler(CargoScreening cargoScreeningService, String enableCargoScreening) {
        this.cargoScreeningService = cargoScreeningService;
        this.enableCargoScreen = Boolean.valueOf(SSMParameterLookUp.lookup(enableCargoScreening));
    }

    public boolean handle(SQSEvent sqsEvent) {
        for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
            SNS sns = HandlerSupport.extractSns(objectMapper, sqsMessage);
            DynamodbEvent dynamoDbEvent = HandlerSupport.extractDynamoDbEvent(objectMapper, sns);
            for (DynamodbStreamRecord dynamoDbRecord : dynamoDbEvent.getRecords()) {
                Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getKeys();
                String bookingId = keys.get("bookingId").getS();
                String sequenceNumber = keys.get("sequenceNumber").getS();
                log.info(String.format("Processing booking with bookingId:%s and sequenceNumber:%s", bookingId, sequenceNumber));
                switch (OperationType.fromValue(dynamoDbRecord.getEventName())) {
                    case INSERT:
                    case MODIFY:
                        try {
                            if (enableCargoScreen)
                                cargoScreeningService.process(bookingId, sequenceNumber);
                        } catch (NonRecoverableException ex) {
                            log.error(String.format("Error processing id: %s , sequence: %s ",
                                    bookingId, sequenceNumber), ex);
                        } catch (Exception ex) {
                            log.error(String.format("Retry...Error processing id: %s , sequence: %s ",
                                    bookingId, sequenceNumber), ex);
                            throw ex;
                        }
                        break;
                    case REMOVE:
                        break;
                }
            }
        }
        return true;
    }
}