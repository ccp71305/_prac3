package com.inttra.mercury.sefeed.outprocessor.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.task.AbstractTask;
import com.inttra.mercury.sefeed.outprocessor.dao.ContainerEventDao;
import com.inttra.mercury.sefeed.outprocessor.handler.PISEFeedHandler;
import com.inttra.mercury.sefeed.outprocessor.service.CacheSubscriptionService;
import com.inttra.mercury.sefeed.outprocessor.service.SubscriptionHelper;
import com.inttra.mercury.sefeed.outprocessor.support.Utils;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
public class OutboundProcessor extends AbstractTask {
    public static final String AWS_CONTAINER_EVENT_KEY = "ce:";
    private final ContainerEventDao dao;
    private final CacheSubscriptionService subscriptionService;
    private final AppianwayIntegrator appianwayIntegrator;
    private final SubscriptionHelper subscriptionHelper;
    private final PISEFeedHandler feedHandler;


    @Inject
    public OutboundProcessor(final SQSClient sqsClient, final ContainerEventDao dao, final CacheSubscriptionService subscriptionService, final AppianwayIntegrator appianwayIntegrator, final SubscriptionHelper subscriptionHelper, PISEFeedHandler feedHandler) {
        super(sqsClient);
        this.dao = dao;
        this.subscriptionService = subscriptionService;
        this.appianwayIntegrator = appianwayIntegrator;
        this.subscriptionHelper = subscriptionHelper;
        this.feedHandler = feedHandler;
    }

    @Override
    public void process(final Message message, final String pickupQueueUrl) {
        processMessage(getKey(message));
    }

    public void processMessage(String keyId) {
        log.info("Processing Visibility Container Event message with id :" + keyId);
        try {
            if (keyId.startsWith(AWS_CONTAINER_EVENT_KEY)) {
                ContainerEvent containerEvent = getContainerEvent(keyId);
                if (containerEvent != null && containerEvent.getEnrichedProperties() != null) {
                    String payload = feedHandler.exportContainerEventAsXML(containerEvent);
                    log.info("PI XML for CE ID {} generated as {}", keyId, payload);
                    List<Subscription> allSubscriptionList = subscriptionService.getSubscriptions(containerEvent);
                    if (containerEvent.getEnrichedProperties() != null) {
                        List<Subscription> subscriptionList = subscriptionHelper.filterSubscriptions(containerEvent, allSubscriptionList);
                        appianwayIntegrator.outbound(payload, subscriptionList, keyId);
                    }
                    log.info("Successfully Processed Visibility Container Event message with id :" + keyId);
                }
            } else {
                log.info("Message ignored with id :" + keyId);
            }
        } catch (Exception ex) {
            log.error("Error processing Visibility Container Event message with id :" + keyId, ex);
            throw new RuntimeException(ex);
        }
    }

    private String getKey(final Message message) {
        ObjectMapper objectMapper = Utils.newObjectMapper();
        SNSEvent.SNS snsMessage = Utils.fromJson(objectMapper, message.getBody(), SNSEvent.SNS.class);
        DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = Utils.fromJson(objectMapper, snsMessage.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
        Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
        if (!keys.containsKey("id")) {
            throw new RuntimeException("id key not found.");
        }
        return keys.get("id").getS();
    }

    private ContainerEvent getContainerEvent(String keyId) {
        return dao.load(keyId);
    }
}