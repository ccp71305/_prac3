package com.inttra.mercury.bookingoutbound.reprocess;

import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.util.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.inttra.mercury.authhelper.Authorizer;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class BookingOutboundReprocess implements RequestHandler<SNSEvent, Boolean> {
    private final static ObjectMapper om = new ObjectMapper();
    private final Authorizer authorizer;
    private final String INTTRA_REF_NUMBER = "inttraRefNumber";
    private final String SEQUENCE_NUMBER = "sequenceNumber";
    private final String WORKFLOW_ID = "workflowId";
    private final String PARENT_WORKFLOW_ID = "parentWorkflowId";
    private final String ROOT_WORKFLOW_ID = "rootWorkflowId";

    public BookingOutboundReprocess() throws IOException {
        this(com.inttra.mercury.partnerintegration.Utils.getAuthorizer());
    }

    public BookingOutboundReprocess(Authorizer authorizer) throws IOException {
        this.authorizer = authorizer;
    }

    @Override
      public Boolean handleRequest(SNSEvent snsEvent,Context context) {
        if(snsEvent != null && snsEvent.getRecords() != null) {
            List<SNSEvent.SNS> snsMessageList = snsEvent.getRecords().stream().filter(Objects::nonNull)
                    .map(SNSEvent.SNSRecord::getSNS).collect(Collectors.toList());
            LambdaLogger lambdaLogger = context.getLogger();
            try {
                BookingOutboundService bookingOutboundService = new BookingOutboundService(authorizer, lambdaLogger);
                for (SNSEvent.SNS snsMessage : snsMessageList ) {
                    processSNSMessage(snsMessage, lambdaLogger, bookingOutboundService);
                }
            } catch (Exception exception) {
                return false;
            }
        }
        return true;
    }

      private void processSNSMessage(SNS snsMessage, LambdaLogger logger, BookingOutboundService bookingOutboundService) throws Exception {
        if (!StringUtils.isNullOrEmpty(snsMessage.getMessage()) && !StringUtils.isNullOrEmpty(snsMessage.getMessageId())) {
            if (logger != null) {
                logger.log("SNS message received : " + snsMessage.getMessageId() + System.lineSeparator());
            }
            if(!StringUtils.isNullOrEmpty(snsMessage.getMessage())){
                try {
                    Map<String, SNSEvent.MessageAttribute> attributemap = snsMessage.getMessageAttributes();
                    boolean response = bookingOutboundService.postReprocessRequest(attributemap.get(INTTRA_REF_NUMBER).getValue(),
                            attributemap.get(SEQUENCE_NUMBER).getValue(),
                            attributemap.get(WORKFLOW_ID).getValue(),
                            attributemap.get(PARENT_WORKFLOW_ID).getValue(),
                            attributemap.get(ROOT_WORKFLOW_ID).getValue());
                    logger.log(String.format("Booking Service Post response : %s %s", response, System.lineSeparator()));
                } catch (Exception e) {
                    logger.log("Could not reprocess booking for IR#: " + snsMessage.getMessageAttributes().get(INTTRA_REF_NUMBER).getValue() +  " " + e.getMessage());
                    throw e;
                }
            }
        }
    }
}
