package com.inttra.mercury.visibility.outbound.processor;

import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutboundMetaData;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.config.SqsProcessConfig;
import com.inttra.mercury.visibility.outbound.processor.gis.GISOutboundGenerator;
import jakarta.ws.rs.WebApplicationException;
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

public class OutboundSingleTransactionProcessorTest {

    @Mocked
    private SQSClient sqsClient;
    @Mocked
    private SqsMessageHandler sqsMessageHandler;
    @Mocked
    private GISOutboundGenerator gisOutboundGenerator;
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
        config.setOutboundS3Bucket("s3");
        config.setOutboundS3path("path");
        config.setMultiTransactionSqsProcessConfig(new SqsProcessConfig(threadPoolConfig, sqsConfig));
        config.setSingleTransactionSqsProcessConfig(new SqsProcessConfig(threadPoolConfig, sqsConfig));

        outboundSingleTransactionProcessor = new OutboundSingleTransactionProcessor(
                sqsClient,
                config,
                gisOutboundGenerator,
                containerEventOutboundDao,
                containerEventDao,
                containerEventOutboundThresholdDao,
                integrationProfileFormatService,
                eventLogHandler);
    }

    @Test
    public void singleBatchTransaction() {
        ContainerEventOutbound containerEventOutbound = createOutbound();
        ContainerEvent containerEventInbound = ContainerEvent.builder().build();
        ContainerEventOutboundMetaData outboundMetaData = ContainerEventOutboundMetaData.builder().inboundEvent(containerEventInbound).outboundEvent(containerEventOutbound).build();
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
            result = containerEventInbound;
        }};

        outboundSingleTransactionProcessor.process(sqsMessage);
        new Verifications() {{
            gisOutboundGenerator.createAndSendSingleTransaction(outboundMetaData, sqsMessage);
        }};
    }

    @Test(expected = ProcessingException.class)
    public void provisioningException() {
        ContainerEventOutbound containerEventOutbound = createOutbound();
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
            result = new ProvisionedThroughputExceededException("mocked error");
        }};

        outboundSingleTransactionProcessor.process(sqsMessage);
        new Verifications() {{
            sqsMessageHandler.setDoNotDelete(sqsMessage);
        }};
    }

    @Test(expected = ProcessingException.class)
    public void invalidIPF() {
        ContainerEventOutbound containerEventOutbound = createOutbound();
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
            result = new WebApplicationException("mocked error");
        }};

        outboundSingleTransactionProcessor.process(sqsMessage);
        new Verifications() {{
            eventLogHandler.logEvent((MetaData)any, anyString, anyString,false, (Map<String,String>)any,
                    (Exception)any);
        }};
    }

    private ContainerEventOutbound createOutbound() {
        ContainerEventOutbound containerEventOutbound = new ContainerEventOutbound();
        containerEventOutbound.setIntegrationProfileFormatId("1");
        containerEventOutbound.setSequenceNumber("1111_ce:id-aaa");
        containerEventOutbound.setExpiresOn(new Date(LocalDate.of(2022,1,1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()));
        containerEventOutbound.setSubscription(new Subscription());
        containerEventOutbound.setGisOutboundDetails(new GISOutboundDetails());
        containerEventOutbound.setInboundContainerEventId("123");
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
}