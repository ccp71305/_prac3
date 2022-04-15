package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.inbound.config.InboundProcessorConfig;
import com.inttra.mercury.visibility.inbound.email.EmailSender;
import com.inttra.mercury.visibility.inbound.reporting.ContainerEventInboundErrorReportService;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.Collections;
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
    private ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    @Mocked
    private SQSClient sqsClient;
    @Mocked
    private IntegrationProfileFormatService integrationProfileFormatService;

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
                containerEventOutboundThresholdDao,
                sqsClient,
                integrationProfileFormatService,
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
        String sortKey = "sort";
        ContainerEventOutbound containerEventOutbound = new ContainerEventOutbound();
        containerEventOutbound.setSortKey(sortKey);
        containerEventOutbound.setHashKey(ipfId.toString());
        new Expectations() {{
            containerEventOutboundDao.findOne((DynamoHashAndSortKey<String, String>) any);
            result = Optional.of(containerEventOutbound);

            integrationProfileFormatService.getIntegrationProfileFormat(anyString);
            result = new IntegrationProfileFormat();
        }};
        List<String> result = reprocessService.reprocessOutbound(ipfId, sortKey);
        assertEquals(1, result.size());
        assertTrue(result.get(0).contains(ipfId.toString()));
    }}