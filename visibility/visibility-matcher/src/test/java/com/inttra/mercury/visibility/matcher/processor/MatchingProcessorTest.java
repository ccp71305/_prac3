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
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MatchingProcessorTest {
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
    EventLogHandler eventLogHandler;
    @Mock
    ProcessingConstants processingConstants;
    @Mock
    IntegrationProfileFormatService integrationProfileFormatService;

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
                containerEventPendingDao,
                integrationProfileFormatService);
    }

    @Test
    public void invalidSnsId() {
        Message message = createMessage(SNS_MESSAGE_BODY.replace("\"id", "\"id_"));
        matchingProcessor.process(message);
        verify(containerEventDao, never()).getSingleById(anyString());
    }

    @Test
    public void notSnsInsert() {
        Message message = createMessage(SNS_MESSAGE_BODY.replace("INSERT", "REMOVE"));
        matchingProcessor.process(message);
        verify(containerEventDao, never()).getSingleById(anyString());
    }

    @Test
    public void noDDBRecord() {
        Message message = createMessage(SNS_MESSAGE_BODY);
        when(containerEventDao.getSingleById(anyString())).thenReturn(null);
        matchingProcessor.process(message);
        verify(transactionSearchService, never()).findMatchingTransactions(any());
    }

    @Test
    public void sendToPending() {
        ContainerEvent containerEvent = createContainerEvent("1");
        Message message = createMessage(SNS_MESSAGE_BODY);
        ContainerEventPending containerEventPending = ContainerEventPending.builder()
                .createDate(LocalDate.now())
                .inboundContainerEventId("1")
                .build();
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        doReturn(false).when(transactionSearchService).findMatchingTransactions(any());
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        doReturn(containerEventPending).when(containerEventPendingDao).save(anyString());
        matchingProcessor.process(message);
        verify(containerEventPendingDao).save(anyString());
    }

    @Test
    public void sendToOutboundWithoutSubscriptions() {
        ContainerEvent containerEvent = createContainerEvent("1");
        Message message = createMessage(SNS_MESSAGE_BODY);
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        doReturn(true).when(transactionSearchService).findMatchingTransactions(any());;
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        when(integrationSubscriptionService.getOutboundSubscriptionsByCompanyId(any())).thenReturn(Collections.emptySet());
        matchingProcessor.process(message);
        verify(containerEventOutboundDao, never()).createContainerEventOutbound(anyString(), any(), anyString(), any());
    }

    @Test
    public void outboundWithBatchTransactions() {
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
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        doReturn(true).when(transactionSearchService).findMatchingTransactions(any());;
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        doReturn(new HashSet<>()).when(integrationSubscriptionService).getOutboundSubscriptionsByParticipant(null);
        doReturn(subscriptions).when(integrationSubscriptionService).getOutboundSubscriptionsByCompanyId(any());
        doReturn(ipfSubscriptionMap).when(integrationSubscriptionService).getSubscriptionsPerIntegrationProfileFormat(any());
        doReturn(containerEventOutbound).when(containerEventOutboundDao).createContainerEventOutbound(anyString(), any(), anyString(), any());
        doReturn(new Format()).when(formatService).getFormat(anyString());
        matchingProcessor.process(message);
        verify(sqsClient, times(1)).sendMessage(anyString(), anyString());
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
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        doReturn(true).when(transactionSearchService).findMatchingTransactions(any());;
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        doReturn(new HashSet<>()).when(integrationSubscriptionService).getOutboundSubscriptionsByParticipant(null);
        doReturn(subscriptions).when(integrationSubscriptionService).getOutboundSubscriptionsByCompanyId(any());
        doReturn(ipfSubscriptionMap).when(integrationSubscriptionService).getSubscriptionsPerIntegrationProfileFormat(any());
        doReturn(containerEventOutbound).when(containerEventOutboundDao).createContainerEventOutbound(anyString(), any(), anyString(), any());
        doReturn(new Format()).when(formatService).getFormat(anyString());
        matchingProcessor.process(message);
        verify(sqsClient, times(1)).sendMessage(anyString(), anyString());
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
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        doReturn(true).when(transactionSearchService).findMatchingTransactions(any());
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        doReturn(new HashSet<>()).when(integrationSubscriptionService).getOutboundSubscriptionsByParticipant(any());
        doReturn(subscriptions).when(integrationSubscriptionService).getOutboundSubscriptionsByCompanyId(any());
        doReturn(ipfSubscriptionMap).when(integrationSubscriptionService).getSubscriptionsPerIntegrationProfileFormat(any());
        doReturn(containerEventOutbound).when(containerEventOutboundDao).createContainerEventOutbound(anyString(), any(), anyString(), any());
        doReturn(new Format()).when(formatService).getFormat(anyString());
        matchingProcessor.process(message);
        verify(sqsClient).sendMessage(eq(config.getOutboundSqsConfig().getUrl()), anyString());
    }

    @Test
    public void createOutboundRuntimeException() throws Exception {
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
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        doReturn(true).when(transactionSearchService).findMatchingTransactions(any());;
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        doReturn(new HashSet<>()).when(integrationSubscriptionService).getOutboundSubscriptionsByParticipant(null);
        doReturn(subscriptions).when(integrationSubscriptionService).getOutboundSubscriptionsByCompanyId(any());
        doReturn(ipfSubscriptionMap).when(integrationSubscriptionService).getSubscriptionsPerIntegrationProfileFormat(any());
        when(formatService.getFormat(anyString())).thenThrow(new RuntimeException("mocked error"));
        assertThrows(ProcessingException.class, ()-> matchingProcessor.process(message));
        verify(sqsClient, never()).sendMessage(eq(config.getOutboundSqsConfig().getUrl()), anyString());
    }

    @Test
    public void createOutboundWeApplicationException() {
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
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        doReturn(true).when(transactionSearchService).findMatchingTransactions(any());;
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        doReturn(new HashSet<>()).when(integrationSubscriptionService).getOutboundSubscriptionsByParticipant(null);
        doReturn(subscriptions).when(integrationSubscriptionService).getOutboundSubscriptionsByCompanyId(any());
        doReturn(ipfSubscriptionMap).when(integrationSubscriptionService).getSubscriptionsPerIntegrationProfileFormat(any());
        when(formatService.getFormat(anyString())).thenThrow(new WebApplicationException("mocked error"));
        assertThrows(ProcessingException.class, ()-> matchingProcessor.process(message));
        verify(sqsClient, never()).sendMessage(eq(config.getOutboundSqsConfig().getUrl()), anyString());
    }


    @Test
    public void createOutboundUnknownException() {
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
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        doReturn(true).when(transactionSearchService).findMatchingTransactions(any());;
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        doReturn(new HashSet<>()).when(integrationSubscriptionService).getOutboundSubscriptionsByParticipant(null);
        doReturn(subscriptions).when(integrationSubscriptionService).getOutboundSubscriptionsByCompanyId(any());
        doReturn(ipfSubscriptionMap).when(integrationSubscriptionService).getSubscriptionsPerIntegrationProfileFormat(any());
        doThrow(new RuntimeException("mocked error")).when(formatService).getFormat(anyString());
        assertThrows(ProcessingException.class, ()-> matchingProcessor.process(message));
        verify(sqsClient, never()).sendMessage(eq(config.getOutboundSqsConfig().getUrl()), anyString());
    }

    @Test
    public void ignoreGPSEvent() {
        ContainerEvent containerEvent = createContainerEvent("1");
        StatusEventCode statusEventCode = new StatusEventCode();
        statusEventCode.setEventCode(ProcessingConstants.GPS_EVENT_CODE);
        containerEvent.getEnrichedProperties().setStatusEventCode(statusEventCode);

        Message message = createMessage(SNS_MESSAGE_BODY);
        doReturn(containerEvent).when(containerEventDao).getSingleById(anyString());
        matchingProcessor.process(message);
        verify(transactionSearchService, never()).findMatchingTransactions(any());
    }

    @Test
    public void testFilterSubscriptionsForPremiumShippeoVisibility() {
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
        containerEvent.getContainerEventSubmission().setProvider("Shippeo");
        subscriptions = matchingProcessor.filterSubscriptionsForPremiumVisibilityPrograms(containerEvent, subscriptions);
        assertThat(subscriptions.size()).isNotNull().isNotZero().isEqualTo(1);
        assertThat(subscriptions).allMatch(subscription -> "true".equalsIgnoreCase(subscription.getReadOnlyConfigurations().get(MatchingProcessor.PREMIUM_VISIBILITY)));

        subscriptions = new HashSet<>();
        subscriptions.add(subscription1);
        subscriptions.add(subscription2);
        subscriptions.add(subscription3);
        containerEvent.getContainerEventSubmission().setPremiumEvent(false);
        subscriptions =  matchingProcessor.filterSubscriptionsForPremiumVisibilityPrograms(containerEvent, subscriptions);
        assertThat(subscriptions.size()).isNotNull().isNotZero().isEqualTo(2);
        assertThat(subscriptions).allMatch(subscription -> null == subscription.getReadOnlyConfigurations());

    }

    @Test
    public void testFilterSubscriptionsForPremiumCargoVisibility() {
        Map<String,String> readOnlyConfigs = new HashMap<>();
        readOnlyConfigs.put(MatchingProcessor.CARGO_VISIBILITY,"True");
        Subscription subscription1 = Subscription.builder().hashKey("1").activeFlag(true).readOnlyConfigurations(readOnlyConfigs).build();
        Subscription subscription2 = Subscription.builder().hashKey("2").activeFlag(true).readOnlyConfigurations(null).build();
        Subscription subscription3 = Subscription.builder().hashKey("3").activeFlag(true).readOnlyConfigurations(null).build();
        Set<Subscription> subscriptions = new HashSet<>();
        subscriptions.add(subscription1);
        subscriptions.add(subscription2);
        subscriptions.add(subscription3);

        ContainerEvent containerEvent = createContainerEvent("ce:1");
        containerEvent.getContainerEventSubmission().setPremiumEvent(true);
        containerEvent.getContainerEventSubmission().setProvider("CargoWise");
        subscriptions = matchingProcessor.filterSubscriptionsForPremiumVisibilityPrograms(containerEvent, subscriptions);
        assertThat(subscriptions.size()).isNotNull().isNotZero().isEqualTo(1);
        assertThat(subscriptions).allMatch(subscription -> "true".equalsIgnoreCase(subscription.getReadOnlyConfigurations().get(MatchingProcessor.CARGO_VISIBILITY)));

        subscriptions = new HashSet<>();
        subscriptions.add(subscription1);
        subscriptions.add(subscription2);
        subscriptions.add(subscription3);
        containerEvent.getContainerEventSubmission().setPremiumEvent(false);
        subscriptions =  matchingProcessor.filterSubscriptionsForPremiumVisibilityPrograms(containerEvent, subscriptions);
        assertThat(subscriptions.size()).isNotNull().isNotZero().isEqualTo(2);
        assertThat(subscriptions).allMatch(subscription -> null == subscription.getReadOnlyConfigurations());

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