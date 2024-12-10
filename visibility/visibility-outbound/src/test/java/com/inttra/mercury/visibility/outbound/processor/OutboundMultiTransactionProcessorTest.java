package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.util.JsonSupport;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class OutboundMultiTransactionProcessorTest {

    private static final LocalDateTime NOW = LocalDateTime.now(Clock.systemUTC());

    @Mock
    private ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    @Mock
    private ContainerEventOutboundThresholdReadOnlyDao containerEventOutboundThresholdReadOnlyDao;

    @Mock
    private GISOutboundGenerator gisOutboundGenerator;

    @Mock
    SQSClient sqsClient;

    private OutboundProcessorConfig config;
    private OutboundMultiTransactionProcessor outboundMultiTransactionProcessor;

    @BeforeEach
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
    public void alreadyLockedIPF() {
        long lastDateTime = dateTimeToEpochMills(NOW, 5);
        OutboundThreshold outboundThreshold = createOutboundThreshold(1,10, 2, 1, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        doReturn(outboundThreshold).when(containerEventOutboundThresholdReadOnlyDao).getOutboundThreshold(anyInt());
        doReturn(false).when(containerEventOutboundThresholdDao).lockThreshold(anyInt(), anyLong());
        outboundMultiTransactionProcessor.process(sqsMessage);
        verify(containerEventOutboundThresholdDao, never()).forcedUnlockThreshold(anyInt(), anyLong(), anyLong());
    }

    @Test
    public void forcedUnlockPass() {
        long lastDateTime = dateTimeToEpochMills(NOW, 305);
        OutboundThreshold outboundThreshold = createOutboundThreshold(1,10, 2, 1, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        doReturn(outboundThreshold).when(containerEventOutboundThresholdReadOnlyDao).getOutboundThreshold(anyInt());
        doReturn(false).when(containerEventOutboundThresholdDao).lockThreshold(anyInt(), anyLong());
        doReturn(true).when(containerEventOutboundThresholdDao).forcedUnlockThreshold(anyInt(), anyLong(), anyLong());
        outboundMultiTransactionProcessor.process(sqsMessage);
        verify(containerEventOutboundThresholdDao, times(1)).forcedUnlockThreshold(anyInt(), anyLong(), anyLong());
    }

    @Test
    public void forcedUnlockFailed() {
        long lastDateTime = dateTimeToEpochMills(NOW, 305);
        OutboundThreshold outboundThreshold = createOutboundThreshold(1,10, 2, 1, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        doReturn(outboundThreshold).when(containerEventOutboundThresholdReadOnlyDao).getOutboundThreshold(anyInt());
        doReturn(false).when(containerEventOutboundThresholdDao).lockThreshold(anyInt(), anyLong());
        doReturn(false).when(containerEventOutboundThresholdDao).forcedUnlockThreshold(anyInt(), anyLong(), anyLong());
        outboundMultiTransactionProcessor.process(sqsMessage);
        verify(containerEventOutboundThresholdDao, times(1)).forcedUnlockThreshold(anyInt(), anyLong(), anyLong());
    }

    @Test
    public void failedToLockIPF() {
        long lastDateTime = dateTimeToEpochMills(NOW, 5);
        OutboundThreshold outboundThreshold = createOutboundThreshold(0,10, 2, 1, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        doReturn(outboundThreshold).when(containerEventOutboundThresholdReadOnlyDao).getOutboundThreshold(anyInt());
        doThrow(new RuntimeException("mocked error")).when(containerEventOutboundThresholdDao).lockThreshold(anyInt(), anyLong());
        assertThrows(ProcessingException.class, ()-> outboundMultiTransactionProcessor.process(sqsMessage));
    }

    @Test
    public void notReady() {
        long lastDateTime = dateTimeToEpochMills(NOW, 1);
        OutboundThreshold outboundThreshold = createOutboundThreshold(0,1, 10, 5, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        doReturn(outboundThreshold).when(containerEventOutboundThresholdReadOnlyDao).getOutboundThreshold(anyInt());
        outboundMultiTransactionProcessor.process(sqsMessage);
        verify(containerEventOutboundThresholdDao, never()).lockThreshold(anyInt(), anyLong());
    }

    @Test
    public void noOutputGenerated() {
        long lastDateTime = dateTimeToEpochMills(NOW, 10);
        OutboundThreshold outboundThreshold = createOutboundThreshold(0,10, 1, 5, lastDateTime, lastDateTime);
        Message sqsMessage = createMessage(outboundThreshold);
        OutboundTransactionResults outboundTransactionResults = OutboundTransactionResults.builder()
                .processedTransactionCount(0)
                .lastTransactionCreateTimestamp(new Date(lastDateTime))
                .build();
        doReturn(outboundThreshold).when(containerEventOutboundThresholdReadOnlyDao).getOutboundThreshold(anyInt());
        doReturn(true).when(containerEventOutboundThresholdDao).lockThreshold(anyInt(), anyLong());
        doReturn(outboundTransactionResults).when(gisOutboundGenerator).createAndSendBatchTransactions(anyInt(), anyInt(), any());
        doReturn(true).when(containerEventOutboundThresholdDao).unlockThreshold(anyInt(), anyInt(), anyLong(), anyLong());
        outboundMultiTransactionProcessor.process(sqsMessage);
        verify(containerEventOutboundThresholdDao).unlockThreshold(anyInt(), eq(0), anyLong(), eq(outboundTransactionResults.getLastTransactionCreateTimestamp().getTime()));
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
        message.setBody(JsonSupport.toJsonString(outboundThreshold));
        message.setReceiptHandle("handle");
        message.setMessageId("sqsMsgId");
        return message;
    }

    private long dateTimeToEpochMills(LocalDateTime lastDateTime, int minutesInPast) {
        return lastDateTime.minusMinutes(minutesInPast).toInstant(ZoneOffset.UTC).toEpochMilli();
    }
}