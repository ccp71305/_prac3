package com.inttra.mercury.visibility.outbound.processor;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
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
import java.util.stream.IntStream;

@Slf4j
public class OutboundTimedProcessor implements StatusEventProcessor<LocalDateTime> {
    private final OutboundProcessorConfig config;
    private final ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final GISOutboundGenerator gisOutboundGenerator;
    private final ScheduledExecutorService executor;

    @Inject
    public OutboundTimedProcessor(OutboundProcessorConfig config,
                                  ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao,
                                  IntegrationProfileFormatService integrationProfileFormatService,
                                  GISOutboundGenerator gisOutboundGenerator) {
        this.config = config;
        this.executor = Executors.newScheduledThreadPool(config.getExecutionThreads());
        this.containerEventOutboundThresholdDao = containerEventOutboundThresholdDao;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.gisOutboundGenerator = gisOutboundGenerator;
    }

    @Override
    public void start()  {
        IntStream.range(0, config.getExecutionThreads())
                .forEach(i -> {
                    executor.scheduleAtFixedRate(() -> this.process(LocalDateTime.now()), 0, config.getExecutionIntervalInSeconds(), TimeUnit.SECONDS);
                });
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
        thresholdList.stream()
                .filter(threshold -> threshold.getLocked() == null || threshold.getLocked() == 0)
                .forEach(this::lockAndGenerateOutput);

    }

    private void lockAndGenerateOutput(OutboundThreshold threshold) {
        boolean locked = false;
        Integer ipfId = threshold.getIntegrationProfileFormatId();
        Integer transactionsPerFile = threshold.getTransactionsPerFile();
        Integer timeThresholdInMinutes = threshold.getTimeLimitInMinutes();
        OutboundTransactionResults results = null;
        try {
            int minutesSinceLastProcessed = getMinutesSinceLastProcessed(threshold.getLastExecutionDatetime());
            Date lastCreationDate = new Date(threshold.getLastTransactionCreationDatetime());
            log.debug("timeThresholdInMinutes <= minutesSinceLastProcessed -> {} <= {} -> {}", timeThresholdInMinutes, minutesSinceLastProcessed, (timeThresholdInMinutes <= minutesSinceLastProcessed));
            if (threshold.isNotLocked() &&
                    (transactionsPerFile <= threshold.getTransactionCount() || timeThresholdInMinutes <= minutesSinceLastProcessed)) {
                if (containerEventOutboundThresholdDao.lockThreshold(ipfId)) {
                    locked = true;
                    results = gisOutboundGenerator.createAndSendBatchTransactions(ipfId, transactionsPerFile, lastCreationDate);
                } else {
                    log.debug("IPF ID {} is already locked", ipfId);
                }
            } else {
                log.debug("Did not reach threshold. Skipping outbound");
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
        log.debug("Last execution time = {}, minutes from now is {}", lastExecutionTime, minutes);
        return (int)Math.ceil(minutes);
    }
}
