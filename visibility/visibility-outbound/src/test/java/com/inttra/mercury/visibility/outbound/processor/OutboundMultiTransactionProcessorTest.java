package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdReadOnlyDao;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.config.SqsProcessConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.GISOutboundGenerator;
import com.inttra.mercury.visibility.outbound.processor.model.OutboundTransactionResults;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.assertTrue;

public class OutboundMultiTransactionProcessorTest {
    private static final LocalDateTime NOW = LocalDateTime.now(Clock.systemUTC());

    @Mocked
    private ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    @Mocked
    private ContainerEventOutboundThresholdReadOnlyDao containerEventOutboundThresholdReadOnlyDao;

    @Mocked
    private GISOutboundGenerator gisOutboundGenerator;

    @Mocked
    SQSClient sqsClient;

    private OutboundProcessorConfig config;
    private OutboundMultiTransactionProcessor outboundMultiTransactionProcessor;

    @Before
    public void setup() {
        SQSConfig sqsConfig = new SQSConfig();
        sqsConfig.setMessagesPerRead(1);
        sqsConfig.setWaitInSeconds(1);
        sqsConfig.setUrl("in");
        sqsConfig.setDlqUrl("dlq");

        ThreadPoolConfig threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreads(1);
        threadPoolConfig.setMaximumTasks(1);
        SqsProcessConfig sqsProcessConfig = new SqsProcessConfig();

        sqsProcessConfig.setSqsConfig(sqsConfig);
        sqsProcessConfig.setSqsThreadPoolConfig(threadPoolConfig);

        config = new OutboundProcessorConfig();
        config.setOutboundS3Bucket("bucket");
        config.setOutboundS3path("path");
        config.setEnabled(true);
        config.setMultiTransactionSqsProcessConfig(sqsProcessConfig);
        config.setSingleTransactionSqsProcessConfig(sqsProcessConfig);

        outboundMultiTransactionProcessor = new OutboundMultiTransactionProcessor(
                sqsClient,
                config,
                containerEventOutboundThresholdDao,
                containerEventOutboundThresholdReadOnlyDao,
                gisOutboundGenerator
        );
    }

    @Test
    public void testIsEnabled() {
        assertTrue(outboundMultiTransactionProcessor.isEnabled());
    }

    @Test
    public void alreadyLockedIPF(@Capturing Logger logger) {
        long lastDateTime = dateTimeToEpochMills(NOW, 5);
        OutboundThreshold outboundThreshold = createOutboundThreshold(1,10, 2, 1, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        new Expectations() {{
            containerEventOutboundThresholdReadOnlyDao.getOutboundThreshold(anyInt);
            result = outboundThreshold;

            containerEventOutboundThresholdDao.lockThreshold(anyInt, anyLong);
            result = false;
        }};

        outboundMultiTransactionProcessor.process(sqsMessage);
        new Verifications() {{
            logger.warn("IPF ID {} is already locked for {} minutes. Could be an issue", anyInt, anyInt);
        }};
    }

    @Test
    public void forcedUnlockPass(@Capturing Logger logger) {
        long lastDateTime = dateTimeToEpochMills(NOW, 305);
        OutboundThreshold outboundThreshold = createOutboundThreshold(1,10, 2, 1, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        new Expectations() {{
            containerEventOutboundThresholdReadOnlyDao.getOutboundThreshold(anyInt);
            result = outboundThreshold;

            containerEventOutboundThresholdDao.lockThreshold(anyInt, anyLong);
            result = false;

            containerEventOutboundThresholdDao.forcedUnlockThreshold(anyInt, anyLong, anyLong);
            result = true;
        }};

        outboundMultiTransactionProcessor.process(sqsMessage);
        new Verifications() {{
            logger.warn("{} - Forcing unlock of OutboundThreshold: {}", anyString, "Was needed and was unlocked");
        }};
    }

    @Test
    public void forcedUnlockFailed(@Capturing Logger logger) {
        long lastDateTime = dateTimeToEpochMills(NOW, 305);
        OutboundThreshold outboundThreshold = createOutboundThreshold(1,10, 2, 1, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        new Expectations() {{
            containerEventOutboundThresholdReadOnlyDao.getOutboundThreshold(anyInt);
            result = outboundThreshold;

            containerEventOutboundThresholdDao.lockThreshold(anyInt, anyLong);
            result = false;

            containerEventOutboundThresholdDao.forcedUnlockThreshold(anyInt, anyLong, anyLong);
            result = false;
        }};

        outboundMultiTransactionProcessor.process(sqsMessage);
        new Verifications() {{
            logger.warn("{} - Forcing unlock of OutboundThreshold: {}", anyString, "Was not needed and not unlocked");
        }};
    }

    @Test(expected = ProcessingException.class)
    public void failedToLockIPF(@Capturing Logger logger) {
        long lastDateTime = dateTimeToEpochMills(NOW, 5);
        OutboundThreshold outboundThreshold = createOutboundThreshold(0,10, 2, 1, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        new Expectations() {{
            containerEventOutboundThresholdReadOnlyDao.getOutboundThreshold(anyInt);
            result = outboundThreshold;

            containerEventOutboundThresholdDao.lockThreshold(anyInt, anyLong);
            result = new Exception("mocked error");
        }};

        outboundMultiTransactionProcessor.process(sqsMessage);
    }

    @Test
    public void notReady(@Capturing Logger logger) {
        long lastDateTime = dateTimeToEpochMills(NOW, 1);
        OutboundThreshold outboundThreshold = createOutboundThreshold(0,1, 10, 5, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        new Expectations() {{
            containerEventOutboundThresholdReadOnlyDao.getOutboundThreshold(anyInt);
                result = outboundThreshold;
        }};

        outboundMultiTransactionProcessor.process(sqsMessage);
        new Verifications() {{
            logger.info("IPF ID {} - Did not reach threshold or no transactions to process. Skipping outbound", 3);
        }};
    }

    @Test
    public void noOutputGenerated(@Capturing Logger logger) {
        long lastDateTime = dateTimeToEpochMills(NOW, 10);
        OutboundThreshold outboundThreshold = createOutboundThreshold(0,10, 1, 5, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        OutboundTransactionResults outboundTransactionResults = OutboundTransactionResults.builder()
                .processedTransactionCount(0)
                .lastTransactionCreateTimestamp(new Date(lastDateTime))
                .build();

        new Expectations() {{
            containerEventOutboundThresholdReadOnlyDao.getOutboundThreshold(anyInt);
            result = outboundThreshold;

            containerEventOutboundThresholdDao.lockThreshold(anyInt, anyLong);
            result = true;
            gisOutboundGenerator.createAndSendBatchTransactions(anyInt, anyInt, (Date)any);
            result = outboundTransactionResults;
            containerEventOutboundThresholdDao.unlockThreshold(anyInt, anyInt, anyLong, anyLong);
            result = true;
        }};
        outboundMultiTransactionProcessor.process(sqsMessage);
        new Verifications() {{
            containerEventOutboundThresholdDao.unlockThreshold(
                    anyInt,
                    0,
                    anyLong,
                    outboundTransactionResults.getLastTransactionCreateTimestamp().getTime());
        }};
    }

    private OutboundThreshold createOutboundThreshold(int locked,
                                                      int transCount,
                                                      int transPerFile,
                                                      int minutesBetweenProcess,
                                                      long lastExecute,
                                                      long lastCreate) {
        return OutboundThreshold.builder()
                .integrationProfileFormatId(3)
                .transactionCount(transCount)
                .lastExecutionDatetime(lastExecute)
                .lastTransactionCreationDatetime(lastCreate)
                .locked(locked)
                .transactionsPerFile(transPerFile)
                .timeLimitInMinutes(minutesBetweenProcess)
                .build();
    }

    private Message createMessage(OutboundThreshold outboundThreshold) {
        Message message = new Message();
        message.setBody(Json.toJsonString(outboundThreshold));
        message.setReceiptHandle("handle");
        message.setMessageId("sqsMsgId");
        return message;
    }

    private long dateTimeToEpochMills(LocalDateTime lastDateTime, int minutesInPast) {
        return lastDateTime.minusMinutes(minutesInPast).toInstant(ZoneOffset.UTC).toEpochMilli();
    }
}