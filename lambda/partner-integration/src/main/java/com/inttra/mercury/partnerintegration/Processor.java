package com.inttra.mercury.partnerintegration;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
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
import java.util.Map;

public class Processor {

    private Authorizer authorizer;

    public Processor() throws IOException {
        this(Utils.getAuthorizer());
    }

    public Processor(Authorizer authorizer) {
        this.authorizer = authorizer;
    }

    public void handleRequest(SQSEvent sqsEvent, Context context) throws Exception {
        ObjectMapper objectMapper = Utils.newObjectMapper();
        OutboundService obService = new OutboundService(authorizer, context.getLogger());
        String partnerIntegrationCompanyId = Utils.getEnv("partnerintegrationcompanyid");
        LambdaLogger logger = context.getLogger();
        logger.log(String.format("Partner-Integration CompanyId : %s", partnerIntegrationCompanyId));

        for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
            SNS snsMessage = Utils.fromJson(objectMapper, sqsMessage.getBody(), SNS.class);
            DynamodbEvent dynamoDbEvent = Utils.fromJson(objectMapper, snsMessage.getMessage(), DynamodbEvent.class);
            for (DynamodbStreamRecord dynamoDbRecord: dynamoDbEvent.getRecords()) {
                Map<String, AttributeValue> keys = dynamoDbRecord.getDynamodb().getKeys();
                String bookingId = keys.get("bookingId").getS();
                String sequenceNumber = keys.get("sequenceNumber").getS();
                logger.log(String.format("BookingId : %s , SequenceNumber : %s", bookingId, sequenceNumber));
                boolean response = obService.postPartnerIntegrationSubscriptionRequest(bookingId, sequenceNumber, partnerIntegrationCompanyId);
                logger.log(String.format("Booking Service Post response : %s", response));
            }
        }
    }
}
