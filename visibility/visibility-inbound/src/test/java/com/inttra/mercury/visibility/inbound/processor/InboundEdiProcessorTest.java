package com.inttra.mercury.visibility.inbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.config.InboundProcessorConfig;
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

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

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
                eventLogger);
    }

    @Test
    public void validTest() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        EdiContainerEvent ediContainerEvent = EdiMapperUtil.createInboundContainerEvent();
        String ediContainerEventJson = Json.toJsonString(ediContainerEvent);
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

            factory.getMapper((DataSourceType) any);
            result = edifactMapper;

            edifactMapper.map((EdiContainerEvent) any);
            result = containerEventSubmission;

            containerEventService.validateAndPersist((ContainerEventSubmission) any);
            result = containerEvent;
        }};

        inboundEdiProcessor.process(sqsMessage);

        new Verifications() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName()); times = 1;
            factory.getMapper((DataSourceType) any); times = 1;
            edifactMapper.map((EdiContainerEvent) any); times = 1;
            containerEventService.validateAndPersist((ContainerEventSubmission) any); times = 1;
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

    @Test(expected = ProcessingException.class)
    public void invalidMapper() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        EdiContainerEvent ediContainerEvent = EdiMapperUtil.createInboundContainerEvent();
        String ediContainerEventJson = Json.toJsonString(ediContainerEvent);

        new Expectations() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
            result = ediContainerEventJson;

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
        String ediContainerEventJson = Json.toJsonString(ediContainerEvent);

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

    private Message getSqsMessage(MetaData metaData) {
        Message message = new Message();
        message.setBody(Json.toJsonString(metaData));
        message.setMessageId("id");
        return message;
    }

    private MetaData getDefaultMetaData() {
        LocalDateTime localDateTime = LocalDateTime.of(2021, 1, 1, 0, 0, 0, 0);
        return new MetaData.Builder(
                "workflowId",
                "parentWorkflowId",
                "rootWorkflowId",
                "bucket",
                "fileName",
                "component",
                localDateTime).build();
    }

}