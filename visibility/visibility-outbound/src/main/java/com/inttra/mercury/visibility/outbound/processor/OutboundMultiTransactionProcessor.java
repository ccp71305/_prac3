package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdReadOnlyDao;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.config.SqsProcessConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.GISOutboundGenerator;
import com.inttra.mercury.visibility.outbound.processor.model.OutboundTransactionResults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Slf4j
public class OutboundMultiTransactionProcessor implements StatusEventProcessor<Message> {
    private static final double MAX_MINUTES_BETWEEN_EXECUTIONS = 120;
    private final OutboundProcessorConfig config;
    private final SqsMessageHandler sqsMessageHandler;
    private final ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    private final ContainerEventOutboundThresholdReadOnlyDao containerEventOutboundThresholdReadOnlyDao;
    private final GISOutboundGenerator gisOutboundGenerator;

    @Inject
    public OutboundMultiTransactionProcessor(SQSClient sqsClient,
                                             OutboundProcessorConfig config,
                                             ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao,
                                             ContainerEventOutboundThresholdReadOnlyDao containerEventOutboundThresholdReadOnlyDao,
                                             GISOutboundGenerator gisOutboundGenerator) {
        this.config = config;
        SqsProcessConfig sqsProcessConfig = config.getMultiTransactionSqsProcessConfig();
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, sqsProcessConfig.getSqsConfig(), sqsProcessConfig.getSqsThreadPoolConfig(), this::process);
        this.containerEventOutboundThresholdDao = containerEventOutboundThresholdDao;
        this.gisOutboundGenerator = gisOutboundGenerator;
        this.containerEventOutboundThresholdReadOnlyDao = containerEventOutboundThresholdReadOnlyDao;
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
        OutboundTransactionResults results = null;
        OutboundThreshold outboundThreshold = null;
        boolean locked = false;
        try {
            Integer integrationProfileFormatId = getIntegrationProfileFormatIdFromSqs(sqsMessage);
            outboundThreshold = containerEventOutboundThresholdReadOnlyDao.getOutboundThreshold(integrationProfileFormatId);

            int minutesSinceLastProcessed = getMinutesSinceLastProcessed(outboundThreshold.getLastExecutionDatetime());
            boolean crossedTimeThreshold = (minutesSinceLastProcessed >= outboundThreshold.getTimeLimitInMinutes());
            boolean crossedTransactionThreshold = (outboundThreshold.getTransactionCount() >= outboundThreshold.getTransactionsPerFile());
            Date lastCreationDate = new Date(outboundThreshold.getLastTransactionCreationDatetime());
            log.info("Processing Outbound Threshold: {},  crossedTimeThreshold = {}, crossedTransactionThreshold = {}",
                    outboundThreshold,
                    crossedTimeThreshold,
                    crossedTransactionThreshold);
            log.debug("For IPF ID {}, minutesSinceLastProcessed ({}) >= timeThresholdInMinutes ({}) -> {}",
                    outboundThreshold.getIntegrationProfileFormatId(),
                    minutesSinceLastProcessed,
                    outboundThreshold.getTimeLimitInMinutes(),
                    crossedTimeThreshold);
            log.debug("For IPF ID {}, transactionCount ({}) >= transactionsPerFile ({}) -> {}",
                    outboundThreshold.getIntegrationProfileFormatId(),
                    outboundThreshold.getTransactionCount(),
                    outboundThreshold.getTransactionsPerFile(),
                    crossedTransactionThreshold);

            // If ready to be processed
            if (outboundThreshold.getTransactionCount() > 0 &&
                    (crossedTimeThreshold || crossedTransactionThreshold)) {

                // Lock threshold
                if (containerEventOutboundThresholdDao.lockThreshold(outboundThreshold.getIntegrationProfileFormatId(), Instant.now().toEpochMilli())) {
                    log.info("Generating outbound file IPF ID: {}", outboundThreshold.getIntegrationProfileFormatId());
                    locked = true;
                    results = gisOutboundGenerator.createAndSendBatchTransactions(
                            outboundThreshold.getIntegrationProfileFormatId(),
                            outboundThreshold.getTransactionsPerFile(),
                            lastCreationDate);
                } else {
                    double maxInterval = (outboundThreshold.getTimeLimitInMinutes() + MAX_MINUTES_BETWEEN_EXECUTIONS);
                    if (minutesSinceLastProcessed > maxInterval) {
                        String errorMsg = String.format("IPF ID: %s was last processed on %s, exceeding maximum processing time of %s minutes",
                                outboundThreshold.getIntegrationProfileFormatId(),
                                new Date(outboundThreshold.getLastExecutionDatetime()),
                                maxInterval);
                        String forcedUnlock = (containerEventOutboundThresholdDao.forcedUnlockThreshold(
                                outboundThreshold.getIntegrationProfileFormatId(),
                                outboundThreshold.getLastExecutionDatetime(),
                                Instant.now().toEpochMilli())) ? "Was needed and was unlocked" : "Was not needed and not unlocked";

                        log.warn("{} - Forcing unlock of OutboundThreshold: {}", errorMsg, forcedUnlock);
                    } else {
                        log.warn("IPF ID {} is already locked for {} minutes. Could be an issue", outboundThreshold.getIntegrationProfileFormatId(), minutesSinceLastProcessed);
                    }
                }
            } else {
                log.info("IPF ID {} - Did not reach threshold or no transactions to process. Skipping outbound", outboundThreshold.getIntegrationProfileFormatId());
            }
        } catch (Exception e) {
            if (outboundThreshold != null) {
                log.error("Failed to process SQS message {}, Outbound IPF: {}", sqsMessage.getBody(),
                        outboundThreshold.getIntegrationProfileFormatId(), e);
            } else {
                log.error("Failed to process SQS message {}", sqsMessage.getBody(), e);
            }
            throw new ProcessingException(e);
        } finally {
            log.info("Processing finally. Locked status: {}, processed transactions: {}, last creating date: {}, as date: {}",
                    locked,
                    results != null ? results.getProcessedTransactionCount() : null,
                    results != null ? results.getLastTransactionCreateTimestamp().getTime() : null,
                    results != null ? results.getLastTransactionCreateTimestamp() : null);
            try {
                if (locked) {
                    if (results != null) {
                        containerEventOutboundThresholdDao.unlockThreshold(
                                outboundThreshold.getIntegrationProfileFormatId(),
                                results.getProcessedTransactionCount(),
                                Instant.now().toEpochMilli(),
                                results.getLastTransactionCreateTimestamp().getTime());
                    } else {
                        containerEventOutboundThresholdDao.unlockThreshold(
                                outboundThreshold.getIntegrationProfileFormatId(),
                                0,
                                Instant.now().toEpochMilli(),
                                outboundThreshold.getLastTransactionCreationDatetime());
                    }
                }
            } catch (Exception e) {
                log.error("Failed to UNLOCK IPF ID {}", outboundThreshold.getIntegrationProfileFormatId(), e);
            }
        }
    }

    private Integer getMinutesSinceLastProcessed(Long lastExecutionTimeMillis) {
        Instant lastExecutionTime = Instant.ofEpochMilli(lastExecutionTimeMillis);
        double minutes = Duration.between(lastExecutionTime, Instant.now(Clock.systemUTC())).toSeconds() / 60.0;
        return (int)Math.ceil(minutes);
    }

    private Integer getIntegrationProfileFormatIdFromSqs(Message sqsMessage) {
        if (sqsMessage != null && StringUtils.isNotBlank(sqsMessage.getBody())) {
            OutboundThreshold sqsThreshold = Json.fromJsonString(sqsMessage.getBody(), OutboundThreshold.class);
            if (sqsThreshold != null && sqsThreshold.getIntegrationProfileFormatId() != null) {
                return sqsThreshold.getIntegrationProfileFormatId();
            }
        }
        if (sqsMessage == null) {
            throw new IllegalArgumentException("SQS Message is null");
        } else {
            throw new IllegalArgumentException("Could not get IntegrationProfileFormatId from SQS message " + sqsMessage.getBody());
        }
    }
}
