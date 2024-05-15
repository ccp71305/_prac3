package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.inbound.config.InboundProcessorConfig;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ReprocessServiceTest {
    @Mocked
    private ContainerEventService containerEventService;
    @Mocked
    private ContainerEventOutboundDao containerEventOutboundDao;
    @Mocked
    private SQSClient sqsClient;

    private InboundProcessorConfig inboundProcessorConfig;

    private ReprocessService reprocessService;

    @Before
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
        new Expectations() {{
            containerEventService.getById(id);
            result = Collections.emptyList();
        }};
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
        new Expectations() {{
            containerEventService.getById(id);
            result = new IOException("mocked error");
        }};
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
        new Expectations() {{
            containerEventService.getById(id);
            result = List.of(containerEvent);
            containerEventService.createContainerEvent(containerEventSubmission);
            result = new ContainerEventResponse(id);
        }};
        List<String> result = reprocessService.reprocessInbound(id);
        assertEquals(1, result.size());
        assertTrue(result.get(0).contains(id));
    }

    @Test
    public void reprocessOutboundBadRequest() {
        Integer ipfId = 0;
        String sortKey = "sort";
        new Expectations() {{
            containerEventOutboundDao.findOne((DynamoHashAndSortKey<String, String>) any);
            result = Optional.empty();
        }};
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
        new Expectations() {{
            containerEventOutboundDao.findOne((DynamoHashAndSortKey<String, String>) any);
            result = new IOException("mocked error");
        }};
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
        new Expectations() {{
            containerEventOutboundDao.findOne((DynamoHashAndSortKey<String, String>) any);
            result = Optional.of(containerEventOutbound);

            containerEventService.getById(anyString);
            result = containerEvents;
        }};
        List<String> result = reprocessService.reprocessOutbound(ipfId, sortKey);
        assertEquals(1, result.size());
        assertTrue(result.get(0).contains(ipfId.toString()));

        new Verifications() {{
            sqsClient.sendMessage(anyString, JsonSupport.toJsonString(anyString)); times = 1;
        }};

    }}