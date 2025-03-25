package com.inttra.mercury.visibility.wm.processor;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import com.inttra.mercury.visibility.wm.config.PremiumEventProvider;
import com.inttra.mercury.visibility.wm.config.VisibilityWMEventApplicationConfig;
import com.inttra.mercury.visibility.wm.config.WMEventProcessorConfig;
import jakarta.ws.rs.WebApplicationException;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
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
    @Mock
    ParticipantService participantService;

    WMEventProcessor eventProcessor;
    WMEventProcessorConfig config;
    VisibilityWMEventApplicationConfig visibilityWMEventApplicationConfig;

    @BeforeEach
    void setUp() {
        PremiumEventProvider premiumEventProvider = new PremiumEventProvider();
        premiumEventProvider.setName("SHIPPEO");
        premiumEventProvider.setOwnerNetworkParticipateId("802442");
        visibilityWMEventApplicationConfig = new VisibilityWMEventApplicationConfig();
        visibilityWMEventApplicationConfig.setPremiumEventProviders(Collections.singletonList(premiumEventProvider));
        config = new WMEventProcessorConfig();
        ThreadPoolConfig threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreads(1);
        threadPoolConfig.setMaximumTasks(1);
        SQSConfig inboundConfig = new SQSConfig();
        inboundConfig.setUrl("url");
        config.setInboundSqsConfig(inboundConfig);
        config.setThreadPoolConfig(threadPoolConfig);
        eventProcessor = new WMEventProcessor(sqsClient, config, containerEventValidator, containerEventDao,
                eventLogHandler, s3WorkspaceService, objectMapper, participantService, visibilityWMEventApplicationConfig);
    }

    @Test
    void testProcess() throws Exception {
        Message message = Mockito.mock(Message.class);
        doReturn(METADATA_STRING).when(message).getBody();
        String payload = loadResource("container_event.json");
        ContainerEventSubmission containerEventSubmission = JsonSupport.fromJson(payload, ContainerEventSubmission.class);
        NetworkParticipant participant = NetworkParticipant.builder().scacCode("CA20").id(1).inttraCompanyId("802441").build();
        doReturn(Optional.of(participant)).when(participantService).resolveInboundAliasByOwnerId(anyInt(), anyString());
        doReturn(payload).when(s3WorkspaceService).getContent(anyString(), anyString(), eq(StandardCharsets.UTF_8));
        doReturn(containerEventSubmission).when(objectMapper).readValue(anyString(), eq(ContainerEventSubmission.class));
        doThrow(new WebApplicationException()).when(containerEventValidator).validate(any(ContainerEventSubmission.class));
        doNothing().when(eventLogHandler).logEvent(any(MetaData.class), anyString(), anyString(), eq(false), anyMap(), any());

        eventProcessor.process(message);
        verify(participantService).resolveInboundAliasByOwnerId(anyInt(), anyString());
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

    private String loadResource(String fileName) throws Exception {
        try (InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(fileName)) {
            assert inputStream != null;
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            throw e;
        }
    }
}