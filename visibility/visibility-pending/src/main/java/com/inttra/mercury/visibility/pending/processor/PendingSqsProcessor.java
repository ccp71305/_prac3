package com.inttra.mercury.visibility.pending.processor;

import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.MessageSystemAttributeName;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.logging.ErrorHelper;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.Annotations;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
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
import java.util.Collections;
import java.util.Map;

import static com.inttra.mercury.visibility.common.processor.ProcessingConstants.DYNAMO_ID;

@Slf4j
public class PendingSqsProcessor extends AbstractMatcher implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-pending";
    // Maximum number of weeks to retry matching
    private static final int MAX_WEEKS = 6;
    // With a 12 hour visibility timeout: 2 times per day * 7 days per week * # weeks
    private static final int MAX_READ_ATTEMPTS = 2 * 7 * MAX_WEEKS;
    private final PendingProcessorConfig config;
    private final PendingSqsHandler sqsMessageHandler;
    private final EventLogger eventLogger;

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
                               EventLogger eventLogger) {
        super(sqsClient,
                transactionSearchService,
                integrationSubscriptionService,
                randomGenerator,
                containerEventDao,
                containerEventOutboundDao,
                containerEventOutboundThresholdDao,
                formatService,
                config.getOutboundSqsConfig());
        this.config = config;
        this.sqsMessageHandler = new PendingSqsHandler(sqsClient, config.getInboundSqsConfig(), config.getSqsThreadPoolConfig(), this::process);
        this.eventLogger = eventLogger;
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
        if (canContinue(sqsMessage)) {
            processMessage(sqsMessage);
        } else {
            cancelMessage(sqsMessage);
        }
    }

    //AbstractMatcher methods
    @Override
    protected String getMetadataComponentName() {
        return COMPONENT;
    };

    private boolean canContinue(Message sqsMessage)  {
        String readCountValue = sqsMessage.getAttributes().getOrDefault(MessageSystemAttributeName.ApproximateReceiveCount, "1");
        int readCount = Strings.isNullOrEmpty(readCountValue)
                ? 1
                : Integer.parseInt(readCountValue);

        String firstDateValue = sqsMessage.getAttributes().getOrDefault(MessageSystemAttributeName.ApproximateFirstReceiveTimestamp , "0");
        Instant firstDate = Strings.isNullOrEmpty(firstDateValue)
                ? Instant.now()
                : Instant.ofEpochMilli(Long.parseLong(firstDateValue));

        return ( (readCount <= MAX_READ_ATTEMPTS )
                || (Duration.between(firstDate, Instant.now()).toDays() / 7.0 <= MAX_WEEKS) );
    }

    private void cancelMessage(Message sqsMessage)  {
        try {
            MetaData metaData = Json.fromJsonString(sqsMessage.getBody(), MetaData.class);
            String containerEventId = getContainerEventIdFromMetaData(metaData);
            log.info("Processing workflowId : {} with Container Event DDB ID {}", metaData.getWorkflowId(), containerEventId);
            sqsClient.deleteMessage(config.getInboundSqsConfig().getUrl(), sqsMessage.getReceiptHandle());
        } catch (Exception e) {
            log.error("Failed Pending Processor", e);
            throw new ProcessingException(e);
        }
    }

    private void processMessage(Message sqsMessage)  {
        MetaData metaData = null;
        Event startRunEvent = null;
        boolean matched = false;
        ContainerEvent containerEvent = null;
        Exception failureCause = null;
        try {
            metaData = Json.fromJsonString(sqsMessage.getBody(), MetaData.class);
            log.info("Processing workflowId : {}", metaData.getWorkflowId());
            startRunEvent = startRunEvent(metaData, sqsMessage);

            String containerEventId = getContainerEventIdFromMetaData(metaData);
            if (Strings.isNullOrEmpty(containerEventId)) {
                log.error("Could not find Container Event DDB ID in MetaData: {}", metaData);
                throw new IllegalArgumentException("Could not find Container Event DDB ID in MetaData");
            }
            log.info("Processing DDB Container Event ID : {}", containerEventId);
            containerEvent = getContainerEvent(containerEventId);

            if (containerEvent != null) {
                // Match transactions
                if ( (matched = updateContainerEventWithMatchedTransactions(containerEvent))) {
                    processMatchedContainer(containerEvent);
                }
            } else {
                log.debug("Ignoring DDB ID: {}", containerEventId);
            }
        } catch (Exception e) {
            log.error("Failed Pending Processor", e);
            failureCause = e;
            throw new ProcessingException(e);
        } finally {
            if (metaData != null) {
                try {
                    boolean status = (failureCause == null);
                    Annotations annotations = (failureCause != null)
                            ? ErrorHelper.createAnnotations(failureCause, COMPONENT)
                            : null;
                    MetaData newMetaData = updateMetaData(metaData, status, matched);
                    publishCloseRunEvent(newMetaData, startRunEvent, status, annotations);
                } catch (Exception e) {
                    log.error("Failed logging message to event tracker", e);
                }
            }
        }
    }

    private Event startRunEvent(MetaData metaData, Message sqsMessage) {
        String runId = randomGenerator.randomUUID();
        return eventLogger.logStartRunEvent(metaData, runId, sqsMessage.getBody(), COMPONENT);
    }

    private String getContainerEventIdFromMetaData(MetaData metaData)  {
        Map<String, String> projections = metaData.getProjections();
        return  (projections != null)
                ? projections.getOrDefault(DYNAMO_ID, null)
                : null;
    }

    private MetaData updateMetaData(MetaData metaData,
                                    boolean status,
                                    boolean matched) {
        String exitStatus = (status) ? MetaData.EXIT_STATUS_SUCCESS : MetaData.EXIT_STATUS_FAILURE;
        Map<String, String> projections = metaData.getProjections();
        projections.put("pendingFoundMatch", String.valueOf(matched));
        return new MetaData.Builder(
                metaData.getWorkflowId(),
                metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                metaData.getBucket(),
                metaData.getFileName(),
                getMetadataComponentName(),
                LocalDateTime.now())
                .setProjections(projections)
                .setExitStatus(exitStatus)
                .build();
    }

    private void publishCloseRunEvent(final MetaData metaData,
                                      final Event startRunEvent,
                                      boolean success,
                                      Annotations annotations) {
        eventLogger.logCloseRunEvent(
                metaData,
                startRunEvent,
                startRunEvent.getRunId(),
                metaData.toJsonString(),
                getMetadataComponentName(),
                success,
                Collections.emptyMap(),
                annotations);
    }

}

