package com.inttra.mercury.sefeed.outprocessor.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.task.AbstractTask;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationConfig;
import com.inttra.mercury.sefeed.outprocessor.dao.ContainerEventDao;
import com.inttra.mercury.sefeed.outprocessor.handler.PISEFeedHandler;
import com.inttra.mercury.sefeed.outprocessor.service.CacheSubscriptionService;
import com.inttra.mercury.sefeed.outprocessor.support.Utils;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Slf4j
public class OutboundProcessor extends AbstractTask {
    public static final String AWS_CONTAINER_EVENT_KEY = "ce:";
    public static final String PISE_OUT_PROCESSOR = "pi-se-out-processor";
    public static final String IGNORED_TOKEN = "Ignored";
    public static final String TOKENS_CONTAINER_EVENT_ID = "containerEventId";
    public static final String TOKENS_PI_XML_PAYLOAD = "piXMLPayload";
    public static final String TOKENS_BOOKING_NUMBER = "bookingNumber";
    public static final String TOKENS_EQUIPMENT_IDENTIFIER = "equipmentIdentifier";
    public static final String TOKEN_EXCEPTION = "exception";
    public static final String GPS_EVENT_CODE = "CI";
    public static final String TOKENS_EVENT_CODE = "eventCode";
    private final ContainerEventDao dao;
    private final CacheSubscriptionService subscriptionService;
    private final AppianwayIntegrator appianwayIntegrator;
    private final PISEFeedHandler feedHandler;
    private final EventLogger eventLogger;

    private final SEFeedApplicationConfig configuration;


    @Inject
    public OutboundProcessor(final SQSClient sqsClient, final ContainerEventDao dao, final CacheSubscriptionService subscriptionService, final AppianwayIntegrator appianwayIntegrator, PISEFeedHandler feedHandler, EventLogger eventLogger, SEFeedApplicationConfig configuration) {
        super(sqsClient);
        this.dao = dao;
        this.subscriptionService = subscriptionService;
        this.appianwayIntegrator = appianwayIntegrator;
        this.feedHandler = feedHandler;
        this.eventLogger = eventLogger;
        this.configuration = configuration;
    }

    @Override
    public void process(final Message message, final String pickupQueueUrl) {
        String containerEventId = getKey(message);
        if (null != containerEventId) {
            processMessage(containerEventId);
        }
    }

    public void processMessage(String keyId) {
        log.info("Starting processing of visibility Container Event message with id :" + keyId);
        String workflowId = UUID.randomUUID().toString();
        boolean processingStatus = false;
        Map<String, String> tokens = new HashMap<>();
        tokens.put(TOKENS_CONTAINER_EVENT_ID, keyId);
        MetaData metaData = getMetaData(workflowId);

        try {
            if (keyId.startsWith(AWS_CONTAINER_EVENT_KEY)) {
                ContainerEvent containerEvent = getContainerEvent(keyId);
                log.info("Fetched Container Event from DB with Id :" + keyId);
                if (containerEvent != null && containerEvent.getEnrichedProperties() != null) {
                    String payload = feedHandler.exportContainerEventAsXML(containerEvent);

                    if (Boolean.TRUE.booleanValue() == configuration.isEnableLoggingPayload()) {
                        tokens.put(TOKENS_PI_XML_PAYLOAD, payload);
                    }
                    tokens.put(TOKENS_BOOKING_NUMBER,containerEvent.getBookingNumber());
                    tokens.put(TOKENS_EQUIPMENT_IDENTIFIER,containerEvent.getEquipmentIdentifier());
                    tokens.put(TOKENS_EVENT_CODE,containerEvent.getContainerEventSubmission().getEventTypeCode());
                    List<Subscription> subscriptionList = subscriptionService.getSubscriptions(containerEvent);
                    if (!GPS_EVENT_CODE.equalsIgnoreCase(containerEvent.getContainerEventSubmission().getEventTypeCode())) {
                        appianwayIntegrator.outbound(payload, subscriptionList, keyId, metaData, tokens);
                        log.info("Successfully Processed Visibility Container Event message with id :" + keyId);
                        processingStatus = true;
                    } else {
                        tokens.put(IGNORED_TOKEN, Boolean.TRUE.toString());
                    }
                }
            } else {
                tokens.put(IGNORED_TOKEN, Boolean.TRUE.toString());
            }
        } catch (Exception ex) {
            tokens.put(TOKEN_EXCEPTION, JsonSupport.toJsonString(ex));
            log.error("Error processing Visibility Container Event message with id :" + keyId, ex);
            throw new RuntimeException(ex);
        } finally {
            eventLogger.logCloseRunEvent(metaData, null, workflowId, null, PISE_OUT_PROCESSOR, LocalDateTime.now(), processingStatus, tokens);
        }
    }

    private String getKey(final Message message) {
        ObjectMapper objectMapper = Utils.newObjectMapper();
        SNSEvent.SNS snsMessage = Utils.fromJson(objectMapper, message.getBody(), SNSEvent.SNS.class);
        DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = Utils.fromJson(objectMapper, snsMessage.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
        Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
        if (Objects.requireNonNull(OperationType.fromValue(dynamodbStreamRecord.getEventName())) == OperationType.MODIFY) {
            if (!keys.containsKey("id")) {
                throw new RuntimeException("id key not found.");
            }
            return keys.get("id").getS();
        } else {
            log.info(String.format("Ignoring the non-modify events for container event with  :%s for event %s", keys.get("id").getS(), dynamodbStreamRecord.getEventName()));
        }
       return null;
    }

    private ContainerEvent getContainerEvent(String keyId) {
        return dao.load(keyId);
    }

    private MetaData getMetaData(String workflowId) {
        return new MetaData.Builder(workflowId, workflowId, workflowId, null, null, PISE_OUT_PROCESSOR,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setMessageId(workflowId)
                .setProjections(new HashMap<>()).build();
    }
}