package com.inttra.mercury.visibility.pending.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventPending;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventPendingDao;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.matcher.processor.IntegrationSubscriptionService;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.TransactionSearchService;
import com.inttra.mercury.visibility.pending.config.PendingProcessorConfig;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PendingSqsProcessorTest {
    @Mocked
    private SQSClient sqsClient;
    @Mocked
    private ContainerEventDao containerEventDao;
    @Mocked
    private TransactionSearchService transactionSearchService;
    @Mocked
    private IntegrationSubscriptionService integrationSubscriptionService;
    @Mocked
    private RandomGenerator randomGenerator;
    @Mocked
    private ContainerEventOutboundDao containerEventOutboundDao;
    @Mocked
    private SqsMessageHandler sqsMessageHandler;
    @Mocked
    private ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    @Mocked
    private FormatService formatService;
    @Mocked
    private ContainerEventPendingDao containerEventPendingDao;
    @Mocked
    private EventLogHandler eventLogHandler;

    private String CE_IN_ID = "CE_IN_ID";
    private String CE_IN_CREATE_DATE = "2021-11-01";
    private String WORKFLOW_ID = "WROKFLOW-1";
    private SQSConfig sqsConfig;
    private PendingProcessorConfig config;
    private PendingSqsProcessor pendingSqsProcessor;
    private ThreadPoolConfig threadPoolConfig;
    private Message sqsMessage;

    @Before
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
                containerEventOutboundThresholdDao,
                formatService,
                eventLogHandler,
                containerEventPendingDao);

        sqsMessage = createMessage("2021-01-01");
    }

    @Test(expected = ProcessingException.class)
    public void invalidMessage(@Capturing Logger logger) {
        Message message = createMessage("[]");
        pendingSqsProcessor.process(message);
    }

    @Test
    public void noTransaction(@Capturing Logger logger) {
        new Expectations() {{
            containerEventPendingDao.getPendingTransactionsByDate((LocalDate) any, anyString);
            result = Collections.emptyList();
        }};
        pendingSqsProcessor.process(sqsMessage);
        new Verifications() {{
            containerEventPendingDao.getPendingTransactionsByDate((LocalDate) any, anyString); times = 256;
            logger.info("Find matches for {}-{} - {}", any, anyString, anyInt); times = 0;
        }};
    }

    @Test
    public void noMatch(@Capturing Logger logger) throws Exception {
        ContainerEvent containerEvent = TestUtil.newContainerEvent(CE_IN_ID, false);
        List<ContainerEventPending> pendingList = List.of(new ContainerEventPending(LocalDate.of(2021,1,1), CE_IN_ID, new Date()));

        new Expectations() {{
            containerEventPendingDao.getPendingTransactionsByDate((LocalDate) any, anyString);
            returns(pendingList, Collections.emptyList());
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
            transactionSearchService.bulkMatchTransactions((List<ContainerEvent>)any);
            result = null;
        }};
        pendingSqsProcessor.process(sqsMessage);
        new Verifications() {{
            logger.info("Container Event ID: {} matched", anyString); times = 0;
        }};
    }

    @Test
    public void match(@Capturing Logger logger) throws Exception {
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
        new Expectations() {{
            containerEventPendingDao.getPendingTransactionsByDate((LocalDate) any, anyString);
            returns(pendingList, Collections.emptyList());
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
            transactionSearchService.bulkMatchTransactions((List<ContainerEvent>)any);
            result = null;
            containerEventDao.save((ContainerEvent)any);
            result = containerEvent;
            integrationSubscriptionService.getOutboundSubscriptionsByCompanyId((Set<String>)any);
            result = subscriptions;
            integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat((Set<Subscription>)any);
            result = ipfSubscriptionMap;
            containerEventOutboundDao.createContainerEventOutbound(anyString, (Subscription)any, anyString, (GISOutboundDetails)any);
            result = containerEventOutbound;
            containerEventOutboundDao.save(containerEventOutbound);
            result = containerEventOutbound;
            containerEventOutboundDao.createContainerEventOutbound(anyString,
                    (Subscription) any,
                    anyString,
                    (GISOutboundDetails) any);
            result = containerEventOutbound;
            sqsClient.sendMessage(anyString, anyString);
            result = null;
            eventLogHandler.logEvent((MetaData)any, anyString, anyString, true, (Map<String,String>)any, null);
            result = null;
        }};
        pendingSqsProcessor.process(sqsMessage);
        new Verifications() {{
            containerEventPendingDao.delete(containerEventPending); times = 1;
        }};

    }

    private Message createMessage(String body) {
        Message message = new Message();
        message.setBody(body);
        message.setReceiptHandle("handle");
        message.setMessageId("sqsMsgId");
        return message;
    }

}