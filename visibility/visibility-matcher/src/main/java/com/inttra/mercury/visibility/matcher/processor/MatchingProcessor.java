package com.inttra.mercury.visibility.matcher.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventFormat;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.ATTEMPTS;
import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.CONTAINER_EVENT_OUTBOUND_OBJECT;
import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.DYNAMO_ID;
import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.PENDING_START_TIME;

@Slf4j
public class MatchingProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibilityMatcher";

    private final ObjectMapper objectMapper = MatcherObjectMapper.getObjectMapper();
    private final MatchingService matchingService;
    private final IntegrationSubscriptionService integrationSubscriptionService;
    private final RandomGenerator randomGenerator;
    private final ContainerEventDao containerEventDao;
    private final ContainerEventOutboundDao containerEventOutboundDao;
    private final SqsMessageHandler sqsMessageHandler;
    private final MatcherProcessorConfig config;
    private final ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    private final FormatService formatService;
    private final SQSClient sqsClient;

    @Inject
    public MatchingProcessor(SQSClient sqsClient,
                             MatcherProcessorConfig config,
                             MatchingService matchingService,
                             IntegrationSubscriptionService integrationSubscriptionService,
                             RandomGenerator randomGenerator,
                             ContainerEventDao containerEventDao,
                             ContainerEventOutboundDao containerEventOutboundDao,
                             ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao,
                             FormatService formatService) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);
        this.matchingService = matchingService;
        this.integrationSubscriptionService = integrationSubscriptionService;
        this.randomGenerator = randomGenerator;
        this.containerEventDao = containerEventDao;
        this.containerEventOutboundDao = containerEventOutboundDao;
        this.containerEventOutboundThresholdDao = containerEventOutboundThresholdDao;
        this.formatService = formatService;
        this.sqsClient = sqsClient;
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
            String containerEventId = getContainerEventIdFromSqsMessage(sqsMessage);
            if (containerEventId == null) {
                throw new IllegalArgumentException("Dynamo DB Id not provided.");
            } else if ("".equalsIgnoreCase(containerEventId)) {
                log.info("Ignoring DDB Update or Remove");
                return;
            }
            log.info("Processing DDB Container Event ID : {}", containerEventId);
            ContainerEvent containerEvent = getContainerEvent(containerEventId);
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
                sendToPending(containerEvent, sqsMessage);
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
        integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat(containerEvent.getEnrichedProperties().getSubscriptions())
                .forEach( (integrationProfileFormat, subscription) -> {
                    Integer ipfId = integrationProfileFormat.getIntegrationProfileId();
                    Integer transactionsPerFile = integrationProfileFormat.getTransactionsPerFile();
                    if (transactionsPerFile != null) {
                        GISOutboundDetails gisOutboundDetails = createGisOutboundDetails(integrationProfileFormat);
                        ContainerEventOutbound containerEventOutbound =
                                containerEventOutboundDao.createContainerEventOutbound(
                                        String.valueOf(ipfId)
                                        , subscription
                                        , containerEvent.getHashKey()
                                        , gisOutboundDetails);
                        if (transactionsPerFile > 1) {
                            containerEventOutboundDao.save(containerEventOutbound);
                            containerEventOutboundThresholdDao.incrementTransactionCount(ipfId, transactionsPerFile, integrationProfileFormat.getTimeLimitInMinutes());
                            log.debug("Created outbound message for Integration Profile Format Id {}, with Inbound DDB ID {}", ipfId, containerEventOutbound.getInboundContainerEventId()) ;
                        } else {
                            sendToOutbound(containerEventOutbound);
                        }
                    } else {
                        log.error("Missing Status Event configuration for Integration Profile Format Id {}", integrationProfileFormat.getIntegrationProfileFormatId());
                    }
                });
    }

    //TODO: Increment attempts
    private void sendToPending(ContainerEvent containerEvent, Message sqsMessage) throws IOException {
        MetaData metaData = null;
        if (sqsMessage.getBody().contains("TopicArn")) {
            String rootWorkflowId = randomGenerator.randomUUID();
            Map<String, String> projections = new HashMap<>();
            projections.put(DYNAMO_ID, containerEvent.getHashKey());
            projections.put(PENDING_START_TIME, LocalDateTime.now(Clock.systemUTC()).toString());
            projections.put(ATTEMPTS, String.valueOf(1));
            metaData = new MetaData.Builder(
                    rootWorkflowId,
                    rootWorkflowId,
                    rootWorkflowId,
                    null,
                    null,
                    COMPONENT,
                    LocalDateTime.now(Clock.systemUTC()))
                    .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                    .setProjections(projections)
                    .build();
        } else {
            MetaData originalMetaData = Json.fromJsonString(sqsMessage.getBody(), MetaData.class);
            Map<String, String> projections = new HashMap<>();
            if (originalMetaData.getProjections() != null) {
                projections.putAll(originalMetaData.getProjections());
            }
            int attempt = (projections.containsKey(ATTEMPTS))
                    ? Integer.parseInt(projections.get(ATTEMPTS))
                    : 0;
            projections.put(DYNAMO_ID, containerEvent.getHashKey());
            projections.put(PENDING_START_TIME, LocalDateTime.now(Clock.systemUTC()).toString());
            projections.put(ATTEMPTS, String.valueOf(++attempt));

            metaData = new MetaData.Builder(
                    originalMetaData.getRootWorkflowId(),
                    originalMetaData.getParentWorkflowId(),
                    originalMetaData.getWorkflowId(),
                    originalMetaData.getBucket(),
                    originalMetaData.getFileName(),
                    COMPONENT,
                    LocalDateTime.now(Clock.systemUTC()))
                    .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                    .setProjections(projections)
                    .build();
        }

        this.sqsClient.sendMessage(this.config.getPendingSqsConfig().getUrl(), Json.toJsonString(metaData));
        log.debug("Sending workflow id {} to pending SQS {}", metaData.getWorkflowId(),  this.config.getPendingSqsConfig().getUrl());
    }

    private GISOutboundDetails createGisOutboundDetails(IntegrationProfileFormat integrationProfileFormat) {
        try {
            String receiverEDIId = integrationProfileFormat.getReceiverEdiId();

            Format format = formatService.getFormat(String.valueOf(integrationProfileFormat.getFormatId()));
            if (format == null) {
                log.warn("Could not find format {}", integrationProfileFormat.getFormatId());
                return null;
            }

            //NOTE: Inbound format set the same as outbound format which may not work for GIS
            //If output file is not correct, then retrieve inbound format from file
            return GISOutboundDetails.builder()
                    .receiverEDIId(receiverEDIId)
                    .outboundFormat(StatusEventFormat.getByFormat(format.getFormat()))
                    .inboundFormat(StatusEventFormat.getByFormat(format.getFormat()))
                    .build();
        } catch (Exception e) {
            log.warn("Failed to create GIS Details from Integration Profile Format Id: {}", integrationProfileFormat.getIntegrationProfileFormatId());
            return null;
        }
    }

    private void sendToOutbound(ContainerEventOutbound containerEventOutbound) {
        String rootWorkflowId = randomGenerator.randomUUID();
        Map<String, String> projections = new HashMap<>();
        projections.put(CONTAINER_EVENT_OUTBOUND_OBJECT, Json.toJsonString(containerEventOutbound));
        MetaData metaData =  new MetaData.Builder(
                rootWorkflowId, rootWorkflowId, rootWorkflowId, null, null, COMPONENT, LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();

        this.sqsClient.sendMessage(this.config.getOutboundSqsConfig().getUrl(), Json.toJsonString(metaData));
        log.debug("Sending new workflow {} to outbound SQS {}", rootWorkflowId,  this.config.getOutboundSqsConfig().getUrl());
    }

    // SQS Message may contain an SNS notification from DDB Stream or MetaData object from Pending Process
    // Determine the type of message, then retrieve ContainerEventId
    // Null -> ID not provided
    // "" -> ID can be ignored
    // "<id>" -> ID can be processed
    private String getContainerEventIdFromSqsMessage(Message sqsMessage) throws IOException  {
        //TODO: find a better way to determine class from string
        if (sqsMessage.getBody().contains("TopicArn")) {
            SNSEvent.SNS sns = objectMapper.readValue(sqsMessage.getBody(), SNSEvent.SNS.class);
            log.debug("SNS = {}", sns);
            DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = objectMapper.readValue(sns.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
            Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
            return (OperationType.fromValue(dynamodbStreamRecord.getEventName()) == OperationType.INSERT)
                    ? keys.get("id").getS()
                    : "";
        } else {
            MetaData metaData = Json.fromJsonString(sqsMessage.getBody(), MetaData.class);
            return metaData.getProjections().get(DYNAMO_ID);
        }
    }
}
