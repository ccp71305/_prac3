package com.inttra.mercury.visibility.matcher.processor;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Sets;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventPending;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ActionType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Condition;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Operator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.TargetType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ValueType;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventPendingDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.matcher.config.MatcherProcessorConfig;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.TransactionSearchService;
import jakarta.ws.rs.WebApplicationException;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MatchingProcessorTest {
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
    private FormatService formatService;
    @Mocked
    private ContainerEventPendingDao containerEventPendingDao;
    @Mocked
    EventLogHandler eventLogHandler;

    private SQSConfig sqsConfig;
    private MatcherProcessorConfig config;
    private MatchingProcessor matchingProcessor;
    private ThreadPoolConfig threadPoolConfig;
    private String SNS_MESSAGE_BODY = "{\n" +
            "  \"Type\": \"Notification\",\n" +
            "  \"MessageId\": \"1e210eca-3ac7-5d88-acd4-56442c5efe8d\",\n" +
            "  \"TopicArn\": \"arn:aws:sns:us-east-1:081020446316:inttra_int_sns_pi_statusevents\",\n" +
            "  \"Message\": \"{\\\"eventID\\\":\\\"0b7290b3e21c34d20fd7cd91dde28784\\\",\\\"eventName\\\":\\\"INSERT\\\",\\\"eventVersion\\\":\\\"1.1\\\",\\\"eventSource\\\":\\\"aws:dynamodb\\\",\\\"awsRegion\\\":\\\"us-east-1\\\",\\\"dynamodb\\\":{\\\"approximateCreationDateTime\\\":1611928656000,\\\"keys\\\":{\\\"id\\\":{\\\"s\\\":\\\"a62ead6f-b8f4-4e7f-b4b1-93a173971bcd\\\",\\\"n\\\":null,\\\"b\\\":null,\\\"m\\\":null,\\\"l\\\":null,\\\"null\\\":null,\\\"bool\\\":null,\\\"ss\\\":null,\\\"ns\\\":null,\\\"bs\\\":null}},\\\"newImage\\\":null,\\\"oldImage\\\":null,\\\"sequenceNumber\\\":\\\"2674449100000000005460356065\\\",\\\"sizeBytes\\\":38,\\\"streamViewType\\\":\\\"KEYS_ONLY\\\"},\\\"userIdentity\\\":null,\\\"eventSourceARN\\\":\\\"arn:aws:dynamodb:us-east-1:081020446316:table/inttra_int_container_events/stream/2019-07-17T18:25:50.295\\\"}\",\n" +
            "  \"Timestamp\": \"2021-01-29T13:57:45.666Z\",\n" +
            "  \"SignatureVersion\": \"1\",\n" +
            "  \"Signature\": \"b1NY071IC5grW83EvCXgvmbuhBzSI3qr1FWiHgQ8ls9FvqjTRt1PFnTV8EtFpSSBtZuzurwpPMyYoVwIpktpYEfXCZMyOOahJjZrWrAQzoqZU2qyfy5SQl61DSTFFzkvHkBTH333t6ZhGyqJqR8gPVHxPnoK+ex6zPKna36LxRdw6FZoe+VpZ4ffrwsZFBwOkIRUeYuKuDIBVkPktlvEsWK1CdZa22zEIVY9MBR0Gq64WAh5NvqG4OfWL23RWSXFbxEOqKkOU7bj/wqIr3vX9+NevUWMjxsz3SqpAqvxa1s4eHxKOksBdjCZz4e1FtPLHiYNFRRbNwbcCfO56Mnubw==\",\n" +
            "  \"SigningCertURL\": \"https://sns.us-east-1.amazonaws.com/SimpleNotificationService-010a507c1833636cd94bdb98bd93083a.pem\",\n" +
            "  \"UnsubscribeURL\": \"https://sns.us-east-1.amazonaws.com/?Action=Unsubscribe&SubscriptionArn=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_pi_statusevents:af8ce1f1-e848-4272-a4b6-ce03538b5d13\"\n" +
            "}";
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

        config = new MatcherProcessorConfig();
        config.setEnabled(true);
        config.setInboundSqsConfig(sqsConfig);
        config.setPendingSqsConfig(sqsConfig);
        config.setOutboundSqsConfig(sqsConfig);
        config.setThreadPoolConfig(threadPoolConfig);

        matchingProcessor = new MatchingProcessor(
                sqsClient,
                config,
                transactionSearchService,
                integrationSubscriptionService,
                randomGenerator,
                containerEventDao,
                containerEventOutboundDao,
                formatService,
                eventLogHandler,
                containerEventPendingDao);
    }

    @Test
    public void invalidSnsId() {
        Message message = createMessage(SNS_MESSAGE_BODY.replace("\"id", "\"id_"));
        matchingProcessor.process(message);
        new Verifications() {{
            containerEventDao.getSingleById(anyString);
            maxTimes = 0;
        }};
    }

    @Test
    public void notSnsInsert() {
        Message message = createMessage(SNS_MESSAGE_BODY.replace("INSERT", "REMOVE"));
        matchingProcessor.process(message);
        new Verifications() {{
            containerEventDao.getSingleById(anyString);
            maxTimes = 0;
        }};
    }

    @Test
    public void noDDBRecord() {
        Message message = createMessage(SNS_MESSAGE_BODY);
        new Expectations() {{
            containerEventDao.getSingleById(anyString);
            result = null;
        }};
        matchingProcessor.process(message);
        new Verifications() {{
            transactionSearchService.findMatchingTransactions(withAny(ContainerEvent.builder().build()));
            maxTimes = 0;
        }};
    }

    @Test
    public void sendToPending(@Mocked ProcessingConstants processingConstants) throws Exception {
        ContainerEvent containerEvent = createContainerEvent("1");
        Message message = createMessage(SNS_MESSAGE_BODY);
        ContainerEventPending containerEventPending = ContainerEventPending.builder()
                .createDate(LocalDate.now())
                .inboundContainerEventId("1")
                .build();
        new Expectations() {{
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
            transactionSearchService.findMatchingTransactions((ContainerEvent)any);
            result = false;
            ProcessingConstants.buildContainerEventTokens((ContainerEvent) any);
            result = new HashMap<>();
            containerEventPendingDao.save(anyString);
            result = containerEventPending;
        }};
        matchingProcessor.process(message);
        new Verifications() {{
            containerEventPendingDao.save(anyString);
        }};
    }

    @Test
    public void sendToOutboundWithoutSubscriptions() throws Exception {
        ContainerEvent containerEvent = createContainerEvent("1");
        Message message = createMessage(SNS_MESSAGE_BODY);
        new Expectations() {{
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
            transactionSearchService.findMatchingTransactions((ContainerEvent)any);
            result = true;
            containerEventDao.save((ContainerEvent)any);
            result = containerEvent;
            integrationSubscriptionService.getOutboundSubscriptionsByCompanyId((Set<String>)any);
            result = Collections.emptySet();
        }};
        matchingProcessor.process(message);
        new Verifications() {{
            containerEventOutboundDao.createContainerEventOutbound(
                    anyString
                    , (Subscription)any
                    , anyString
                    , (GISOutboundDetails)any); times = 0;
        }};
    }

    @Test
    public void outboundWithBatchTransactions() throws Exception {
        ContainerEvent containerEvent = createContainerEvent("ce:1");
        List<Condition> conditionList = new ArrayList<>();
        Condition condition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.IN).values(Arrays.asList("EE", "I")).build();
        conditionList.add(condition);
        Subscription subscription = Subscription.builder()
                .conditions(conditionList)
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
        batchSizeAttribute.setValue("10");
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setIntegrationProfileId(1);
        ipf.setIntegrationProfileFormatAttributes(List.of(batchSizeAttribute));
        Map<IntegrationProfileFormat, Subscription> ipfSubscriptionMap = Map.of(
                ipf, subscription
        );
        Message message = createMessage(SNS_MESSAGE_BODY);
        ContainerEventOutbound containerEventOutbound = ContainerEventOutbound.builder()
                .inboundContainerEventId("ce:1")
                .integrationProfileFormatId("1")
                .sequenceNumber("1620073435_ce:1" )
                .build();
        new Expectations() {{
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
            transactionSearchService.findMatchingTransactions((ContainerEvent)any);
            result = true;
            containerEventDao.save((ContainerEvent)any);
            result = containerEvent;
            integrationSubscriptionService.getOutboundSubscriptionsByParticipant(null);
            result = new HashSet<>();
            integrationSubscriptionService.getOutboundSubscriptionsByCompanyId((Set<String>)any);
            result = subscriptions;
            integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat((Set<Subscription>)any);
            result = ipfSubscriptionMap;
            containerEventOutboundDao.createContainerEventOutbound(anyString,
                    (Subscription) any,
                    anyString,
                    (GISOutboundDetails) any);
            result = containerEventOutbound;
        }};
        matchingProcessor.process(message);
        new Verifications() {{
            sqsClient.sendMessage(anyString, anyString);
        }};
    }

    @Test
    public void outboundWithSingleTransaction() {
        ContainerEvent containerEvent = createContainerEvent("1");
        List<Condition> conditionList = new ArrayList<>();
        Condition condition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.IN).values(Arrays.asList("EE", "I")).build();
        conditionList.add(condition);
        Subscription subscription = Subscription.builder()
                .conditions(conditionList)
                .activeFlag(true)
                .actions(List.of(
                        Action.builder()
                                .actionType(ActionType.EDI)
                                .refId("1")
                                .build()
                ))
                .hashKey("sub-1")
                .build();
        Set<Subscription> subscriptions = Sets.newHashSet(subscription);
        IntegrationProfileFormatAttribute batchSizeAttribute = new IntegrationProfileFormatAttribute();
        batchSizeAttribute.setCode(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name());
        batchSizeAttribute.setValue("1");
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setIntegrationProfileId(1);
        ipf.setIntegrationProfileFormatAttributes(List.of(batchSizeAttribute));
        Map<IntegrationProfileFormat, Subscription> ipfSubscriptionMap = Map.of(
                ipf, subscription
        );
        Message message = createMessage(SNS_MESSAGE_BODY);
        ContainerEventOutbound containerEventOutbound = ContainerEventOutbound.builder()
                .inboundContainerEventId("1")
                .integrationProfileFormatId("1")
                .sequenceNumber("1620073435")
                .build();
        new Expectations() {{
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
            transactionSearchService.findMatchingTransactions((ContainerEvent)any);
            result = true;
            containerEventDao.save((ContainerEvent)any);
            result = containerEvent;
            integrationSubscriptionService.getOutboundSubscriptionsByParticipant(null);
            result = new HashSet<>();
            integrationSubscriptionService.getOutboundSubscriptionsByCompanyId((Set<String>)any);
            result = subscriptions;
            integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat((Set<Subscription>)any);
            result = ipfSubscriptionMap;
            containerEventOutboundDao.createContainerEventOutbound(anyString,
                    (Subscription) any,
                    anyString,
                    (GISOutboundDetails) any);
            result = containerEventOutbound;
        }};
        matchingProcessor.process(message);
        new Verifications() {{
            sqsClient.sendMessage(config.getOutboundSqsConfig().getUrl(), anyString);
        }};
    }

    @Test
    public void outboundWithSingleTransactionWithSubscriptionsWithoutConditions() throws Exception {
        ContainerEvent containerEvent = JsonSupport.fromJson(TestUtil.loadResource("Container_Event_1.json"), ContainerEvent.class);
        Set<Subscription> subscriptions = JsonSupport.fromJsonArrayString(TestUtil.loadResource("subscriptions.json"), new TypeReference<Set<Subscription>>() {
        });
        IntegrationProfileFormatAttribute batchSizeAttribute = new IntegrationProfileFormatAttribute();
        batchSizeAttribute.setCode(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name());
        batchSizeAttribute.setValue("1");
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setIntegrationProfileId(1);
        ipf.setIntegrationProfileFormatAttributes(List.of(batchSizeAttribute));
        Map<IntegrationProfileFormat, Subscription> ipfSubscriptionMap = Map.of(
                ipf, subscriptions.stream().findFirst().get()
        );
        Message message = createMessage(SNS_MESSAGE_BODY);
        ContainerEventOutbound containerEventOutbound = ContainerEventOutbound.builder()
                .inboundContainerEventId("1")
                .integrationProfileFormatId("1")
                .sequenceNumber("1620073435")
                .build();
        new Expectations() {{
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
            transactionSearchService.findMatchingTransactions((ContainerEvent) any);
            result = true;
            containerEventDao.save((ContainerEvent) any);
            result = containerEvent;
            integrationSubscriptionService.getOutboundSubscriptionsByParticipant((Set<NetworkParticipant>) any);
            result = new HashSet<>();
            integrationSubscriptionService.getOutboundSubscriptionsByCompanyId((Set<String>) any);
            result = subscriptions;
            integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat((Set<Subscription>) any);
            result = ipfSubscriptionMap;
            containerEventOutboundDao.createContainerEventOutbound(anyString,
                    (Subscription) any,
                    anyString,
                    (GISOutboundDetails) any);
            result = containerEventOutbound;
        }};
        matchingProcessor.process(message);
        new Verifications() {{
            sqsClient.sendMessage(config.getOutboundSqsConfig().getUrl(), anyString);
        }};
    }

    @Test(expected = ProcessingException.class)
    public void createOutboundRuntimeException(@Capturing Logger logger) throws Exception {
        ContainerEvent containerEvent = createContainerEvent("1");
        List<Condition> conditionList = new ArrayList<>();
        Condition condition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.IN).values(Arrays.asList("EE", "I")).build();
        conditionList.add(condition);
        Subscription subscription = Subscription.builder()
                .conditions(conditionList)
                .activeFlag(true)
                .actions(List.of(
                        Action.builder()
                                .actionType(ActionType.EDI)
                                .refId("1")
                                .build()
                ))
                .hashKey("sub-1")
                .build();
        Set<Subscription> subscriptions = Sets.newHashSet(subscription);
        IntegrationProfileFormatAttribute batchSizeAttribute = new IntegrationProfileFormatAttribute();
        batchSizeAttribute.setCode(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name());
        batchSizeAttribute.setValue("1");
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setIntegrationProfileId(1);
        ipf.setIntegrationProfileFormatAttributes(List.of(batchSizeAttribute));
        Map<IntegrationProfileFormat, Subscription> ipfSubscriptionMap = Map.of(
                ipf, subscription
        );
        Message message = createMessage(SNS_MESSAGE_BODY);
        ContainerEventOutbound containerEventOutbound = ContainerEventOutbound.builder()
                .inboundContainerEventId("1")
                .integrationProfileFormatId("1")
                .sequenceNumber("1620073435")
                .build();
        new Expectations() {{
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
            transactionSearchService.findMatchingTransactions((ContainerEvent)any);
            result = true;
            containerEventDao.save((ContainerEvent)any);
            result = containerEvent;
            integrationSubscriptionService.getOutboundSubscriptionsByParticipant(null);
            result = new HashSet<>();
            integrationSubscriptionService.getOutboundSubscriptionsByCompanyId((Set<String>)any);
            result = subscriptions;
            integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat((Set<Subscription>)any);
            result = ipfSubscriptionMap;
            formatService.getFormat(anyString);
            result = new RuntimeException("mocked error");
        }};
        matchingProcessor.process(message);
        new Verifications() {{
            sqsClient.sendMessage(config.getOutboundSqsConfig().getUrl(), anyString); times = 0;
            logger.error("{} - Failed Matching Processor", anyString, (RuntimeException)any);
        }};
    }

    @Test(expected = ProcessingException.class)
    public void createOutboundWeApplicationException(@Capturing Logger logger) {
        ContainerEvent containerEvent = createContainerEvent("1");
        List<Condition> conditionList = new ArrayList<>();
        Condition condition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.IN).values(Arrays.asList("EE", "I")).build();
        conditionList.add(condition);
        Subscription subscription = Subscription.builder()
                .conditions(conditionList)
                .activeFlag(true)
                .actions(List.of(
                        Action.builder()
                                .actionType(ActionType.EDI)
                                .refId("1")
                                .build()
                ))
                .hashKey("sub-1")
                .build();
        Set<Subscription> subscriptions = Sets.newHashSet(subscription);
        IntegrationProfileFormatAttribute batchSizeAttribute = new IntegrationProfileFormatAttribute();
        batchSizeAttribute.setCode(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name());
        batchSizeAttribute.setValue("1");
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setIntegrationProfileId(1);
        ipf.setIntegrationProfileFormatAttributes(List.of(batchSizeAttribute));
        Map<IntegrationProfileFormat, Subscription> ipfSubscriptionMap = Map.of(
                ipf, subscription
        );
        Message message = createMessage(SNS_MESSAGE_BODY);
        ContainerEventOutbound containerEventOutbound = ContainerEventOutbound.builder()
                .inboundContainerEventId("1")
                .integrationProfileFormatId("1")
                .sequenceNumber("1620073435")
                .build();
        new Expectations() {{
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
            transactionSearchService.findMatchingTransactions((ContainerEvent)any);
            result = true;
            containerEventDao.save((ContainerEvent)any);
            result = containerEvent;
            integrationSubscriptionService.getOutboundSubscriptionsByParticipant(null);
            result = new HashSet<>();
            integrationSubscriptionService.getOutboundSubscriptionsByCompanyId((Set<String>)any);
            result = subscriptions;
            integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat((Set<Subscription>)any);
            result = ipfSubscriptionMap;
            formatService.getFormat(anyString);
            result = new WebApplicationException("mocked error");
        }};
        matchingProcessor.process(message);
        new Verifications() {{
            sqsClient.sendMessage(config.getOutboundSqsConfig().getUrl(), anyString); times = 0;
            logger.error("{} - Failed Matching Processor", anyString, any);
        }};
    }


    @Test(expected = ProcessingException.class)
    public void createOutboundUnknownException(@Capturing Logger logger) {
        ContainerEvent containerEvent = createContainerEvent("1");
        List<Condition> conditionList = new ArrayList<>();
        Condition condition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.IN).values(Arrays.asList("EE", "I")).build();
        conditionList.add(condition);
        Subscription subscription = Subscription.builder()
                .conditions(conditionList)
                .activeFlag(true)
                .actions(List.of(
                        Action.builder()
                                .actionType(ActionType.EDI)
                                .refId("1")
                                .build()
                ))
                .hashKey("sub-1")
                .build();
        Set<Subscription> subscriptions = Sets.newHashSet(subscription);
        IntegrationProfileFormatAttribute batchSizeAttribute = new IntegrationProfileFormatAttribute();
        batchSizeAttribute.setCode(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name());
        batchSizeAttribute.setValue("1");
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setIntegrationProfileId(1);
        ipf.setIntegrationProfileFormatAttributes(List.of(batchSizeAttribute));
        Map<IntegrationProfileFormat, Subscription> ipfSubscriptionMap = Map.of(
                ipf, subscription
        );
        Message message = createMessage(SNS_MESSAGE_BODY);
        ContainerEventOutbound containerEventOutbound = ContainerEventOutbound.builder()
                .inboundContainerEventId("1")
                .integrationProfileFormatId("1")
                .sequenceNumber("1620073435")
                .build();
        new Expectations() {{
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
            transactionSearchService.findMatchingTransactions((ContainerEvent)any);
            result = true;
            containerEventDao.save((ContainerEvent)any);
            result = containerEvent;
            integrationSubscriptionService.getOutboundSubscriptionsByParticipant(null);
            result = new HashSet<>();
            integrationSubscriptionService.getOutboundSubscriptionsByCompanyId((Set<String>)any);
            result = subscriptions;
            integrationSubscriptionService.getSubscriptionsPerIntegrationProfileFormat((Set<Subscription>)any);
            result = ipfSubscriptionMap;
            formatService.getFormat(anyString);
            result = new Exception("mocked error");
        }};
        matchingProcessor.process(message);
        new Verifications() {{
            sqsClient.sendMessage(config.getOutboundSqsConfig().getUrl(), anyString); times = 0;
            logger.error("{} - Failed Matching Processor", anyString, any);
        }};
    }

    @Test
    public void ignoreGPSEvent() {
        ContainerEvent containerEvent = createContainerEvent("1");
        StatusEventCode statusEventCode = new StatusEventCode();
        statusEventCode.setEventCode(ProcessingConstants.GPS_EVENT_CODE);
        containerEvent.getEnrichedProperties().setStatusEventCode(statusEventCode);

        Message message = createMessage(SNS_MESSAGE_BODY);
        new Expectations() {{
            containerEventDao.getSingleById(anyString);
            result = containerEvent;
        }};
        matchingProcessor.process(message);
        new Verifications() {{
            transactionSearchService.findMatchingTransactions(containerEvent);
            maxTimes = 0;
        }};
    }

    @Test
    public void testFilterSubscriptions() {
        Map<String,String> readOnlyConfigs = new HashMap<>();
        readOnlyConfigs.put(MatchingProcessor.PREMIUM_VISIBILITY,"True");
        Subscription subscription1 = Subscription.builder().hashKey("1").activeFlag(true).readOnlyConfigurations(readOnlyConfigs).build();
        Subscription subscription2 = Subscription.builder().hashKey("2").activeFlag(true).readOnlyConfigurations(null).build();
        Subscription subscription3 = Subscription.builder().hashKey("3").activeFlag(true).readOnlyConfigurations(null).build();
        Set<Subscription> subscriptions = new HashSet<>();
        subscriptions.add(subscription1);
        subscriptions.add(subscription2);
        subscriptions.add(subscription3);

        ContainerEvent containerEvent = createContainerEvent("ce:1");
        containerEvent.getContainerEventSubmission().setPremiumEvent(true);
        subscriptions = matchingProcessor.filterSubscriptionsForPremiumVisibility(containerEvent, subscriptions);
        Assertions.assertThat(subscriptions.size()).isNotNull().isNotZero().isEqualTo(1);
        Assertions.assertThat(subscriptions).allMatch(subscription -> "true".equalsIgnoreCase(subscription.getReadOnlyConfigurations().get(MatchingProcessor.PREMIUM_VISIBILITY)));

        subscriptions = new HashSet<>();
        subscriptions.add(subscription1);
        subscriptions.add(subscription2);
        subscriptions.add(subscription3);
        containerEvent.getContainerEventSubmission().setPremiumEvent(false);
        subscriptions =  matchingProcessor.filterSubscriptionsForPremiumVisibility(containerEvent, subscriptions);
        Assertions.assertThat(subscriptions.size()).isNotNull().isNotZero().isEqualTo(2);
        Assertions.assertThat(subscriptions).allMatch(subscription -> null == subscription.getReadOnlyConfigurations());

    }

    private Message createMessage(String body) {
        Message message = new Message();
        message.setBody(body);
        message.setReceiptHandle("handle");
        message.setMessageId("sqsMsgId");
        return message;
    }

    private ContainerEvent createContainerEvent(String id) {
        ContainerEvent containerEvent = new ContainerEvent();

        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setReferences(Collections.emptySet());
        containerEventSubmission.setEventTypeCode("status");
        containerEventSubmission.setEventLocation(Location.builder().identifierValue("USNYC").build());
        containerEventSubmission.setEventDateTime(Date.builder().dateValue("20210101").build());
        containerEvent.setContainerEventSubmission(containerEventSubmission);

        ContainerEventEnrichedProperties containerEventEnrichedProperties = new ContainerEventEnrichedProperties();
        Set<String> ids = new HashSet<>();
        ids.add("100");
        containerEventEnrichedProperties.setRecipientCompanyIds(ids);
        containerEventEnrichedProperties.setStatusEventCode(StatusEventCode.builder().eventCode("AE").build());
        containerEvent.setEnrichedProperties(containerEventEnrichedProperties);

        containerEvent.setHashKey(id);
        return containerEvent;
    }
}