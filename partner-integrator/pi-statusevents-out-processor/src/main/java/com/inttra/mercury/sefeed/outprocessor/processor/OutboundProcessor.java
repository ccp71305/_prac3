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
import com.inttra.mercury.sefeed.model.ProcessRequest;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationConfig;
import com.inttra.mercury.sefeed.outprocessor.dao.ContainerEventDao;
import com.inttra.mercury.sefeed.outprocessor.handler.PISEFeedHandler;
import com.inttra.mercury.sefeed.outprocessor.service.CacheSubscriptionService;
import com.inttra.mercury.sefeed.outprocessor.service.SubscriptionService;
import com.inttra.mercury.sefeed.outprocessor.support.Utils;
import com.inttra.mercury.common.Subscription.Subscription;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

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
    public static final String TOKENS_REPROCESS = "reprocessFlag";
    private final ContainerEventDao dao;
    private final CacheSubscriptionService cacheSubscriptionService;
    private final SubscriptionService subscriptionService;
    private final AppianwayIntegrator appianwayIntegrator;
    private final PISEFeedHandler feedHandler;
    private final EventLogger eventLogger;
    private final SEFeedApplicationConfig configuration;

    @Inject
    public OutboundProcessor(final SQSClient sqsClient, final ContainerEventDao dao, final CacheSubscriptionService cacheSubscriptionService,
                             SubscriptionService subscriptionService, final AppianwayIntegrator appianwayIntegrator,
                             PISEFeedHandler feedHandler, EventLogger eventLogger, SEFeedApplicationConfig configuration) {
        super(sqsClient);
        this.dao = dao;
        this.cacheSubscriptionService = cacheSubscriptionService;
        this.subscriptionService = subscriptionService;
        this.appianwayIntegrator = appianwayIntegrator;
        this.feedHandler = feedHandler;
        this.eventLogger = eventLogger;
        this.configuration = configuration;
    }

    @Override
    public void process(final Message message, final String pickupQueueUrl) {
        ProcessRequest request  = getProcessRequest(message);
        if (null != request) {
            processMessage(request);
        }
    }

    public void processMessage(ProcessRequest request) {
        if (!request.isReprocess()) {
            log.info("Starting processing of visibility Container Event message with id :" + request.getContainerEventId());
            processContainerEvent(request.getContainerEventId(), null);
        } else {
            log.info("Starting re-processing of visibility Container Events with ids :" +
                    request.getContainerEventIds().stream().collect(Collectors.joining(",")));
            request.getContainerEventIds().stream().forEach(containerEventId -> {
                processContainerEvent(containerEventId, request);
            });
        }
    }

    private void processContainerEvent(String keyId, ProcessRequest processRequest) {
        String workflowId = UUID.randomUUID().toString();
        boolean processingStatus = false;
        Map<String, String> tokens = new HashMap<>();
        tokens.put(TOKENS_CONTAINER_EVENT_ID, keyId);
        MetaData metaData = getMetaData(workflowId);

        try {
            if (keyId.startsWith(AWS_CONTAINER_EVENT_KEY)) {
                ContainerEvent containerEvent = getContainerEvent(keyId);
                metaData = updateMetaData(containerEvent, metaData);
                if (processRequest!= null && processRequest.isReprocess()) {
                    tokens.put(TOKENS_REPROCESS, Boolean.TRUE.toString());
                }

                log.info("Fetched Container Event from DB with Id :" + keyId);
                if (containerEvent != null && containerEvent.getEnrichedProperties() != null) {
                    String payload = feedHandler.exportContainerEventAsXML(containerEvent);

                    if (Boolean.TRUE.booleanValue() == configuration.isEnableLoggingPayload()) {
                        tokens.put(TOKENS_PI_XML_PAYLOAD, payload);
                    }
                    tokens.put(TOKENS_BOOKING_NUMBER,containerEvent.getBookingNumber());
                    tokens.put(TOKENS_EQUIPMENT_IDENTIFIER,containerEvent.getEquipmentIdentifier());
                    tokens.put(TOKENS_EVENT_CODE,containerEvent.getContainerEventSubmission().getEventTypeCode());
                    List<Subscription> subscriptionList =  new ArrayList<>();
                    if (processRequest != null && processRequest.isReprocess() && processRequest.getSubscriptionIds() != null && !processRequest.getSubscriptionIds().isEmpty()) {
                        subscriptionList.addAll(subscriptionService.getSubscriptionsByHashKeys(processRequest.getSubscriptionIds()));
                    } else {
                        subscriptionList.addAll(cacheSubscriptionService.getSubscriptions(containerEvent));
                    }

                    if (!GPS_EVENT_CODE.equalsIgnoreCase(containerEvent.getContainerEventSubmission().getEventTypeCode())) {
                        appianwayIntegrator.outbound(payload, subscriptionList, keyId, metaData, tokens, processRequest);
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

    private ProcessRequest getProcessRequest(final Message message) {
        ProcessRequest request = null;
        ObjectMapper objectMapper = Utils.newObjectMapper();
        try {
            SNSEvent.SNS snsMessage = Utils.fromJson(objectMapper, message.getBody(), SNSEvent.SNS.class);
            DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = Utils.fromJson(objectMapper, snsMessage.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
            Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
            if (Objects.requireNonNull(OperationType.fromValue(dynamodbStreamRecord.getEventName())) == OperationType.MODIFY) {
                if (!keys.containsKey("id")) {
                    throw new RuntimeException("id key not found.");
                }
                request = ProcessRequest.builder().containerEventId( keys.get("id").getS()).isReprocess(false).build();
            } else {
                log.info(String.format("Ignoring the non-modify events for container event with  :%s for event %s", keys.get("id").getS(), dynamodbStreamRecord.getEventName()));
            }
        } catch (Exception e) {
            log.info("Attempting to check if the request is for reprocess");
            request = Utils.fromJson(objectMapper, message.getBody(), ProcessRequest.class);
            if (request != null) {
                request.setReprocess(true);
                request.setContainerEventId(null);
            }
        }

       return request;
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

    private MetaData updateMetaData(ContainerEvent containerEvent, MetaData metaData) {
        if (containerEvent != null && containerEvent.getMetaData() != null) {
             metaData = containerEvent.getMetaData();
        }
        return  metaData;
    }
}