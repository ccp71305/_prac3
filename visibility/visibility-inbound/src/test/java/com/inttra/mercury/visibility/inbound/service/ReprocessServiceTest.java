package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.inbound.config.InboundProcessorConfig;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Fail.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReprocessServiceTest {
    @Mock
    private ContainerEventService containerEventService;
    @Mock
    private ContainerEventOutboundDao containerEventOutboundDao;
    @Mock
    private SQSClient sqsClient;

    private InboundProcessorConfig inboundProcessorConfig;

    private ReprocessService reprocessService;

    @BeforeEach
    public void setup() {
        inboundProcessorConfig = new InboundProcessorConfig();
        SQSConfig outboundConfig = new SQSConfig();
        outboundConfig.setUrl("sqs");
        outboundConfig.setDlqUrl("dlq");
        inboundProcessorConfig.setOutboundSqsConfig(outboundConfig);
        reprocessService = new ReprocessService(
                containerEventService,
                containerEventOutboundDao,
                sqsClient,
                inboundProcessorConfig);
    }

    @Test
    public void reprocessInboundBadRequest() {
        String id = "bad";
        when(containerEventService.getById(id)).thenReturn(Collections.emptyList());
        try {
            reprocessService.reprocessInbound(id);
            fail("Should not have executed Reprocess Inbound");
        } catch (WebApplicationException webApplicationException) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), webApplicationException.getResponse().getStatus());
        }
    }

    @Test
    public void reprocessInboundException() {
        String id = "good";
        when(containerEventService.getById(id)).thenThrow(new RuntimeException("test"));
        try {
            reprocessService.reprocessInbound(id);
            fail("Should not have executed Reprocess Inbound");
        } catch (WebApplicationException webApplicationException) {
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), webApplicationException.getResponse().getStatus());
        }

    }

    @Test
    public void reprocessInboundValidInput() {
        String id = "abcd-efgh";
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        when(containerEventService.getById(id)).thenReturn(List.of(containerEvent));
        when(containerEventService.createContainerEvent(containerEventSubmission)).thenReturn(new ContainerEventResponse(id));
        List<String> result = reprocessService.reprocessInbound(id);
        assertEquals(1, result.size());
        assertTrue(result.get(0).contains(id));
    }

    @Test
    public void reprocessOutboundBadRequest() {
        Integer ipfId = 0;
        String sortKey = "sort";
        when(containerEventOutboundDao.findOne(any())).thenReturn(Optional.empty());
        try {
            reprocessService.reprocessOutbound(ipfId, sortKey);
            fail("Should not have executed Reprocess Outbound");
        } catch (WebApplicationException webApplicationException) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), webApplicationException.getResponse().getStatus());
        }
    }

    @Test
    public void reprocessOutboundException() {
        Integer ipfId = 0;
        String sortKey = "sort";
        when(containerEventOutboundDao.findOne(any())).thenThrow(new RuntimeException("mocked error"));
        try {
            reprocessService.reprocessOutbound(ipfId, sortKey);
            fail("Should not have executed Reprocess Outbound");
        } catch (WebApplicationException webApplicationException) {
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), webApplicationException.getResponse().getStatus());
        }

    }

    @Test
    public void reprocessOutboundValidInput() {
        Integer ipfId = 1;
        String sortKey = "date_ce:id";
        ContainerEventOutbound containerEventOutbound = new ContainerEventOutbound();
        containerEventOutbound.setSortKey(sortKey);
        containerEventOutbound.setHashKey(ipfId.toString());

        MetaData inboundMetaData = new MetaData.Builder(
                "workId",
                "parentId",
                "rootId",
                null,
                null,
                "visibility-outbound",
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(new HashMap<>())
                .build();
        List<ContainerEvent> containerEvents = List.of(
                ContainerEvent
                        .builder()
                        .hashKey("ce:id")
                        .metaData(inboundMetaData)
                        .containerEventSubmission(new ContainerEventSubmission())
                        .build());
        when(containerEventOutboundDao.findOne(any())).thenReturn(Optional.of(containerEventOutbound));
        when(containerEventService.getById(anyString())).thenReturn(containerEvents);
        List<String> result = reprocessService.reprocessOutbound(ipfId, sortKey);
        assertEquals(1, result.size());
        assertTrue(result.get(0).contains(ipfId.toString()));
        verify(sqsClient, times(1)).sendMessage(anyString(), anyString());
    }}