package com.inttra.mercury.visibility.matcher.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventPendingDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.common.service.SNSMapper;
import com.inttra.mercury.visibility.matcher.config.MatcherProcessorConfig;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.TransactionSearchService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class MatchingProcessor extends AbstractMatcher implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-matcher";
    private static final AttributeValue EMPTY_ATTRIBUTE = new AttributeValue();
    public static final String PREMIUM_VISIBILITY = "PremiumVisibility";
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
                             FormatService formatService,
                             EventLogHandler eventLogHandler,
                             ContainerEventPendingDao containerEventPendingDao) {
        super(sqsClient,
                transactionSearchService,
                integrationSubscriptionService,
                randomGenerator,
                containerEventDao,
                containerEventOutboundDao,
                formatService,
                config.getOutboundSqsConfig(),
                eventLogHandler,
                containerEventPendingDao);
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
        long start = System.nanoTime();
        ContainerEvent containerEvent = null;
        MetaData metaData = null;
        Map<String, String> tokens = null;
        try {
            String containerEventId = getContainerEventIdFromSqsMessage(sqsMessage);
            if (StringUtils.isBlank(containerEventId)) {
                log.debug("Ignoring message body {}", sqsMessage.getBody());
                return;
            }
            containerEvent = containerEventDao.getSingleById(containerEventId);
            if (containerEvent != null &&
                    !(containerEvent.getEnrichedProperties() != null &&
                      containerEvent.getEnrichedProperties().getStatusEventCode() != null &&
                      ProcessingConstants.GPS_EVENT_CODE.equalsIgnoreCase(containerEvent.getEnrichedProperties().getStatusEventCode().getEventCode()))) {
                log.info("Processing Container Event: {}", containerEventId);
                // find matching transactions
                boolean foundMatchedTransactions = transactionSearchService.findMatchingTransactions(containerEvent);

                // Save container event before continuing
                containerEvent = containerEventDao.save(containerEvent);
                metaData = createMetaData(containerEvent, true);
                tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
                tokens.put(ProcessingConstants.MATCH_RESULT, String.valueOf(foundMatchedTransactions));

                // Get Subscriptions for Requested Recipients and Recipients from matched products
                Set<Subscription> subscriptions = integrationSubscriptionService.getOutboundSubscriptionsByParticipant(containerEvent.getEnrichedProperties().getRequestedRecipients());
                subscriptions.addAll(integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(containerEvent.getEnrichedProperties().getRecipientCompanyIds()));
                subscriptions = filterSubscriptionsForPremiumVisibility(containerEvent, subscriptions);
                // Send outbound transactions for Requested Recipients or Recipients from matched products
                processOutbound(containerEvent, subscriptions, metaData, tokens);

                // If not matched, then send to pending SQS to be retried
                if (!foundMatchedTransactions) {
                    processPending(containerEvent);
                }
                log.info("Container Event: {} - match result: {}", containerEventId, foundMatchedTransactions);
                eventLogHandler.logEvent(metaData, sqsMessage.getBody(), COMPONENT,true, tokens, null);
            } else {
                log.debug("Ignoring Container Event Id: {}", containerEventId);
            }
        } catch (Exception e) {
            String ceId =  (containerEvent != null)
                    ? "Container Event Id: " + containerEvent.getHashKey()
                    : "Did not resolve Container Event Id";

            // If provisioning error (ProvisionedThroughputExceededException)
            //      then don't copy to DLQ, don't delete SQS message - will be reprocessed automatically
            // Any other error - can be reprocessed by moving messages from DLQ
            //      then copy to DLQ, delete SQS message
            //TODO: Consider adding auto-retry for network service outage
            if (e instanceof ProvisionedThroughputExceededException ) {
                log.warn("{} - Provisioning error occurred. Sending back to SQS for retry", ceId);
                sqsMessageHandler.setDoNoSendToDlqKey(sqsMessage);
                sqsMessageHandler.setDoNotDelete(sqsMessage);
            } else {
                log.error("{} - Failed Matching Processor", ceId, e);
                try {
                    if (metaData == null) {
                        metaData = createMetaData(containerEvent, false);
                    }
                    if (tokens == null) {
                        tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
                    }
                    eventLogHandler.logEvent(metaData, sqsMessage.getBody(), COMPONENT,false, tokens, e);
                } catch (Exception logExp) {
                    log.error("{} - Could not write event ", ceId, logExp);
                }
            }
            throw new ProcessingException(e);
        } finally {
            long end = System.nanoTime();
            String message = "Completed ";
            if (sqsMessage != null) {
                message += "SQS ID : " + sqsMessage.getMessageId();
            }
            if (metaData != null) {
                message += "Workflow ID : " + metaData.getWorkflowId();
            }
            if (containerEvent != null) {
                message += "Container Event ID : " + containerEvent.getHashKey();
            }
            log.info("{} - Duration: {} ms", message, String.format("%.2f", (end - start)/1000000.0));
        }
    }

    //AbstractMatcher methods
    @Override
    protected String getMetadataComponentName() {
        return COMPONENT;
    };

    private String getContainerEventIdFromSqsMessage(Message sqsMessage) throws IOException {
        SNSEvent.SNS sns = SNSMapper.fromJsonString(sqsMessage.getBody(), SNSEvent.SNS.class);
        DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = SNSMapper.fromJsonString(sns.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
        Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
        return (OperationType.fromValue(dynamodbStreamRecord.getEventName()) == OperationType.INSERT)
                ? keys.getOrDefault("id", EMPTY_ATTRIBUTE).getS()
                : null;
    }

    protected void processPending(ContainerEvent containerEvent) {
        log.info("Sending Container Event Id: {} to pending table", containerEvent.getHashKey());
        containerEventPendingDao.save(containerEvent.getHashKey());
    }

    public Set<Subscription> filterSubscriptionsForPremiumVisibility(final ContainerEvent containerEvent, Set<Subscription> subscriptions) {
        if (subscriptions != null && !subscriptions.isEmpty()) {
            return subscriptions.stream().filter(subscription -> (isPremiumEvent(containerEvent) && isPremiumVisibilitySubscriber(subscription))
                    || (!isPremiumEvent(containerEvent) && !isPremiumVisibilitySubscriber(subscription))).collect(Collectors.toSet());

        }

        return null;
    }

    private boolean isPremiumEvent(ContainerEvent containerEvent) {
        return Boolean.TRUE.equals(containerEvent.getContainerEventSubmission().getPremiumEvent());
    }

    private boolean isPremiumVisibilitySubscriber(Subscription subscription) {
        boolean hasPremiumVisibility = false;
        if (subscription != null && subscription.getReadOnlyConfigurations() != null) {
            hasPremiumVisibility = subscription.getReadOnlyConfigurations().get(PREMIUM_VISIBILITY) != null &&
                    Boolean.TRUE.equals(Boolean.parseBoolean(subscription.getReadOnlyConfigurations().get(PREMIUM_VISIBILITY)));
        }
        return hasPremiumVisibility;
    }
}
