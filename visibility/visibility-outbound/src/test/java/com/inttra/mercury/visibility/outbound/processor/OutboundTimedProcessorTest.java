package com.inttra.mercury.visibility.outbound.processor;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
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
        config.setExecutionThreads(2);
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
        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = Collections.emptyList();
        }};

        outboundTimedProcessor.start();
        try {
            Thread.sleep(100);
        } catch (Exception e) {
            // do nothing
        }
        outboundTimedProcessor.stop();
        new Verifications() {{
            outboundTimedProcessor.process((LocalDateTime) any); times = 2;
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
                .locked(true)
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
            containerEventOutboundThresholdDao.getOutboundThresholds(); times = 2;
            containerEventOutboundThresholdDao.lockThreshold(anyInt); times = 0;
        }};
    }

    @Test
    public void failedLockedIPF(@Capturing Logger logger) {
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(1)
                .locked(false)
                .build();
        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = List.of(outboundThreshold);
            containerEventOutboundThresholdDao.lockThreshold(anyInt);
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
            containerEventOutboundThresholdDao.getOutboundThresholds(); times = 2;
            containerEventOutboundThresholdDao.lockThreshold(anyInt); times = 2;
            containerEventOutboundThresholdDao.unlockThreshold(anyInt); times = 0;
        }};
    }

    @Test
    public void invalidIPF(@Capturing Logger logger) {
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(1)
                .locked(false)
                .build();
        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = List.of(outboundThreshold);
            containerEventOutboundThresholdDao.lockThreshold(anyInt);
            result = true;
            integrationProfileFormatService.getIntegrationProfileFormat(anyString);
            result = null;
        }};

        outboundTimedProcessor.start();
        try {
            Thread.sleep(100);
        } catch (Exception e) {
            // do nothing
        }
        outboundTimedProcessor.stop();
        new Verifications() {{
            containerEventOutboundThresholdDao.getOutboundThresholds(); times = 2;
            containerEventOutboundThresholdDao.lockThreshold(anyInt); times = 2;
            containerEventOutboundThresholdDao.unlockThreshold(anyInt); times = 2;
        }};
    }

    @Test
    public void notReady(@Capturing Logger logger, @Mocked IntegrationProfileFormat ipf) {
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(1)
                .locked(false)
                .lastExecutionDatetime(LocalDateTime.now().minusMinutes(1L).toInstant(ZoneOffset.UTC).toEpochMilli())
                .lastTransactionCreationDatetime(LocalDateTime.now().minusMinutes(1l).toInstant(ZoneOffset.UTC).toEpochMilli())
                .transactionCount(0)
                .build();
        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = List.of(outboundThreshold);
            containerEventOutboundThresholdDao.lockThreshold(anyInt);
            result = true;
            integrationProfileFormatService.getIntegrationProfileFormat(anyString);
            result = ipf;
            ipf.getTransactionsPerFile();
            result = 10;
            ipf.getTimeLimitInMinutes();
            result = 10;
        }};

        outboundTimedProcessor.start();
        try {
            Thread.sleep(100);
        } catch (Exception e) {
            // do nothing
        }
        outboundTimedProcessor.stop();
        new Verifications() {{
            logger.debug("Did not reach threshold. Skipping outbound"); times=2;
        }};
    }

    @Test
    public void noOutputGenerated(@Capturing Logger logger, @Mocked IntegrationProfileFormat ipf) {
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(1)
                .locked(false)
                .lastExecutionDatetime(LocalDateTime.now().minusMinutes(3L).toInstant(ZoneOffset.UTC).toEpochMilli())
                .lastTransactionCreationDatetime(LocalDateTime.now().minusMinutes(3L).toInstant(ZoneOffset.UTC).toEpochMilli())
                .transactionCount(20)
                .build();
        OutboundTransactionResults outboundTransactionResults = OutboundTransactionResults.builder()
                .processedTransactionCount(0)
                .build();

        new Expectations() {{
            containerEventOutboundThresholdDao.getOutboundThresholds();
            result = List.of(outboundThreshold);
            containerEventOutboundThresholdDao.lockThreshold(anyInt);
            result = true;
            integrationProfileFormatService.getIntegrationProfileFormat(anyString);
            result = ipf;
            ipf.getTransactionsPerFile();
            result = 10;
            ipf.getTimeLimitInMinutes();
            result = 1;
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
            containerEventOutboundThresholdDao.unlockThreshold(anyInt); times=2;
        }};
    }

    @Test
    public void outputGenerated(@Capturing Logger logger, @Mocked IntegrationProfileFormat ipf) {
        OutboundThreshold outboundThreshold = OutboundThreshold.builder()
                .integrationProfileFormatId(1)
                .locked(false)
                .lastExecutionDatetime(LocalDateTime.now().minusMinutes(3L).toInstant(ZoneOffset.UTC).toEpochMilli())
                .lastTransactionCreationDatetime(LocalDateTime.now().minusMinutes(3L).toInstant(ZoneOffset.UTC).toEpochMilli())
                .transactionCount(20)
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
            integrationProfileFormatService.getIntegrationProfileFormat(anyString);
            result = ipf;
            ipf.getTransactionsPerFile();
            result = 10;
            ipf.getTimeLimitInMinutes();
            result = 1;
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
            containerEventOutboundThresholdDao.unlockThreshold(anyInt, anyInt, anyLong, anyLong); times=2;
        }};
    }
}