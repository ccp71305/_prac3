package com.inttra.mercury.visibility.pending.processor;

import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.MessageSystemAttributeName;
import com.google.inject.Inject;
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
import com.inttra.mercury.visibility.common.processor.matcher.AbstractMatcher;
import com.inttra.mercury.visibility.common.processor.matcher.IntegrationSubscriptionService;
import com.inttra.mercury.visibility.common.processor.matcher.TransactionSearchService;
import com.inttra.mercury.visibility.pending.config.PendingProcessorConfig;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.common.Strings;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Set;

@Slf4j
public class PendingSqsProcessor extends AbstractMatcher implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-pending";
    private static final int VISIBILITY_TIMEOUT_IN_HOURS = 12;
    // Maximum number of weeks to retry matching
    private static final int MAX_WEEKS = 1;
    // Number of hours in MAX_WEEKS
    private static final double HOURS_IN_MAX_WEEKS = MAX_WEEKS * 7 * 24.0;
    // With a 12-hour visibility timeout: 2 times per day * 7 days per week * # weeks
    private static final double MAX_READ_ATTEMPTS = HOURS_IN_MAX_WEEKS / VISIBILITY_TIMEOUT_IN_HOURS;
    private final PendingProcessorConfig config;
    private final PendingSqsHandler sqsMessageHandler;

    @Inject
    public PendingSqsProcessor(SQSClient sqsClient,
                               PendingProcessorConfig config,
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
        this.sqsMessageHandler = new PendingSqsHandler(sqsClient, config.getInboundSqsConfig(), config.getSqsThreadPoolConfig(), this::process);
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
            MetaData metaData = Json.fromJsonString(sqsMessage.getBody(), MetaData.class);
            if (stopProcessing(sqsMessage, metaData)) {
                cancelMessage(sqsMessage, metaData);
            } else {
                processMessage(sqsMessage, metaData);
            }
        } catch (Exception e) {
            log.error("Failed Pending Processor", e);
            throw new ProcessingException(e);
        }
    }

    //AbstractMatcher methods
    @Override
    protected String getMetadataComponentName() {
        return COMPONENT;
    };

    private boolean stopProcessing(Message sqsMessage, MetaData metaData)  {
        String firstDateValue = (metaData != null && metaData.getProjections() != null)
                ? metaData.getProjections().getOrDefault(ProcessingConstants.PENDING_START_TIME, null)
                : null;
        Instant firstDate = Strings.isNullOrEmpty(firstDateValue)
                ? Instant.now()
                : LocalDateTime.parse(firstDateValue).toInstant(ZoneOffset.UTC);
        log.debug("First Pending Date = {}", firstDate);
        double durationInHours = Math.ceil(Duration.between(firstDate, Instant.now()).toMinutes() / 60.0);

        String readCountValue = (sqsMessage != null && sqsMessage.getAttributes() != null)
                ? sqsMessage.getAttributes().getOrDefault(MessageSystemAttributeName.ApproximateReceiveCount.toString(), null)
                : null;
        double readCount = Strings.isNullOrEmpty(readCountValue)
                ? durationInHours / VISIBILITY_TIMEOUT_IN_HOURS
                : Integer.parseInt(readCountValue);
        log.debug("Read count = {}", readCount);

        return ( (readCount > MAX_READ_ATTEMPTS ) || (durationInHours > HOURS_IN_MAX_WEEKS) );
    }

    private void cancelMessage(Message sqsMessage, MetaData metaData )  {
        String containerEventId = getContainerEventIdFromMetaData(metaData);
        log.info("Failed to find match. Canceling SQS workflowId {} with Container Event DDB ID {}", metaData.getWorkflowId(), containerEventId);
        sqsClient.deleteMessage(config.getInboundSqsConfig().getUrl(), sqsMessage.getReceiptHandle());
    }

    private void processMessage(Message sqsMessage, MetaData metaData)  throws Exception {
        ContainerEvent containerEvent = null;
        Map<String, String> tokens = null;
        try {
            String containerEventId = getContainerEventIdFromMetaData(metaData);
            log.info("Processing workflowId : {}, Container Event ID : {}", metaData.getWorkflowId(), containerEventId);

            containerEvent = containerEventDao.getSingleById(containerEventId);
            // find matching transactions
            if (transactionSearchService.findMatchingTransactions(containerEvent)) {
                // Save container event before continuing
                containerEvent = containerEventDao.save(containerEvent);
                tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
                tokens.put(ProcessingConstants.MATCH_RESULT, String.valueOf(true));

                // Get Subscriptions for Recipients from matched products
                Set<Subscription> subscriptions = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(containerEvent.getEnrichedProperties().getRecipientCompanyIds());
                processOutbound(containerEvent, subscriptions, metaData, tokens, sqsMessage);

                log.info("Found match. Deleting SQS workflowId {} with Container Event DDB ID {}", metaData.getWorkflowId(), containerEventId);
                sqsClient.deleteMessage(config.getInboundSqsConfig().getUrl(), sqsMessage.getReceiptHandle());

            } else {
                log.debug("No match found. Reprocess Container Event Id: {}", containerEventId);
                tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
                eventLogHandler.logEvent(metaData, sqsMessage.getBody(), COMPONENT, true, tokens, null);
            }
        } catch (Exception e) {
            try {
                if (tokens == null) {
                    tokens = ProcessingConstants.buildContainerEventTokens(containerEvent);
                }
                eventLogHandler.logEvent(metaData, sqsMessage.getBody(), COMPONENT, false, tokens, e);
            } catch (Exception logExp) {
                log.error("Could not write event ", logExp);
            }
            throw e;
        }
    }

    private String getContainerEventIdFromMetaData(MetaData metaData)  {
        Map<String, String> projections = metaData.getProjections();
        String containerEventId = (projections != null)
                ? projections.getOrDefault(ProcessingConstants.CE_DYNAMO_ID, null)
                : null;
        if (Strings.isNullOrEmpty(containerEventId)) {
            log.error("Could not find Container Event DDB ID in MetaData: {}", metaData);
            throw new IllegalArgumentException("Could not find Container Event DDB ID in MetaData");
        }
        return  containerEventId;
    }
}

