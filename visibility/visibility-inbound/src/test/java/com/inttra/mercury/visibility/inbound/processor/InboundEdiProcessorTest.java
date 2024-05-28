package com.inttra.mercury.visibility.inbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ActionType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Customization;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.InboundProcessorConfig;
import com.inttra.mercury.visibility.inbound.processor.customTransformer.InboundTransformer;
import com.inttra.mercury.visibility.inbound.processor.customTransformer.InboundTransformerFactory;
import com.inttra.mercury.visibility.inbound.processor.mapper.EdiMapper;
import com.inttra.mercury.visibility.inbound.processor.mapper.EdiMapperUtil;
import com.inttra.mercury.visibility.inbound.processor.mapper.InboundMapperFactory;
import com.inttra.mercury.visibility.inbound.processor.model.DataSourceType;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.service.ContainerEventService;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertTrue;

public class InboundEdiProcessorTest {

    @Mocked
    private SQSClient sqsClient;

    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    @Mocked
    private InboundMapperFactory factory;

    @Mocked
    private EdiMapper edifactMapper;

    @Mocked
    private ContainerEventService containerEventService;

    @Mocked
    private EventLogHandler eventLogger;

    @Mocked
    private RandomGenerator randomGenerator = new RandomGenerator();

    @Mocked
    private Clock clock = Clock.systemUTC();

    @Mocked
    private InboundTransformerFactory inboundTransformerFactory;

    @Mocked
    private SubscriptionService subscriptionService;

    private InboundTransformer commentUpdate = new InboundTransformer() {
        @Override
        public EdiContainerEvent customize(EdiContainerEvent ediContainerEvent) {
            ediContainerEvent.setComment("comment-1");
            return ediContainerEvent;
        }
    };

    SQSConfig sqsConfig;
    ThreadPoolConfig threadPoolConfig;
    InboundProcessorConfig config;
    InboundEdiProcessor inboundEdiProcessor;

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

        config = new InboundProcessorConfig();
        config.setEnabled(true);
        config.setInboundSqsConfig(sqsConfig);
        config.setThreadPoolConfig(threadPoolConfig);

        inboundEdiProcessor = new InboundEdiProcessor(
                sqsClient,
                config,
                s3WorkspaceService,
                factory,
                containerEventService,
                eventLogger,
                inboundTransformerFactory,
                subscriptionService);
    }

    @Test
    public void validTest() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        List<Subscription> subscriptions = createSubscriptions();

        EdiContainerEvent ediContainerEvent = EdiMapperUtil.createInboundContainerEvent();
        String ediContainerEventJson = JsonSupport.toJsonString(ediContainerEvent);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac("SCAC");
        containerEventSubmission.setReferences(Collections.emptySet());
        containerEventSubmission.setEventLocation(Location.builder().identifierValue("USNYC").build());
        containerEventSubmission.setEventTypeCode("A");
        containerEventSubmission.setEventDateTime(Date.builder().dateValue("20200101").build());
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey("hash-key-id");
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        new Expectations() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
            result = ediContainerEventJson;

            subscriptionService.getSubscriptionsByEdiId("104");
            result = subscriptions;

            inboundTransformerFactory.getTransformer("transformer");
            result = commentUpdate;

            factory.getMapper((DataSourceType) any);
            result = edifactMapper;

            edifactMapper.map((EdiContainerEvent) any);
            result = containerEventSubmission;

            containerEventService.validateAndPersist((ContainerEventSubmission) any, metaData);
            result = containerEvent;
        }};

        inboundEdiProcessor.process(sqsMessage);

        new Verifications() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName()); times = 1;
            factory.getMapper((DataSourceType) any); times = 1;
            edifactMapper.map((EdiContainerEvent) any); times = 1;
            eventLogger.logEvent((MetaData)any, anyString, anyString, anyBoolean, (Map<String, String>)any, null); times = 1;
        }};
    }

    @Test(expected = ProcessingException.class)
    public void failedS3Read() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        new Expectations() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
            result = new IOException("Mocked error");
        }};
        inboundEdiProcessor.process(sqsMessage);
    }

    @Test
    public void noSubscriptions() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        List<Subscription> subscriptions = Collections.emptyList();

        EdiContainerEvent ediContainerEvent = EdiMapperUtil.createInboundContainerEvent();
        String ediContainerEventJson = JsonSupport.toJsonString(ediContainerEvent);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac("SCAC");
        containerEventSubmission.setReferences(Collections.emptySet());
        containerEventSubmission.setEventLocation(Location.builder().identifierValue("USNYC").build());
        containerEventSubmission.setEventTypeCode("A");
        containerEventSubmission.setEventDateTime(Date.builder().dateValue("20200101").build());
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey("hash-key-id");
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        new Expectations() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
            result = ediContainerEventJson;

            subscriptionService.getSubscriptionsByEdiId("104");
            result = subscriptions;

            factory.getMapper((DataSourceType) any);
            result = edifactMapper;

            edifactMapper.map((EdiContainerEvent) any);
            result = containerEventSubmission;

            containerEventService.validateAndPersist((ContainerEventSubmission) any, metaData);
            result = containerEvent;
        }};

        inboundEdiProcessor.process(sqsMessage);

        new Verifications() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName()); times = 1;
            factory.getMapper((DataSourceType) any); times = 1;
            edifactMapper.map((EdiContainerEvent) any); times = 1;
            inboundTransformerFactory.getTransformer(anyString); times = 0;
        }};
    }

    @Test(expected = ProcessingException.class)
    public void invalidMapper() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        EdiContainerEvent ediContainerEvent = EdiMapperUtil.createInboundContainerEvent();
        String ediContainerEventJson = JsonSupport.toJsonString(ediContainerEvent);

        new Expectations() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
            result = ediContainerEventJson;

            subscriptionService.getSubscriptionsByEdiId("104");
            result = Collections.emptyList();

            factory.getMapper((DataSourceType) any);
            result = null;
        }};

        inboundEdiProcessor.process(sqsMessage);
    }

    @Test(expected = ProcessingException.class)
    public void failedConversionToCanonical() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        EdiContainerEvent ediContainerEvent = EdiMapperUtil.createInboundContainerEvent();
        String ediContainerEventJson = JsonSupport.toJsonString(ediContainerEvent);

        new Expectations() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
            result = ediContainerEventJson;

            factory.getMapper((DataSourceType) any);
            result = edifactMapper;

            edifactMapper.map((EdiContainerEvent) any);
            result = Optional.empty();
        }};

        inboundEdiProcessor.process(sqsMessage);
    }

    @Test
    public void validationError() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        List<Subscription> subscriptions = createSubscriptions();

        EdiContainerEvent ediContainerEvent = EdiMapperUtil.createInboundContainerEvent();
        String ediContainerEventJson = JsonSupport.toJsonString(ediContainerEvent);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setCarrierScac("SCAC");
        containerEventSubmission.setReferences(Collections.emptySet());
        containerEventSubmission.setEventLocation(Location.builder().identifierValue("USNYC").build());
        containerEventSubmission.setEventTypeCode("A");
        containerEventSubmission.setEventDateTime(Date.builder().dateValue("20200101").build());
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey("hash-key-id");
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        new Expectations() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
            result = ediContainerEventJson;

            subscriptionService.getSubscriptionsByEdiId("104");
            result = subscriptions;

            inboundTransformerFactory.getTransformer("transformer");
            result = commentUpdate;

            factory.getMapper((DataSourceType) any);
            result = edifactMapper;

            edifactMapper.map((EdiContainerEvent) any);
            result = containerEventSubmission;

            containerEventService.validateAndPersist((ContainerEventSubmission) any, metaData);
            result = new WebApplicationException("business failure");
        }};

        try {
            inboundEdiProcessor.process(sqsMessage);
        } catch (Exception e) {
            assertTrue(sqsMessage.getAttributes().containsKey(SqsMessageHandler.DO_NO_SEND_TO_DLQ_KEY));
        }

    }

    private Message getSqsMessage(MetaData metaData) {
        Message message = new Message();
        message.setBody(JsonSupport.toJsonString(metaData));
        message.setMessageId("id");
        return message;
    }

    private MetaData getDefaultMetaData() {
        LocalDateTime localDateTime = LocalDateTime.of(2021, 1, 1, 0, 0, 0, 0);
        MetaData metaData = new MetaData.Builder(
                "workflowId",
                "parentWorkflowId",
                "rootWorkflowId",
                "bucket",
                "fileName",
                "component",
                localDateTime).build();
        metaData.getProjections().put(ProcessingConstants.EDI_ID, "104");
        metaData.getProjections().put(ProcessingConstants.INTEGRATION_PROFILE_FORMAT_ID, "104");
        return metaData;
    }

    private List<Subscription> createSubscriptions() {
        Subscription subscription = Subscription.builder()
                .actions(List.of(Action.builder().actionType(ActionType.EDI).refId("104").build()))
                .ediId("104")
                .customizations(List.of(Customization.builder().name("transformer").enabled(true).build()))
                .activeFlag(true)
                .build();
        return List.of(subscription);
    }
}