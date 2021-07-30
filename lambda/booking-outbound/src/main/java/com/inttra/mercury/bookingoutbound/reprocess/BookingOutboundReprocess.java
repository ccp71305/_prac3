package com.inttra.mercury.bookingoutbound.reprocess;

import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.util.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.inttra.mercury.authhelper.Authorizer;
import lombok.extern.slf4j.Slf4j;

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
        lambdaLogger.log("Inside...." + snsEvent.toString());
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
        if (!StringUtils.isNullOrEmpty(snsMessage.getMessage()) && !StringUtils.isNullOrEmpty(snsMessage.getMessageId())) {
            if(!StringUtils.isNullOrEmpty(snsMessage.getMessage())){
                try {
                    String str = snsMessage.getMessage();
                    String[] lines = str.split("\n");
                    for (int i=0;i<lines.length;i++) {
                        String line = lines[i];
                        String[] attr = line.split(",");
                        logger.log("inttraReferenceNumber->" + attr[0]);
                        logger.log("sequenceNr->" + attr[1]);
                        logger.log("rootWorkflowId->" + attr[4]);
                        logger.log("parentWorkflowId->" + attr[3]);
                        logger.log("workflowId->" +  attr[2]);

                        int response = bookingOutboundService.postReprocessRequest(attr[0],
                                attr[1],
                                attr[4],
                                attr[3],
                                attr[2]);
                        if (logger != null) {
                            logger.log(String.format("Booking Reprocess invoked for IR#: %s WorkflowId: %s Response %s", attr[0], attr[4], response));
                        }
                    }
                } catch (Exception e) {
                    if (logger != null) {
                        logger.log("Could not reprocess booking for IR#: " + snsMessage.getMessageAttributes().get(INTTRA_REF_NUMBER).getValue() + " " + e.getMessage());
                    }
                    throw e;
                }
            }
        }
    }
}
