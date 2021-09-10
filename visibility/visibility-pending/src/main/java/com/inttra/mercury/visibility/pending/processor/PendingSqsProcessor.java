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
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
public class PendingSqsProcessor extends AbstractMatcher implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-pending";
    // Maximum number of weeks to retry matching
    private static final int MAX_WEEKS = 2;
    private static final double HOURS_IN_MAX_WEEKS = MAX_WEEKS * 24.0;
    // With a 12-hour visibility timeout: 2 times per day * 7 days per week * # weeks
    private static final int MAX_READ_ATTEMPTS = 2 * 7 * MAX_WEEKS;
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
        String readCountValue = (sqsMessage != null && sqsMessage.getAttributes() != null)
                ? sqsMessage.getAttributes().get(MessageSystemAttributeName.ApproximateReceiveCount)
                : null;
        int readCount = Strings.isNullOrEmpty(readCountValue)
                ? 1
                : Integer.parseInt(readCountValue);
        log.debug("Read count = {}", readCount);

        String firstDateValue = (metaData != null && metaData.getProjections() != null)
                ? metaData.getProjections().get(ProcessingConstants.PENDING_START_TIME)
                : null;
        Instant firstDate = Strings.isNullOrEmpty(firstDateValue)
                ? Instant.now()
                : LocalDateTime.parse(firstDateValue).toInstant(ZoneOffset.UTC);
        log.debug("First Pending Date = {}", firstDate);

        return ( (readCount > MAX_READ_ATTEMPTS )
                || (Duration.between(firstDate, Instant.now()).toHours() / HOURS_IN_MAX_WEEKS > MAX_WEEKS) );
    }

    private void cancelMessage(Message sqsMessage, MetaData metaData )  {
        String containerEventId = getContainerEventIdFromMetaData(metaData);
        log.info("Failed to find match. Canceling SQS workflowId {} with Container Event DDB ID {}", metaData.getWorkflowId(), containerEventId);
        sqsClient.deleteMessage(config.getInboundSqsConfig().getUrl(), sqsMessage.getReceiptHandle());
    }

    private void processMessage(Message sqsMessage, MetaData metaData)  throws Exception {
        ContainerEvent containerEvent = null;
        try {
            String containerEventId = getContainerEventIdFromMetaData(metaData);
            log.info("Processing workflowId : {}, Container Event ID : {}", metaData.getWorkflowId(), containerEventId);

            containerEvent = containerEventDao.getSingleById(containerEventId);
            // find matching transactions
            if (transactionSearchService.findMatchingTransactions(containerEvent)) {

                // Get Subscriptions for Recipients from matched products
                Set<Subscription> subscriptions = integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(containerEvent.getEnrichedProperties().getRecipientCompanyIds());
                processOutbound(containerEvent, subscriptions);

                log.info("Found match. Deleting SQS workflowId {} with Container Event DDB ID {}", metaData.getWorkflowId(), containerEventId);
                sqsClient.deleteMessage(config.getInboundSqsConfig().getUrl(), sqsMessage.getReceiptHandle());

            } else {
                log.debug("No match found. Reprocess Container Event Id: {}", containerEventId);
                logEvent(metaData, sqsMessage.getBody(), containerEvent, true, null);
            }
        } catch (Exception e) {
            try {
                logEvent(metaData, sqsMessage.getBody(), containerEvent, false, e);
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

    private void logEvent(MetaData metaData, String content, ContainerEvent containerEvent, boolean status, Exception failure) {
        Map<String, String> tokens =  new HashMap<>();
        if (containerEvent != null) {
            tokens.put(ProcessingConstants.CE_DYNAMO_ID, containerEvent.getHashKey());
        }
        eventLogHandler.logEvent(metaData, content, getMetadataComponentName(), status, tokens, failure);
    }

}

