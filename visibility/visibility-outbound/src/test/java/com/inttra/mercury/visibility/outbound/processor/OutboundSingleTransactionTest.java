package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutboundMetaData;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ContainerEventPreferences;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.outbound.TestUtil;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.config.SqsProcessConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.OutboundGenerator;
import com.inttra.mercury.visibility.outbound.processor.gis.GISTransaction;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile;
import static com.inttra.mercury.visibility.outbound.TestUtil.scac;

public class OutboundSingleTransactionTest {
    @Mocked
    private SQSClient sqsClient;
    @Mocked
    private SqsMessageHandler sqsMessageHandler;
    @Mocked
    private ContainerEventOutboundDao containerEventOutboundDao;
    @Mocked
    private ContainerEventDao containerEventDao;
    @Mocked
    private ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    @Mocked
    private IntegrationProfileFormatService integrationProfileFormatService;
    @Mocked
    private EventLogHandler eventLogHandler;
    @Mocked
    private GISTransaction gisTransaction;
    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    private OutboundGenerator outboundGenerator;


    private OutboundProcessorConfig config;
    private OutboundSingleTransactionProcessor outboundSingleTransactionProcessor;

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

        config = new OutboundProcessorConfig();
        config.setEnabled(true);
        config.setOutboundS3BucketGIS("s3");
        config.setOutboundS3path("path");
        config.setMultiTransactionSqsProcessConfig(new SqsProcessConfig(threadPoolConfig, sqsConfig));
        config.setSingleTransactionSqsProcessConfig(new SqsProcessConfig(threadPoolConfig, sqsConfig));

        outboundGenerator = new OutboundGenerator(containerEventOutboundDao, containerEventDao, gisTransaction,
                s3WorkspaceService, config, eventLogHandler, new RandomGenerator(), null, null, null);

        outboundSingleTransactionProcessor = new OutboundSingleTransactionProcessor(
                sqsClient,
                config,
                outboundGenerator,
                containerEventOutboundDao,
                containerEventDao,
                containerEventOutboundThresholdDao,
                integrationProfileFormatService,
                eventLogHandler);
    }

    private ContainerEventOutbound createOutbound() {
        ContainerEventOutbound containerEventOutbound = new ContainerEventOutbound();
        containerEventOutbound.setInboundContainerEventId("123");
        containerEventOutbound.setIntegrationProfileFormatId("1");
        containerEventOutbound.setSequenceNumber("1111_ce:id-aaa");
        containerEventOutbound.setExpiresOn(new Date(LocalDate.of(2022,1,1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()));
        containerEventOutbound.setSubscription(new Subscription());
        containerEventOutbound.setGisOutboundDetails(new GISOutboundDetails());
        return containerEventOutbound;
    }

    private MetaData createMetaData(ContainerEventOutbound containerEventOutbound) {
        Map<String,String> projections = new HashMap<>();
        projections.put(ProcessingConstants.CONTAINER_EVENT_OUTBOUND_OBJECT, JsonSupport.toJsonString(containerEventOutbound));
        return new MetaData.Builder(
                "1",
                "1",
                "1",
                null,
                null,
                "visibility-matcher",
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
    }

    private Message createMessage(ContainerEventOutbound containerEventOutbound) {
        MetaData metaData = createMetaData(containerEventOutbound);
        String json = JsonSupport.toJsonString(metaData);
        Message message = new Message();
        message.setBody(json);
        message.setReceiptHandle("handle");
        message.setMessageId("sqsMsgId");
        return message;
    }

    @Test
    public void noPreferences() {
        ContainerEventOutbound containerEventOutbound = createOutbound();
        containerEventOutbound.getGisOutboundDetails().setReceiverEDIId("EDI_ID");
        containerEventOutbound.getGisOutboundDetails().setOutboundFormat(StatusEventFormat.EDIFACT);
        containerEventOutbound.getSubscription().setPreferences(null);
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        ContainerEventOutboundMetaData outboundMetaData = ContainerEventOutboundMetaData.builder().inboundEvent(containerEvent).outboundEvent(containerEventOutbound).build();
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .integrationProfileFormatAttributeId(1)
                        .code(transactionsPerFile.name())
                        .value("1")
                        .build()));

        Message sqsMessage = createMessage(containerEventOutbound);
        new Expectations() {{
            containerEventOutboundDao.save(
                    containerEventOutbound.getIntegrationProfileFormatId(),
                    containerEventOutbound.getSubscription(),
                    containerEventOutbound.getInboundContainerEventId(),
                    containerEventOutbound.getGisOutboundDetails());
            result = containerEventOutbound;
            integrationProfileFormatService.getIntegrationProfileFormat(containerEventOutbound.getIntegrationProfileFormatId());
            result = integrationProfileFormat;
            containerEventDao.findById(containerEventOutbound.getInboundContainerEventId());
            result = containerEvent;
        }};

        outboundSingleTransactionProcessor.process(sqsMessage);

        new Verifications() {{
            s3WorkspaceService.putObject(anyString,anyString,anyString);
            times = 0;
            containerEventOutboundThresholdDao.incrementTransactionCount(anyInt, anyInt, anyInt);
            times = 0;
            gisTransaction.build(withInstanceOf(ContainerEventOutbound.class), withInstanceOf(ContainerEvent.class));
            times = 0;
        }};
    }

    @Test
    public void excludeCarrier() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.excludedCarrierList.name(), scac.toUpperCase() + ",");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .integrationProfileFormatAttributeId(1)
                        .code(transactionsPerFile.name())
                        .value("1")
                        .build()));
        new Expectations() {{
            containerEventOutboundDao.save(
                    containerEventOutbound.getIntegrationProfileFormatId(),
                    containerEventOutbound.getSubscription(),
                    containerEventOutbound.getInboundContainerEventId(),
                    containerEventOutbound.getGisOutboundDetails());
            result = containerEventOutbound;
            integrationProfileFormatService.getIntegrationProfileFormat(containerEventOutbound.getIntegrationProfileFormatId());
            result = integrationProfileFormat;
            containerEventDao.findById(containerEventOutbound.getInboundContainerEventId());
            result = containerEvent;
        }};
        Message sqsMessage = createMessage(containerEventOutbound);

        outboundSingleTransactionProcessor.process(sqsMessage);

        new Verifications() {{
            s3WorkspaceService.putObject(anyString,anyString,anyString);
            times = 0;
            containerEventOutboundThresholdDao.incrementTransactionCount(anyInt, anyInt, anyInt);
            times = 0;
            gisTransaction.build(withInstanceOf(ContainerEventOutbound.class), withInstanceOf(ContainerEvent.class));
            times = 0;
        }};
    }

    @Test
    public void excludeNonInttraBookingOnWithNonInttaBooking() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.sendOnlyInttraBooking.name(), "true");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getEnrichedProperties().getMatchedBookings().iterator().next().setNonInttraBooking(true);
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .integrationProfileFormatAttributeId(1)
                        .code(transactionsPerFile.name())
                        .value("1")
                        .build()));
        new Expectations() {{
            containerEventOutboundDao.save(
                    containerEventOutbound.getIntegrationProfileFormatId(),
                    containerEventOutbound.getSubscription(),
                    containerEventOutbound.getInboundContainerEventId(),
                    containerEventOutbound.getGisOutboundDetails());
            result = containerEventOutbound;
            integrationProfileFormatService.getIntegrationProfileFormat(containerEventOutbound.getIntegrationProfileFormatId());
            result = integrationProfileFormat;
            containerEventDao.findById(containerEventOutbound.getInboundContainerEventId());
            result = containerEvent;
        }};
        Message sqsMessage = createMessage(containerEventOutbound);
        outboundSingleTransactionProcessor.process(sqsMessage);
        new Verifications() {{
            s3WorkspaceService.putObject(anyString,anyString,anyString);
            times = 0;
            containerEventOutboundThresholdDao.incrementTransactionCount(anyInt, anyInt, anyInt);
            times = 0;
            gisTransaction.build(withInstanceOf(ContainerEventOutbound.class), withInstanceOf(ContainerEvent.class));
            times = 0;
        }};
    }

}
