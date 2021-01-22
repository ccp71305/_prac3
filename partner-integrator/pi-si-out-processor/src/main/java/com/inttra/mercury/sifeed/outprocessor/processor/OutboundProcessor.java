package com.inttra.mercury.sifeed.outprocessor.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.common.appianway.AppianwayIntegrator;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.task.AbstractTask;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.sifeed.outprocessor.dao.SIDao;
import com.inttra.mercury.sifeed.outprocessor.service.SubscriptionService;
import com.inttra.mercury.sifeed.outprocessor.support.Utils;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
public class OutboundProcessor extends AbstractTask {
    private final SIDao dao;
    private final SubscriptionService subscriptionService;
    private final AppianwayIntegrator appianwayIntegrator;
    private final static String COMPONENT_NAME = "pi-si-out-processor";
    private final static String CONTEXT_CODE = "submitShippingInstruction";


    @Inject
    public OutboundProcessor(final SQSClient sqsClient,
                             final SIDao dao,
                             final SubscriptionService subscriptionService,
                             final AppianwayIntegrator appianwayIntegrator) {
        super(sqsClient);
        this.dao = dao;
        this.subscriptionService = subscriptionService;
        this.appianwayIntegrator = appianwayIntegrator;
    }

    @Override
    public void process(final Message message,
                        final String pickupQueueUrl) {
        ObjectMapper objectMapper = Utils.newObjectMapper();
        SNSEvent.SNS snsMessage = Utils.fromJson(objectMapper, message.getBody(), SNSEvent.SNS.class);
        DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = Utils.fromJson(objectMapper, snsMessage.getMessage(),
                DynamodbEvent.DynamodbStreamRecord.class);
        switch (OperationType.fromValue(dynamodbStreamRecord.getEventName())) {
            case INSERT:
            case MODIFY:
                Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
                if (!keys.keySet().contains("id")) {
                    throw new RuntimeException("id key not found.");
                }
                processMessage(keys.get("id").getS(), keys.get("sequenceNumber").getS());
                break;
            case REMOVE:
                break;
        }
    }

    public void processMessage(String keyId, String sequence ) {
        log.info("Processing SI message with id : {}, sequence : {}" , keyId, sequence);
        try {
            SIVersion siVersion = getContainerEvent(keyId, sequence);
            List<String> ipfIds = subscriptionService.getSubscribedIPFList(siVersion);
            if (ipfIds != null && !ipfIds.isEmpty()) {
                String outContent = siVersion.getMessage();
                appianwayIntegrator.outbound(outContent, ipfIds, keyId, COMPONENT_NAME, CONTEXT_CODE);
            }
            log.info("Successfully Processed SI message with id :" + keyId);
        } catch (Exception ex) {
            log.error("Error processing SI message with id :" + keyId + ", sequence : " + sequence, ex);
            throw new RuntimeException(ex);
        }
    }

    private SIVersion getContainerEvent(String keyId, String rangeKey) throws Exception {
        SIVersion siVersion = dao.load(keyId, rangeKey);
        return siVersion;
    }
}