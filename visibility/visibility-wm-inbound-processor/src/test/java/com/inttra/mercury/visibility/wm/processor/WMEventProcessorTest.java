package com.inttra.mercury.visibility.wm.processor;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import com.inttra.mercury.visibility.wm.config.WMEventProcessorConfig;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WMEventProcessorTest {

    @Mock
    ContainerEventValidator containerEventValidator;
    @Mock
    ContainerEventDao containerEventDao;
    @Mock
    EventLogHandler eventLogHandler;
    @Mock
    S3WorkspaceService s3WorkspaceService;
    @Mock
    ObjectMapper objectMapper;
    @Mock
    SQSClient sqsClient;

    WMEventProcessor eventProcessor;
    WMEventProcessorConfig config;

    @BeforeEach
    void setUp() {
        config = new WMEventProcessorConfig();
        ThreadPoolConfig threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreads(1);
        threadPoolConfig.setMaximumTasks(1);
        SQSConfig inboundConfig = new SQSConfig();
        inboundConfig.setUrl("url");
        config.setInboundSqsConfig(inboundConfig);
        config.setThreadPoolConfig(threadPoolConfig);
        eventProcessor = new WMEventProcessor(sqsClient, config, containerEventValidator, containerEventDao, eventLogHandler, s3WorkspaceService, objectMapper);
    }

    @Test
    void testProcess() throws IOException {
        Message message = Mockito.mock(Message.class);
        doReturn(METADATA_STRING).when(message).getBody();
        doReturn("payload").when(s3WorkspaceService).getContent(anyString(), anyString(), eq(StandardCharsets.UTF_8));
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        doReturn(containerEventSubmission).when(objectMapper).readValue(anyString(), eq(ContainerEventSubmission.class));
        doThrow(new WebApplicationException()).when(containerEventValidator).validate(any(ContainerEventSubmission.class));
        doNothing().when(eventLogHandler).logEvent(any(MetaData.class), anyString(), anyString(), eq(false), anyMap(), any());

        eventProcessor.process(message);
        verify(eventLogHandler).logEvent(any(MetaData.class), anyString(), anyString(), eq(false), anyMap(), any());

        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        doReturn(containerEvent).when(containerEventValidator).validate(any(ContainerEventSubmission.class));
        doNothing().when(eventLogHandler).logEvent(any(MetaData.class), anyString(), anyString(), eq(true), anyMap(), any());
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        eventProcessor.process(message);
        verify(eventLogHandler).logEvent(any(MetaData.class), anyString(), anyString(), eq(true), anyMap(), any());
        verify(containerEventDao).save(any(ContainerEvent.class));

        assertFalse(eventProcessor.isEnabled());
    }

    private static final String METADATA_STRING = "{\n" +
            "      \"workflowId\": \"9a84b063-81af-47f3-9e5d-1e5c5dd15a6d\",\n" +
            "      \"rootWorkflowId\": \"9a84b063-81af-47f3-9e5d-1e5c5dd15a6d\",\n" +
            "      \"bucket\": \"inttra-int-workspace\",\n" +
            "      \"fileName\": \"watermillpublisher/se.xml\",\n" +
            "      \"component\": \"pi-statusevents-out-processor\",\n" +
            "      \"exitStatus\": \"success\",\n" +
            "      \"projections\": {\n" +
            "        \"outboundIntegrationProfileFormatId\": \"329\",\n" +
            "        \"outboundFormatId\": \"137\",\n" +
            "        \"targetId\": \"329\",\n" +
            "        \"dxRoutes\": \"toDunns1,toDunns2\",\n" +
            "        \"outboundIntegrationProfileId\": \"142\",\n" +
            "        \"contextCode\": \"publishContainerEvent\",\n" +
            "        \"targetType\": \"IntegrationProfileFormat\",\n" +
            "        \"subscriptionId\": \"44c4bc5e-d656-4ccf-aaa2-76880c56e69e\",\n" +
            "        \"CONTAINER_EVENT_ID\": \"1445383b-391b-48c7-b4d0-7d4da062687e\"\n" +
            "      }\n" +
            "}";
}