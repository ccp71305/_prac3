package com.inttra.mercury.visibility.outbound.processor;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.GISOutboundGenerator;
import com.inttra.mercury.visibility.outbound.processor.model.OutboundTransactionResults;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
public class OutboundTimedProcessor implements StatusEventProcessor<LocalDateTime> {
    private static final double MAX_MINUTES_BETWEEN_EXECUTIONS = 30;
    private final OutboundProcessorConfig config;
    private final ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    private final GISOutboundGenerator gisOutboundGenerator;
    private final ScheduledExecutorService executor;

    @Inject
    public OutboundTimedProcessor(OutboundProcessorConfig config,
                                  ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao,
                                  GISOutboundGenerator gisOutboundGenerator) {
        this.config = config;
        this.executor = Executors.newScheduledThreadPool(config.getExecutionThreads());
        this.containerEventOutboundThresholdDao = containerEventOutboundThresholdDao;
        this.gisOutboundGenerator = gisOutboundGenerator;
    }

    @Override
    public void start()  {
        // only start 1 thread every two minutes
        // assumes processing of all files cna be done within two minutes
        // may need to adjust
        executor.scheduleAtFixedRate(() -> this.process(LocalDateTime.now()), 0, config.getExecutionIntervalInSeconds(), TimeUnit.SECONDS);
    }

    @Override
    public void stop()  {
        executor.shutdown();
    }

    @Override
    public boolean isEnabled() {
        return config.isEnabled();
    }

    @Override
    public void process(LocalDateTime executionStart) throws ProcessingException {
        log.info("Execution start time: {}", executionStart);
        List<OutboundThreshold> thresholdList = containerEventOutboundThresholdDao.getOutboundThresholds();
        log.debug("IPFs to be processed: {}", thresholdList.size());

        // process each IPF in parallel
        // TODO: Consider using custom thread pool
        thresholdList.parallelStream()
                .filter(threshold-> {
                    boolean canContinue = this.canContinue(threshold);
                    if (canContinue) {
                        log.info("Processing {}", threshold);
                    } else {
                        log.info("Skipping {}", threshold);
                    }
                    return canContinue;
                })
                .forEach(this::lockAndGenerateOutput);
    }

    // If IPF is unlocked then continue processing
    // OR
    // If IPF has been locked for more than 30 minutes and forced IPF Unlock is valid, then continue processing
    private boolean canContinue(OutboundThreshold threshold) {
        return (threshold.isNotLocked()  && threshold.getTransactionCount() > 0) ||
                ((getMinutesSinceLastProcessed(threshold.getLastExecutionDatetime()) >= MAX_MINUTES_BETWEEN_EXECUTIONS) &&
                        containerEventOutboundThresholdDao.unlockThreshold(
                                threshold.getIntegrationProfileFormatId(),
                                0,
                                Instant.now().toEpochMilli(),
                                threshold.getLastTransactionCreationDatetime()));
    }

    private void lockAndGenerateOutput(OutboundThreshold threshold) {
        boolean locked = false;
        Integer ipfId = threshold.getIntegrationProfileFormatId();
        Integer transactionsPerFile = threshold.getTransactionsPerFile();
        Integer timeThresholdInMinutes = threshold.getTimeLimitInMinutes();
        OutboundTransactionResults results = null;
        log.debug("Checking outbound threshold: {}", threshold);
        try {
            int minutesSinceLastProcessed = getMinutesSinceLastProcessed(threshold.getLastExecutionDatetime());
            Date lastCreationDate = new Date(threshold.getLastTransactionCreationDatetime());
            boolean crossedTimeThreshold = (minutesSinceLastProcessed >= timeThresholdInMinutes);
            boolean crossedTransactionThreshold = (threshold.getTransactionCount() >= transactionsPerFile);
            log.debug("For IPF ID {}, minutesSinceLastProcessed ({}) >= timeThresholdInMinutes ({}) -> {}", threshold.getIntegrationProfileFormatId(), minutesSinceLastProcessed, timeThresholdInMinutes, crossedTimeThreshold);
            log.debug("For IPF ID {}, transactionCount ({}) >= transactionsPerFile ({}) -> {}", threshold.getIntegrationProfileFormatId(), threshold.getTransactionCount(), transactionsPerFile, crossedTransactionThreshold);
            if (threshold.getTransactionCount() > 0 &&
                    (crossedTimeThreshold || crossedTransactionThreshold)) {
                if (containerEventOutboundThresholdDao.lockThreshold(ipfId)) {
                    locked = true;
                    results = gisOutboundGenerator.createAndSendBatchTransactions(ipfId, transactionsPerFile, lastCreationDate);
                } else {
                    log.debug("IPF ID {} is already locked", ipfId);
                }
            } else {
                log.debug("Did not reach threshold or no transactions to process. Skipping outbound");
            }
        } catch (Exception e) {
            log.error("Failed to process outbound for IPF: {}", ipfId, e);
        } finally {
            if (locked) {
                if (results != null) {
                    containerEventOutboundThresholdDao.unlockThreshold(
                            ipfId,
                            results.getProcessedTransactionCount(),
                            Instant.now().toEpochMilli(),
                            results.getLastTransactionCreateTimestamp().getTime());
                } else {
                    containerEventOutboundThresholdDao.unlockThreshold(ipfId);
                }
            }
        }
    }

    private Integer getMinutesSinceLastProcessed(Long lastExecutionTimeMillis) {
        Instant lastExecutionTime = Instant.ofEpochMilli(lastExecutionTimeMillis);
        double minutes = Duration.between(lastExecutionTime, Instant.now()).toSeconds() / 60.0;
        return (int)Math.ceil(minutes);
    }
}
