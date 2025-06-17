package com.inttra.mercury.visibility.pending.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventPending;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ActionType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventPendingDao;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.exception.RecoverableException;
import com.inttra.mercury.visibility.common.processor.model.PendingFilter;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.matcher.processor.IntegrationSubscriptionService;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.TransactionSearchService;
import com.inttra.mercury.visibility.pending.config.PendingProcessorConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class PendingSqsProcessorTest {
    @Mock
    private SQSClient sqsClient;
    @Mock
    private ContainerEventDao containerEventDao;
    @Mock
    private TransactionSearchService transactionSearchService;
    @Mock
    private IntegrationSubscriptionService integrationSubscriptionService;
    @Mock
    private RandomGenerator randomGenerator;
    @Mock
    private ContainerEventOutboundDao containerEventOutboundDao;
    @Mock
    private SqsMessageHandler sqsMessageHandler;
    @Mock
    private FormatService formatService;
    @Mock
    private ContainerEventPendingDao containerEventPendingDao;
    @Mock
    private EventLogHandler eventLogHandler;
    @Mock
    IntegrationProfileFormatService integrationProfileFormatService;

    private String CE_IN_ID = "CE_IN_ID";
    private String CE_IN_CREATE_DATE = "2021-11-01";
    private String WORKFLOW_ID = "WROKFLOW-1";
    private SQSConfig sqsConfig;
    private PendingProcessorConfig config;
    private PendingSqsProcessor pendingSqsProcessor;
    private ThreadPoolConfig threadPoolConfig;
    private Message sqsMessage;

    @BeforeEach
    public void setup() {

        sqsConfig = new SQSConfig();
        sqsConfig.setMessagesPerRead(1);
        sqsConfig.setWaitInSeconds(1);
        sqsConfig.setUrl("in");
        sqsConfig.setDlqUrl("dlq");

        threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreads(1);
        threadPoolConfig.setMaximumTasks(1);

        config = new PendingProcessorConfig();
        config.setEnabled(true);
        config.setInboundSqsConfig(sqsConfig);
        config.setOutboundSqsConfig(sqsConfig);
        config.setSqsThreadPoolConfig(threadPoolConfig);

        pendingSqsProcessor = new PendingSqsProcessor(
                sqsClient,
                config,
                transactionSearchService,
                integrationSubscriptionService,
                randomGenerator,
                containerEventDao,
                containerEventOutboundDao,
                formatService,
                eventLogHandler,
                containerEventPendingDao,
                integrationProfileFormatService);

        sqsMessage = createMessage(LocalDate.of(2021, 1, 1), "aa");
    }

    @Test
    public void invalidMessage() {
        Message message = createMessage(null, null);
        assertThrows(ProcessingException.class, ()-> pendingSqsProcessor.process(message));
    }

    @Test
    public void noTransaction() {
        doReturn(Collections.emptyList()).when(containerEventPendingDao).getPendingTransactionsByDate(any(), anyString());
        pendingSqsProcessor.process(sqsMessage);
        verify(containerEventPendingDao).getPendingTransactionsByDate(any(), anyString());
    }

    @Test
    public void noMatch() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent(CE_IN_ID, false);
        List<ContainerEventPending> pendingList = List.of(new ContainerEventPending(LocalDate.of(2021,1,1), CE_IN_ID, new Date()));

        doReturn(pendingList).when(containerEventPendingDao).getPendingTransactionsByDate(any(), anyString());
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        doNothing().when(transactionSearchService).bulkMatchTransactions(any());
        pendingSqsProcessor.process(sqsMessage);
        verify(transactionSearchService, only()).bulkMatchTransactions(any());
    }

    @Test
    public void match() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent(CE_IN_ID, true);
        ContainerEventPending containerEventPending = new ContainerEventPending(LocalDate.of(2021,1,1), CE_IN_ID, new Date());
        List<ContainerEventPending> pendingList = List.of(containerEventPending);

        Subscription subscription = Subscription.builder()
                .activeFlag(true)
                .actions(List.of(
                        Action.builder()
                                .actionType(ActionType.EDI)
                                .refId("1")
                                .build()
                ))
                .conditionOperator(ConditionOperator.AND)
                .conditions(new ArrayList<>())
                .hashKey("sub-1")
                .build();
        Set<Subscription> subscriptions = new HashSet<>();
        subscriptions.add(subscription);

        IntegrationProfileFormatAttribute batchSizeAttribute = new IntegrationProfileFormatAttribute();
        batchSizeAttribute.setCode(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name());
        batchSizeAttribute.setValue("1");

        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setIntegrationProfileId(1);
        ipf.setIntegrationProfileFormatAttributes(List.of(batchSizeAttribute));
        Map<IntegrationProfileFormat, Subscription> ipfSubscriptionMap = Map.of(
                ipf, subscription
        );
        ContainerEventOutbound containerEventOutbound = ContainerEventOutbound.builder()
                .inboundContainerEventId("1")
                .integrationProfileFormatId("1")
                .sequenceNumber("1620073435")
                .build();
        doReturn(pendingList).when(containerEventPendingDao).getPendingTransactionsByDate(any(), anyString());
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        doReturn(subscriptions).when(integrationSubscriptionService).getOutboundSubscriptionsByCompanyId(any());
        doReturn(containerEventOutbound).when(containerEventOutboundDao).createContainerEventOutbound(anyString(), any(), anyString(), any());
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        doNothing().when(sqsClient).sendMessage(anyString(), anyString());
        doReturn(ipfSubscriptionMap).when(integrationSubscriptionService).getSubscriptionsPerIntegrationProfileFormat(any());
        doReturn(new Format()).when(formatService).getFormat(anyString());
        pendingSqsProcessor.process(sqsMessage);
        verify(containerEventPendingDao, times(1)).delete(containerEventPending);
    }

    @Test
    public void matchWithElasticError() {
        ContainerEventPending containerEventPending = new ContainerEventPending(LocalDate.of(2021,1,1), CE_IN_ID, new Date());
        List<ContainerEventPending> pendingList = List.of(containerEventPending);
        doReturn(pendingList).when(containerEventPendingDao).getPendingTransactionsByDate(any(), anyString());
        doReturn(TestUtil.newContainerEvent(CE_IN_ID, true)).when(containerEventDao).getSingleById(anyString());
        doThrow(new RecoverableException("Elastic search busy")).when(transactionSearchService).bulkMatchTransactions(any());
        try {
            pendingSqsProcessor.process(sqsMessage);
        } catch (Exception e) {
            assertInstanceOf(ProcessingException.class, e);
            assertTrue(e.getMessage().contains("Elastic search busy"));
            verify(transactionSearchService, times(1)).bulkMatchTransactions(any());
        }
    }

    private Message createMessage(LocalDate date, String prefix) {
        PendingFilter pendingFilter = new PendingFilter(date, prefix);
        Message message = new Message();
        message.setBody(JsonSupport.toJsonString(pendingFilter));
        message.setReceiptHandle("handle");
        message.setMessageId("sqsMsgId");
        return message;
    }

}