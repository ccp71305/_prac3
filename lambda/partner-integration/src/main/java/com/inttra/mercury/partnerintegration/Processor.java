package com.inttra.mercury.partnerintegration;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.authhelper.Authorizer;
import com.inttra.mercury.partnerintegration.booking.OutboundService;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

public class Processor {

    private Authorizer authorizer;
    private static final String PARTNER_INTTRACOMPANY_ID = "partnerintegrationcompanyid";
    private static final String BOOKING_ID_KEY = "bookingId";
    private static final String SEQUENCE_NUMBER_KEY = "sequenceNumber";

    public Processor() throws IOException {
        this(Utils.getAuthorizer());
    }

    public Processor(Authorizer authorizer) {
        this.authorizer = authorizer;
    }

    public void handleRequest(SQSEvent sqsEvent, Context context) throws Exception {
        ObjectMapper objectMapper = Utils.newObjectMapper();
        OutboundService obService = new OutboundService(authorizer, context.getLogger());
        String partnerIntegrationCompanyId = Utils.getEnv(PARTNER_INTTRACOMPANY_ID);
        LambdaLogger logger = context.getLogger();
        logger.log(String.format("Partner-Integration CompanyId : %s %s", partnerIntegrationCompanyId, System.lineSeparator()));

        for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
            SNS snsMessage = Utils.fromJson(objectMapper, sqsMessage.getBody(), SNS.class);
            DynamodbEvent dynamoDbEvent = Utils.fromJson(objectMapper, snsMessage.getMessage(), DynamodbEvent.class);
            for (DynamodbStreamRecord dynamoDbRecord: dynamoDbEvent.getRecords()) {
                if (OperationType.INSERT.equals(OperationType.fromValue(dynamoDbRecord.getEventName()))) {
                    Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getKeys();
                    if (!keys.keySet().containsAll(Arrays.asList(BOOKING_ID_KEY, SEQUENCE_NUMBER_KEY))) {
                        throw new Exception("BookingId or SequenceNumber keys not found.");
                    }
                    String bookingId = keys.get(BOOKING_ID_KEY).getS();
                    String sequenceNumber = keys.get(SEQUENCE_NUMBER_KEY).getS();

                    logger.log(String.format("BookingId : %s , SequenceNumber : %s %s", bookingId, sequenceNumber, System.lineSeparator()));
                    boolean response = obService.postPartnerIntegrationSubscriptionRequest(bookingId, sequenceNumber, partnerIntegrationCompanyId);
                    logger.log(String.format("Booking Service Post response : %s %s", response, System.lineSeparator()));
                }
            }
        }
    }
}
