package com.inttra.mercury.visibility.inbound.service;

import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.config.InboundProcessorConfig;
import com.inttra.mercury.visibility.inbound.model.ProcessRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class ReprocessService {
    private final ContainerEventService containerEventService;
    private final ContainerEventOutboundDao containerEventOutboundDao;
    private final SQSClient sqsClient;
    private final InboundProcessorConfig inboundProcessorConfig;

    @Inject
    public ReprocessService(ContainerEventService containerEventService,
                            ContainerEventOutboundDao containerEventOutboundDao,
                            SQSClient sqsClient,
                            InboundProcessorConfig inboundProcessorConfig) {
        this.containerEventService = containerEventService;
        this.containerEventOutboundDao = containerEventOutboundDao;
        this.sqsClient = sqsClient;
        this.inboundProcessorConfig = inboundProcessorConfig;
    }

    public List<String> reprocessInbound(String containerEventId) {
        try {
            ContainerEvent containerEvent = getContainerEvent(containerEventId);
            ContainerEventResponse containerEventResponse = containerEventService.createContainerEvent(containerEvent.getContainerEventSubmission());
            return List.of(String.format("Original Container Event Id '%s' reprocessed as '%s'", containerEventId, containerEventResponse.getContainerEventId()));
        } catch (WebApplicationException wae) {
            log.warn("Did not reprocess Container Event Transaction - {}", wae.getMessage());
            throw wae;
        } catch (Exception e) {
            String error = String.format("Failed to reprocess requested Container Event Id '%s'", containerEventId);
            log.error("{}", error, e);
            throw new WebApplicationException(error, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    public List<String> reprocessOutbound(Integer ipfId, String sortKey) {
        try {
            ContainerEventOutbound containerEventOutbound = getContainerEventOutbound(ipfId, sortKey);
            String containerEventId = getContainerEventIdFromSortKey(sortKey);
            ContainerEvent containerEvent = getContainerEvent(containerEventId);
            sendToOutboundSqs(containerEventOutbound, containerEvent.getMetaData());
            return List.of(String.format("Reprocessed requested Container Event Outbound Transaction (IPF ID: '%s', Sort Key '%s')", ipfId.toString(), sortKey));
        } catch (WebApplicationException wae) {
            log.warn("Did not process Container Event Outbound Transaction - {}", wae.getMessage());
            throw wae;
        } catch (Exception e) {
            String error = String.format("Failed to reprocess requested Container Event Outbound Transaction (IPF ID '%s', Sort Key '%s')", ipfId.toString(), sortKey);
            log.error("{}", error, e);
            throw new WebApplicationException(error, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    private ContainerEventOutbound getContainerEventOutbound(Integer ipfId, String sortKey) {
        ContainerEventOutbound containerEventOutbound = null;
        if (ipfId != null && Strings.isNotBlank(sortKey)) {
            containerEventOutbound = new ContainerEventOutbound();
            containerEventOutbound.setHashKey(ipfId.toString());
            containerEventOutbound.setSortKey(sortKey);
            containerEventOutbound = containerEventOutboundDao.findOne(containerEventOutbound).orElse(null);
        }
        if (containerEventOutbound == null) {
            throw new WebApplicationException(String.format("Could not find Container Event Outbound IPF ID: '%s', Sort Key: '%s'", ipfId, sortKey), Response.Status.BAD_REQUEST);
        }
        return containerEventOutbound;
    }

    private ContainerEvent getContainerEvent(String containerEventId) {
        if (Strings.isBlank(containerEventId)) {
            throw new WebApplicationException("Provided null or empty Container Event Id", Response.Status.BAD_REQUEST);
        }

        ContainerEvent containerEvent = null;
        List<ContainerEvent> containerEvents = containerEventService.getById(containerEventId);
        if (containerEvents != null &&
                !containerEvents.isEmpty() &&
                containerEvents.get(0) != null &&
                containerEvents.get(0).getContainerEventSubmission() != null) {
            containerEvent = containerEvents.get(0);
        }

        if (containerEvent == null) {
            throw new WebApplicationException(String.format("Could not find Container Event ID: '%s'", containerEventId), Response.Status.BAD_REQUEST);
        }
        return containerEvent;
    }

    private String getContainerEventIdFromSortKey(String sortKey) {
        if (Strings.isBlank(sortKey)) {
            throw new WebApplicationException("Provided null or empty Sort Key", Response.Status.BAD_REQUEST);
        }
        String[] keyParts =  sortKey.split("_", -1);
        if (keyParts.length != 2) {
            throw new WebApplicationException(String.format("Invalid Sort Key Value '%s'",sortKey), Response.Status.BAD_REQUEST);
        } else if (Strings.isBlank(keyParts[1])) {
            throw new WebApplicationException(String.format("Sort Key Value '%s' has an invalid Container Event Id '%s'",sortKey, keyParts[1]), Response.Status.BAD_REQUEST);
        }
        return keyParts[1];
    }

    protected void sendToOutboundSqs(ContainerEventOutbound containerEventOutbound,
                                     MetaData metaData) {
        Map<String,String> projections = new HashMap<>(metaData.getProjections());
        projections.put(ProcessingConstants.CONTAINER_EVENT_OUTBOUND_OBJECT, JsonSupport.toJsonString(containerEventOutbound));
        MetaData outboundMetaData = new MetaData.Builder(
                metaData.getWorkflowId(),
                metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                null,
                null,
                "visibility-reprocess",
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
        log.info("CE Inbound {} -> CE Outbound -> {},{} sent to SQS {}",
                containerEventOutbound.getInboundContainerEventId(),
                containerEventOutbound.getHashKey(),
                containerEventOutbound.getSortKey(),
                inboundProcessorConfig.getOutboundSqsConfig().getUrl());
        this.sqsClient.sendMessage(inboundProcessorConfig.getOutboundSqsConfig().getUrl(), JsonSupport.toJsonString(outboundMetaData));
    }

    public void sendTPartnerIntegratorSqs(ProcessRequest processRequest) {
        this.sqsClient.sendMessage(inboundProcessorConfig.getPiSqsConfig().getUrl(), JsonSupport.toJsonString(processRequest));
    }
}
