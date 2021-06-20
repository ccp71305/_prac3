package com.inttra.mercury.sefeed.outprocessor.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.task.AbstractTask;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.sefeed.outprocessor.dao.ContainerEventDao;
import com.inttra.mercury.sefeed.outprocessor.service.CacheSubscriptionService;
import com.inttra.mercury.sefeed.outprocessor.support.Utils;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
public class OutboundProcessor extends AbstractTask {
    private final ContainerEventDao dao;
    private final CacheSubscriptionService subscriptionService;
    private final AppianwayIntegrator appianwayIntegrator;

    @Inject
    public OutboundProcessor(final SQSClient sqsClient,
                             final ContainerEventDao dao,
                             final CacheSubscriptionService subscriptionService,
                             final AppianwayIntegrator appianwayIntegrator) {
        super(sqsClient);
        this.dao = dao;
        this.subscriptionService = subscriptionService;
        this.appianwayIntegrator = appianwayIntegrator;
    }

    @Override
    public void process(final Message message,
                        final String pickupQueueUrl) {
        processMessage(getKey(message));
    }

    public void processMessage(String keyId) {
        log.info("Processing SE message with id :" + keyId);
        try {
            ContainerEvent containerEvent = getContainerEvent(keyId);
            if(containerEvent != null && containerEvent.getMessage() != null) {
                List<Subscription> subscriptionList = subscriptionService.getSubscriptions(containerEvent);
                //if (subscriptionList != null && !subscriptionList.isEmpty()) {
                    String outContent = containerEvent.getMessage();
                    appianwayIntegrator.outbound(outContent, subscriptionList, keyId);
               //}
                log.info("Successfully Processed SE message with id :" + keyId);
            } else {
                log.info("Message ignored with id :" + keyId);
            }
        } catch (Exception ex) {
            log.error("Error processing SE message with id :" + keyId, ex);
            throw new RuntimeException(ex);
        }
    }

    private String getKey(final Message message) {
        ObjectMapper objectMapper = Utils.newObjectMapper();
        SNSEvent.SNS snsMessage = Utils.fromJson(objectMapper, message.getBody(), SNSEvent.SNS.class);
        DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = Utils.fromJson(objectMapper, snsMessage.getMessage(),
                DynamodbEvent.DynamodbStreamRecord.class);
        Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
        if (!keys.keySet().contains("id")) {
            throw new RuntimeException("id key not found.");
        }
        return keys.get("id").getS();
    }

    private ContainerEvent getContainerEvent(String keyId) throws Exception {
        ContainerEvent containerEvent = dao.load(keyId);
        return containerEvent;
    }
}