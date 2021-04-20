package com.inttra.mercury.visibility.outbound.processor;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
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
import java.time.ZoneId;
import java.time.ZoneOffset;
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
                    log.debug("Start instance " + i);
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
                .filter(threshold -> !threshold.getLocked())
                .forEach(this::lockAndGenerateOutput);

    }

    private void lockAndGenerateOutput(OutboundThreshold threshold) {
        boolean locked = false;
        Integer ipfId = threshold.getIntegrationProfileFormatId();
        OutboundTransactionResults results = null;
        try {
            locked = containerEventOutboundThresholdDao.lockThreshold(ipfId);
            if (locked) {
                IntegrationProfileFormat ipf = getValidIntegrationProfileFormat(ipfId);
                Integer transactionsPerFile = ipf.getTransactionsPerFile();
                Integer timeThresholdInMinutes = ipf.getTimeLimitInMinutes();
                int minutesSinceLastProcessed = getMinutesSinceLastProcessed(threshold.getLastExecutionDatetime());
                Date lastCreationDate = new Date(threshold.getLastTransactionCreationDatetime());
                if (transactionsPerFile <= threshold.getTransactionCount() ||
                        timeThresholdInMinutes <= minutesSinceLastProcessed) {
                    results = gisOutboundGenerator.createAndSendBatchTransactions(ipfId, transactionsPerFile, lastCreationDate);
                } else {
                    log.debug("Did not reach threshold. Skipping outbound");
                }
            } else {
                log.debug("IPF ID {} is already locked", ipfId);
            }
        } catch (Exception e) {
            log.error("Failed to process outbound for IPF: {}", ipfId, e);
        } finally {
            if (locked) {
                if (results != null && results.getProcessedTransactionCount() > 0) {
                    long now = Date.from(LocalDateTime.now().toInstant(ZoneOffset.UTC)).getTime();
                    containerEventOutboundThresholdDao.unlockThreshold(ipfId, results.getProcessedTransactionCount(), now, results.getLastTransactionCreateTimestamp().getTime());
                } else {
                    containerEventOutboundThresholdDao.unlockThreshold(ipfId);
                }
            }
        }
    }

    private IntegrationProfileFormat getValidIntegrationProfileFormat(Integer integrationProfileFormatId) {
        IntegrationProfileFormat integrationProfileFormat =
                integrationProfileFormatService.getIntegrationProfileFormat(String.valueOf(integrationProfileFormatId));
        if (integrationProfileFormat == null) {
            throw new ProcessingException("Could not find Integration Profile Format with ID " + integrationProfileFormatId);
        } else if (integrationProfileFormat.getTransactionsPerFile() == null ||
                integrationProfileFormat.getTimeLimitInMinutes() == null) {
            throw new ProcessingException("Integration Profile Format with ID " + integrationProfileFormatId + " is missing Status Event Attributes");
        }
        return integrationProfileFormat;
    }

    private Integer getMinutesSinceLastProcessed(Long lastExecutionTIme) {
        LocalDateTime lastExecutionTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(lastExecutionTIme), ZoneId.of("UTC"));
        double minutes = Duration.between(LocalDateTime.now(ZoneId.of("UTC")), lastExecutionTime).toSeconds() / 60.0;
        return (int)Math.ceil(minutes);
    }
}
