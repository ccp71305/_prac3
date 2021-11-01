package com.inttra.mercury.visibility.matcher.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.matcher.config.MatcherProcessorConfig;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.TransactionSearchService;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.common.Strings;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
public class MatchingProcessor extends AbstractMatcher implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-matcher";
    private static final AttributeValue EMPTY_ATTRIBUTE = new AttributeValue();

    private final ObjectMapper objectMapper = MatcherObjectMapper.getObjectMapper();
    private final SqsMessageHandler sqsMessageHandler;
    private final MatcherProcessorConfig config;

    @Inject
    public MatchingProcessor(SQSClient sqsClient,
                             MatcherProcessorConfig config,
                             TransactionSearchService transactionSearchService,
                             IntegrationSubscriptionService integrationSubscriptionService,
                             RandomGenerator randomGenerator,
                             ContainerEventDao containerEventDao,
                             ContainerEventOutboundDao containerEventOutboundDao,
                             ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao,
                             FormatService formatService,
                             EventLogHandler eventLogHandler) {
        super(sqsClient,
                transactionSearchService,
                integrationSubscriptionService,
                randomGenerator,
                containerEventDao,
                containerEventOutboundDao,
                containerEventOutboundThresholdDao,
                formatService,
                config.getOutboundSqsConfig(),
                eventLogHandler);
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);
    }

    @Override
    public void start() {
        sqsMessageHandler.start();
    }

    @Override
    public void stop() {
        sqsMessageHandler.stop();
    }

    @Override
    public boolean isEnabled() {
        return this.config.isEnabled();
    }

    @Override
    public void process(Message sqsMessage) throws ProcessingException {
        ContainerEvent containerEvent = null;
        MetaData metaData = null;
        Map<String, String> tokens = null;
        try {
            String containerEventId = getContainerEventIdFromSqsMessage(sqsMessage);
            if (Strings.isNullOrEmpty(containerEventId)) {
                log.debug("Ignoring message body {}", sqsMessage.getBody());
                return;
            }
            containerEvent = containerEventDao.getSingleById(containerEventId);
            if (containerEvent != null) {
                // find matching transactions
                boolean foundMatchedTransactions = transactionSearchService.findMatchingTransactions(containerEvent);
                log.info("Container Event: {} - match result: {}", containerEventId, foundMatchedTransactions);

                // Save container event before continuing
                containerEvent = containerEventDao.save(containerEvent);
                metaData = createMetaData(true);
                tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
                tokens.put(ProcessingConstants.MATCH_RESULT, String.valueOf(foundMatchedTransactions));

                // Get Subscriptions for Requested Recipients and Recipients from matched products
                Set<Subscription> subscriptions = integrationSubscriptionService.getOutboundSubscriptionsByParticipant(containerEvent.getEnrichedProperties().getRequestedRecipients());
                subscriptions.addAll(integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(containerEvent.getEnrichedProperties().getRecipientCompanyIds()));

                // Send outbound transactions for Requested Recipients or Recipients from matched products
                processOutbound(containerEvent, subscriptions, metaData, tokens, sqsMessage);

                // If not matched, then send to pending SQS to be retried
                if (!foundMatchedTransactions) {
                    processPending(containerEvent, metaData, tokens, sqsMessage);
                }
            } else {
                log.debug("Ignoring Container Event Id: {}", containerEventId);
            }
        } catch (Exception e) {
            String ceId =  (containerEvent != null)
                    ? "Container Event Id: " + containerEvent.getHashKey()
                    : "Did not resolve Container Event Id";
            log.error("{} - Failed Matching Processor", ceId, e);
            try {
                if (metaData == null) {
                    metaData = createMetaData(false);
                }
                if (tokens == null) {
                    tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
                }
                eventLogHandler.logEvent(metaData, sqsMessage.getBody(), COMPONENT,false, tokens, e);
            } catch (Exception logExp) {
                log.error("{} - Could not write event ", ceId, logExp);
            }
            throw new ProcessingException(e);
        }
    }

    //AbstractMatcher methods
    @Override
    protected String getMetadataComponentName() {
        return COMPONENT;
    };

    private String getContainerEventIdFromSqsMessage(Message sqsMessage) throws IOException {
        SNSEvent.SNS sns = objectMapper.readValue(sqsMessage.getBody(), SNSEvent.SNS.class);
        DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = objectMapper.readValue(sns.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
        Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
        return (OperationType.fromValue(dynamodbStreamRecord.getEventName()) == OperationType.INSERT)
                ? keys.getOrDefault("id", EMPTY_ATTRIBUTE).getS()
                : null;
    }

    protected void processPending(ContainerEvent containerEvent,
                                  MetaData metaData,
                                  Map<String, String> tokens,
                                  Message sqsMessage) throws IOException {
        log.info("Send Container Event Id: {} to pending SQS", containerEvent.getHashKey());
        tokens.put(Event.Token.DROP_OFF_QUEUE, this.config.getPendingSqsConfig().getUrl());

        Map<String, String> projections = new HashMap<>();
        projections.put(ProcessingConstants.CE_DYNAMO_ID, containerEvent.getHashKey());
        projections.put(ProcessingConstants.PENDING_START_TIME, LocalDateTime.now(Clock.systemUTC()).toString());
        MetaData pendingMetaData =   new MetaData.Builder(
                randomGenerator.randomUUID(),
                metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                metaData.getBucket(),
                metaData.getFileName(),
                getMetadataComponentName(),
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();

        log.debug("Sending workflow id {} to pending SQS {}", metaData.getWorkflowId(), this.config.getPendingSqsConfig().getUrl());
        this.sqsClient.sendMessage(this.config.getPendingSqsConfig().getUrl(), Json.toJsonString(pendingMetaData));
        eventLogHandler.logEvent(pendingMetaData, sqsMessage.getBody(), COMPONENT,true, tokens, null);
    }

    private MetaData createMetaData(boolean exitStatus) {
        String rootWorkflowId = randomGenerator.randomUUID();
        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                COMPONENT,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(exitStatus ? MetaData.EXIT_STATUS_SUCCESS : MetaData.EXIT_STATUS_FAILURE)
                .setProjections(new HashMap<>())
                .build();
    }

}
