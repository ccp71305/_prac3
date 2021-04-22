package com.inttra.mercury.visibility.outbound.processor;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.GISOutboundGenerator;
import com.inttra.mercury.visibility.outbound.processor.model.OutboundTransactionResults;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertTrue;

public class OutboundTimedProcessorTest {
    @Mocked
    private ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;

    @Mocked
    private IntegrationProfileFormatService integrationProfileFormatService;

    @Mocked
    private GISOutboundGenerator gisOutboundGenerator;

    private OutboundProcessorConfig config;
    private OutboundTimedProcessor outboundTimedProcessor;

    @Before
    public void setup() {
        config = new OutboundProcessorConfig();
        config.setOutboundS3Bucket("bucket");
        config.setOutboundS3path("path");
        config.setEnabled(true);
        config.setExecutionThreads(1);
        config.setExecutionIntervalInSeconds(2);

        outboundTimedProcessor = new OutboundTimedProcessor(
                config,
                containerEventOutboundThresholdDao,
                integrationProfileFormatService,
                gisOutboundGenerator
        );
    }

    @Test
    public void testStart(@Capturing Logger logger) {
        OutboundProcessorConfig localConfig = new OutboundProcessorConfig();
        localConfig.setOutboundS3Bucket("bucket");
        localConfig.setOutboundS3path("path");
        localConfig.setEnabled(true);
        localConfig.setExecutionThreads(2);
        localConfig.setExecutionIntervalInSeconds(2);

        OutboundTimedProcessor localOutboundTimedProcessor = new OutboundTimedProcessor(
                localConfig,
                containerEventOutboundThresholdDao,
                integrationProfileFormatService,
                gisOutboundGenerator
        );

        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = Collections.emptyList();
        }};

        localOutboundTimedProcessor.start();
        try {
            Thread.sleep(100);
        } catch (Exception e) {
            // do nothing
        }
        localOutboundTimedProcessor.stop();
        new Verifications() {{
            localOutboundTimedProcessor.process((LocalDateTime) any); times = 2;
        }};
    }

    @Test
    public void testIsEnabled() {
        assertTrue(outboundTimedProcessor.isEnabled());
    }

    @Test
    public void lockedIPF(@Capturing Logger logger) {
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(1)
                .locked(1)
                .build();
        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = List.of(outboundThreshold);
        }};

        outboundTimedProcessor.start();
        try {
            Thread.sleep(100);
        } catch (Exception e) {
            // do nothing
        }
        outboundTimedProcessor.stop();
        new Verifications() {{
            containerEventOutboundThresholdDao.getOutboundThresholds(); times = 1;
            containerEventOutboundThresholdDao.lockThreshold(anyInt); times = 0;
        }};
    }

    @Test
    public void failedLockedIPF(@Capturing Logger logger) {
        Integer ipfId = 1;
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(ipfId)
                .transactionsPerFile(3)
                .timeLimitInMinutes(1)
                .transactionCount(3)
                .lastExecutionDatetime(0L)
                .lastTransactionCreationDatetime(0L)
                .locked(0)
                .build();
        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = List.of(outboundThreshold);
            containerEventOutboundThresholdDao.lockThreshold(ipfId);
            result = false;
        }};

        outboundTimedProcessor.start();
        try {
            Thread.sleep(100);
        } catch (Exception e) {
            // do nothing
        }
        outboundTimedProcessor.stop();
        new Verifications() {{
            containerEventOutboundThresholdDao.lockThreshold(ipfId); times = 1;
            containerEventOutboundThresholdDao.unlockThreshold(anyInt); times = 0;
        }};
    }

    @Test
    public void notReady(@Capturing Logger logger) {
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(1)
                .locked(0)
                .lastExecutionDatetime(Instant.now().minus(1L, ChronoUnit.MINUTES).toEpochMilli())
                .lastTransactionCreationDatetime(Instant.now().minus(1L, ChronoUnit.MINUTES).toEpochMilli())
                .transactionCount(0)
                .transactionsPerFile(3)
                .timeLimitInMinutes(10)
                .build();
        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = List.of(outboundThreshold);
        }};

        outboundTimedProcessor.start();
        try {
            Thread.sleep(100);
        } catch (Exception e) {
            // do nothing
        }
        outboundTimedProcessor.stop();
        new Verifications() {{
            logger.debug("Did not reach threshold. Skipping outbound"); times=1;
        }};
    }

    @Test
    public void noOutputGenerated(@Capturing Logger logger) {
        long nowAsLong = Instant.now().minus(10L, ChronoUnit.MINUTES).toEpochMilli();
        Date now = new Date(nowAsLong);
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(1)
                .locked(0)
                .lastExecutionDatetime(nowAsLong)
                .lastTransactionCreationDatetime(nowAsLong)
                .transactionCount(20)
                .transactionsPerFile(5)
                .timeLimitInMinutes(5)
                .build();
        OutboundTransactionResults outboundTransactionResults = OutboundTransactionResults.builder()
                .processedTransactionCount(0)
                .lastTransactionCreateTimestamp(now)
                .build();

        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = List.of(outboundThreshold);
            containerEventOutboundThresholdDao.lockThreshold(anyInt);
            result = true;
            gisOutboundGenerator.createAndSendBatchTransactions(anyInt, anyInt, (Date)any);
            result = outboundTransactionResults;
        }};

        outboundTimedProcessor.start();
        try {
            Thread.sleep(100);
        } catch (Exception e) {
            // do nothing
        }
        outboundTimedProcessor.stop();
        new Verifications() {{
            containerEventOutboundThresholdDao.unlockThreshold(
                    anyInt,
                    0,
                    anyLong,
                    outboundTransactionResults.getLastTransactionCreateTimestamp().getTime());
        }};
    }

    @Test
    public void outputGenerated(@Capturing Logger logger) {
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(1)
                .locked(0)
                .lastExecutionDatetime(LocalDateTime.now().minusMinutes(3L).toInstant(ZoneOffset.UTC).toEpochMilli())
                .lastTransactionCreationDatetime(LocalDateTime.now().minusMinutes(3L).toInstant(ZoneOffset.UTC).toEpochMilli())
                .transactionCount(20)
                .transactionsPerFile(10)
                .timeLimitInMinutes(1)
                .build();
        OutboundTransactionResults outboundTransactionResults = OutboundTransactionResults.builder()
                .processedTransactionCount(10)
                .lastTransactionCreateTimestamp(Date.from(Instant.now()))
                .build();

        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = List.of(outboundThreshold);
            containerEventOutboundThresholdDao.lockThreshold(anyInt);
            result = true;
            gisOutboundGenerator.createAndSendBatchTransactions(anyInt, anyInt, (Date)any);
            result = outboundTransactionResults;
        }};

        outboundTimedProcessor.start();
        try {
            Thread.sleep(100);
        } catch (Exception e) {
            // do nothing
        }
        outboundTimedProcessor.stop();
        new Verifications() {{
            containerEventOutboundThresholdDao.unlockThreshold(anyInt, anyInt, anyLong, anyLong); times=1;
        }};
    }
}