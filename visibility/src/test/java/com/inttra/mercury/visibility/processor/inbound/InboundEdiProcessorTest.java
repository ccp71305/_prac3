package com.inttra.mercury.visibility.processor.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.config.SQSConfig;
import com.inttra.mercury.visibility.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.processor.inbound.mapper.EdiMapperUtil;
import com.inttra.mercury.visibility.processor.inbound.mapper.IFTSTAMapper;
import com.inttra.mercury.visibility.processor.inbound.mapper.InboundMapperFactory;
import com.inttra.mercury.visibility.processor.inbound.model.DataSourceType;
import com.inttra.mercury.visibility.processor.inbound.model.EdiContainerEvent;
import com.inttra.mercury.visibility.service.ContainerEventService;
import com.inttra.mercury.visibility.service.S3WorkspaceService;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

public class InboundEdiProcessorTest {

    @Mocked
    private SQSClient sqsClient;

    @Mocked
    private SQSConfig sqsConfig;

    private ThreadPoolConfig threadPoolConfig;

    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    @Mocked
    private InboundMapperFactory ediMapperFactory;

    @Mocked
    private IFTSTAMapper edifactMapper;

    @Mocked
    private ContainerEventService containerEventService;

    InboundEdiProcessor inboundEdiProcessor;

    @Before
    public void setup() {
        threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreads(1);
        threadPoolConfig.setMaximumTasks(1);
        inboundEdiProcessor = new InboundEdiProcessor(sqsClient, sqsConfig, threadPoolConfig, s3WorkspaceService, ediMapperFactory, containerEventService);
    }

    @Test
    public void validTest() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        EdiContainerEvent ediContainerEvent = EdiMapperUtil.createInboundContainerEvent();
        String ediContainerEventJson = Json.toJsonString(ediContainerEvent);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey("hash-key-id");

        new Expectations() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
            result = ediContainerEventJson;

            ediMapperFactory.getMapper((DataSourceType) any);
            result = edifactMapper;

            edifactMapper.map((EdiContainerEvent) any);
            result = Optional.of(containerEventSubmission);

            containerEventService.validateAndPersist((ContainerEventSubmission) any);
            result = containerEvent;
        }};

        inboundEdiProcessor.process(sqsMessage);

        new Verifications() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName()); times = 1;
            ediMapperFactory.getMapper((DataSourceType) any); times = 1;
            edifactMapper.map((EdiContainerEvent) any); times = 1;
            containerEventService.validateAndPersist((ContainerEventSubmission) any); times = 1;
        }};
    }


    @Test
    public void failedS3Read() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        EdiContainerEvent ediContainerEvent = EdiMapperUtil.createInboundContainerEvent();
        String ediContainerEventJson = Json.toJsonString(ediContainerEvent);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey("hash-key-id");

        new Expectations() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
            result = new IOException("Mocked error");
        }};

        inboundEdiProcessor.process(sqsMessage);

        new Verifications() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName()); times = 1;
            ediMapperFactory.getMapper((DataSourceType) any); times = 0;
            edifactMapper.map((EdiContainerEvent) any); times = 0;
            containerEventService.validateAndPersist((ContainerEventSubmission) any); times = 0;
        }};
    }

    @Test
    public void failedS3Read() throws Exception {
        MetaData metaData = getDefaultMetaData();
        Message sqsMessage = getSqsMessage(metaData);
        EdiContainerEvent ediContainerEvent = EdiMapperUtil.createInboundContainerEvent();
        String ediContainerEventJson = Json.toJsonString(ediContainerEvent);
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey("hash-key-id");

        new Expectations() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName());
            result = new IOException("Mocked error");
        }};

        inboundEdiProcessor.process(sqsMessage);

        new Verifications() {{
            s3WorkspaceService.getEncodedContent(metaData.getBucket(), metaData.getFileName()); times = 1;
            ediMapperFactory.getMapper((DataSourceType) any); times = 1;
            edifactMapper.map((EdiContainerEvent) any); times = 0;
            containerEventService.validateAndPersist((ContainerEventSubmission) any); times = 0;
        }};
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