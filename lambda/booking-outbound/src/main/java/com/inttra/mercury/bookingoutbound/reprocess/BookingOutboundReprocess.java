package com.inttra.mercury.bookingoutbound.reprocess;

import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.util.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.inttra.mercury.partnerintegration.Authorizer;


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
        LambdaLogger lambdaLogger = context.getLogger();
        lambdaLogger.log("Received Message -> " + snsEvent);
        if(snsEvent != null && snsEvent.getRecords() != null) {
            List<SNSEvent.SNS> snsMessageList = snsEvent.getRecords().stream().filter(Objects::nonNull)
                    .map(SNSEvent.SNSRecord::getSNS).collect(Collectors.toList());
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
        String inttraReferenceNumber=null;
        if (!StringUtils.isNullOrEmpty(snsMessage.getMessage()) && !StringUtils.isNullOrEmpty(snsMessage.getMessageId())) {
            if(!StringUtils.isNullOrEmpty(snsMessage.getMessage())){
                try {
                    String messageBody = snsMessage.getMessage();
                    String[] lines = messageBody.split("\n");
                    for (String line : lines) {
                        String[] attributes = line.split(",");
                        inttraReferenceNumber = attributes[0];
                        String sequenceNr = attributes[1];
                        String workflowId = attributes[2];
                        String parentWorkflowId = attributes[3];
                        String rootWorkflowId = attributes[4];

                        int response = bookingOutboundService.postReprocessRequest(inttraReferenceNumber,
                                sequenceNr,
                                workflowId,
                                parentWorkflowId,
                                rootWorkflowId
                                );
                        if (logger != null) {
                            logger.log(String.format("Booking Reprocess invoked for IR#: %s WorkflowId: %s Response %s", inttraReferenceNumber, workflowId, response));
                        }
                    }
                } catch (Exception e) {
                    if (logger != null) {
                        logger.log(String.format("Could not reprocess booking for IR#: %s, Error: %s",  inttraReferenceNumber, e.getMessage()));
                    }
                    throw e;
                }
            }
        }
    }
}
