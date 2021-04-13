package com.inttra.mercury.visibility.matcher.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.matcher.config.MatcherProcessorConfig;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.ATTEMPTS;
import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.DYNAMO_ID;
import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.PENDING_START_TIME;

@Slf4j
public class MatchingProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibilityMatcher";

    private final ObjectMapper objectMapper;
    private final MatchingService matchingService;
    private final IntegrationSubscriptionService integrationSubscriptionService;
    private final RandomGenerator randomGenerator;
    private final ContainerEventDao containerEventDao;
    private final ContainerEventOutboundDao containerEventOutboundDao;
    private final SqsMessageHandler sqsMessageHandler;
    private final MatcherProcessorConfig config;
    private final ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;

    @Inject
    public MatchingProcessor(SQSClient sqsClient,
                             MatcherProcessorConfig config,
                             MatchingService matchingService,
                             IntegrationSubscriptionService integrationSubscriptionService,
                             RandomGenerator randomGenerator,
                             ContainerEventDao containerEventDao,
                             ContainerEventOutboundDao containerEventOutboundDao,
                             ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);
        this.matchingService = matchingService;
        this.integrationSubscriptionService = integrationSubscriptionService;
        this.randomGenerator = randomGenerator;
        this.objectMapper = getObjectMapper();
        this.containerEventDao = containerEventDao;
        this.containerEventOutboundDao = containerEventOutboundDao;
        this.containerEventOutboundThresholdDao = containerEventOutboundThresholdDao;
    }

    private ObjectMapper getObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Date.class, new LongDateDeserializer());
        objectMapper.registerModule(module);
        JodaModule jodaModule = new JodaModule();
        objectMapper.registerModule(jodaModule);
        return objectMapper;
    }

    @Override
    public void start()  {
        sqsMessageHandler.start();
    }

    @Override
    public void stop()  {
        sqsMessageHandler.stop();
    }

    @Override
    public boolean isEnabled() {
        return this.config.isEnabled();
    }

    @Override
    public void process(Message sqsMessage) throws ProcessingException {
        try {
            SNSEvent.SNS sns = objectMapper.readValue(sqsMessage.getBody(), SNSEvent.SNS.class);
            log.debug("SNS = {}", sns);
            DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = objectMapper.readValue(sns.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
            Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
            if (!keys.containsKey("id")) {
                throw new IllegalArgumentException("Dynamo DB Id key not provided.");
            }
            if (OperationType.fromValue(dynamodbStreamRecord.getEventName()) == OperationType.INSERT) {
                String ddbId = keys.get("id").getS();
                log.info("Processing DDB Container Event ID : {}", ddbId);
                ContainerEvent containerEvent = getContainerEvent(ddbId);
                boolean matched = matchingService.findMatchingTransactions(containerEvent);

                // Match transactions
                if (matched) {
                    String matchedTransactions = String.join("",
                            (containerEvent.getEnrichedProperties().getMatchedBookings() != null &&
                                    containerEvent.getEnrichedProperties().getMatchedBookings().size() > 0) ? "Booking, " : "",
                            (containerEvent.getEnrichedProperties().getMatchedShippingInstructions() != null &&
                                    containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size() > 0) ? "Shipping Instructions, " : "",
                            (containerEvent.getEnrichedProperties().getMatchedBillOfLadings() != null &&
                                    containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size() > 0) ? "Bill Of Lading, " : "")
                            .replaceAll("..$", "");
                    log.info("Successfully matched container event Id {} to {}", containerEvent.getHashKey(), matchedTransactions);
                    getSubscriptions(containerEvent);
                    containerEventDao.update(containerEvent);
                    persistOutbound(containerEvent);
                } else {
                    log.info("Did not match container event Id: {}", containerEvent.getHashKey());
                    sendToPending(containerEvent);
                    containerEventDao.update(containerEvent);
                }
            }
        } catch (Exception e) {
            log.error("Failed Matching Processor", e);
            throw new ProcessingException(e);
        }
    }

    private ContainerEvent getContainerEvent(String dynamoDbId)  throws IllegalArgumentException {
        List<ContainerEvent> containerEvents = containerEventDao.findById(dynamoDbId);
        if (containerEvents == null || containerEvents.isEmpty() || containerEvents.get(0) == null) {
            throw new IllegalArgumentException(String.format("Dynamo DB Id %s could not be found.", dynamoDbId));
        } else if (containerEvents.size() > 1) {
            log.warn("More than one DynamoDB transaction was found for ID {}. Selecting first entry", dynamoDbId);
        }
        return containerEvents.get(0);
    }

    private void getSubscriptions(ContainerEvent containerEvent) {
        Set<String> companyIds = new HashSet<>();
        // get 4F recipients from inbound message
        companyIds.addAll(
                (containerEvent.getContainerEventSubmission().getRecipients() != null)
                        ? containerEvent.getContainerEventSubmission().getRecipients()
                        : Collections.emptySet()
        );
        // get company ids from matched transactions
        companyIds.addAll(
                (containerEvent.getEnrichedProperties().getRecipientCompanyIds() != null)
                        ? containerEvent.getEnrichedProperties().getRecipientCompanyIds()
                        : Collections.emptySet()
        );

        // get set of subscriptions for company ids subscribed to receive T&T outbound
        containerEvent.getEnrichedProperties()
                .setSubscriptions(integrationSubscriptionService.getSubscriptions(companyIds));
    }

    private void persistOutbound(ContainerEvent containerEvent) {
        integrationSubscriptionService.getSubscriptionsPerIntegrationProfile(containerEvent.getEnrichedProperties().getSubscriptions())
                .forEach( (integrationProfileFormatId, subscription) -> {
                    GISOutboundDetails gisOutboundDetails = integrationSubscriptionService.getGisOutboundDetails(integrationProfileFormatId);
                    ContainerEventOutbound containerEventOutbound =
                            containerEventOutboundDao.save(integrationProfileFormatId
                                    , subscription
                                    , containerEvent.getHashKey()
                                    , gisOutboundDetails);
                    Integer count = containerEventOutboundThresholdDao.incrementTransactionCount(Integer.valueOf(integrationProfileFormatId));
                    log.debug("Created outbound message for Integration Profile Format Id {}, with Inbound DDB ID {}, Total Transaction Count: {}", integrationProfileFormatId, containerEventOutbound.getInboundContainerEventId(), count) ;
                });
    }

    //TODO: update sqsConfig.getOutboundUrl()
    private void sendToPending(ContainerEvent containerEvent) {
        String rootWorkflowId = randomGenerator.randomUUID();
        Map<String, String> projections = new HashMap<>();
        projections.put(DYNAMO_ID, containerEvent.getHashKey());
        projections.put(PENDING_START_TIME, LocalDateTime.now(Clock.systemUTC()).toString());
        projections.put(ATTEMPTS, String.valueOf(1));
        MetaData metaData =  new MetaData.Builder(
                rootWorkflowId, rootWorkflowId, rootWorkflowId, null, null, COMPONENT, LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();

        //this.sqsClient.sendMessage(this.sqsConfig.getOutboundUrl(), Json.toJsonString(metaData));
        log.debug("Sending new workflow {} to pending SQS {}", rootWorkflowId,  this.config.getPendingSqsConfig().getUrl());
    }

    private static class LongDateDeserializer extends StdDeserializer<Date> {
        public LongDateDeserializer() {
            this(null);
        }
        public LongDateDeserializer(Class<Date> clazz) {
            super(clazz);
        }

        @Override
        public Date deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
            int currentTokenId = p.getCurrentTokenId();
            switch (currentTokenId) {
                case JsonTokenId.ID_NUMBER_INT:
                    return new Date(Long.parseLong(p.getText()));
                case JsonTokenId.ID_NUMBER_FLOAT:
                    return new Date(Double.valueOf(p.getText()).longValue());
                default:
                    return null;
            }
        }
    }
}
