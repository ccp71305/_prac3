package com.inttra.mercury.visibility.inbound.service;

import com.google.inject.Inject;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.inbound.config.InboundProcessorConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.eclipse.jetty.util.StringUtil;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class ReprocessService {
    private final ContainerEventService containerEventService;
    private final ContainerEventOutboundDao containerEventOutboundDao;
    private final ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;
    private final SQSClient sqsClient;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final InboundProcessorConfig inboundProcessorConfig;

    @Inject
    public ReprocessService(ContainerEventService containerEventService,
                            ContainerEventOutboundDao containerEventOutboundDao,
                            ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao,
                            SQSClient sqsClient,
                            IntegrationProfileFormatService integrationProfileFormatService,
                            InboundProcessorConfig inboundProcessorConfig) {
        this.containerEventService = containerEventService;
        this.containerEventOutboundDao = containerEventOutboundDao;
        this.containerEventOutboundThresholdDao = containerEventOutboundThresholdDao;
        this.sqsClient = sqsClient;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.inboundProcessorConfig = inboundProcessorConfig;
    }

    public List<String> reprocessInbound(String containerEventId) {
        try {
            if (Strings.isNotBlank(containerEventId)) {
                List<ContainerEvent> containerEvents = containerEventService.getById(containerEventId);
                if (containerEvents != null &&
                        !containerEvents.isEmpty() &&
                        containerEvents.get(0) != null &&
                        containerEvents.get(0).getContainerEventSubmission() != null) {
                    ContainerEventResponse containerEventResponse = containerEventService.createContainerEvent(containerEvents.get(0).getContainerEventSubmission());
                    return List.of(String.format("Original Container Event Id '%s' reprocessed as '%s'", containerEventId, containerEventResponse.getContainerEventId()));
                }
            }
        } catch (Exception e) {
            String error = String.format("Failed to reprocess requested Container Event Id '%s'", containerEventId);
            log.error("{}", error, e);
            throw new WebApplicationException(error, Response.Status.INTERNAL_SERVER_ERROR);
        }
        throw new WebApplicationException(String.format("Did not reprocess requested Container Event Id '%s'",containerEventId), Response.Status.BAD_REQUEST);
    }

    public List<String> reprocessOutbound(Integer ipfId, String sortKey) {
        String response = null;
        try {
            ContainerEventOutbound containerEventOutbound = getContainerEventOutbound(ipfId, sortKey);
            if (containerEventOutbound != null) {
                IntegrationProfileFormat ipf = integrationProfileFormatService.getIntegrationProfileFormat(containerEventOutbound.getIntegrationProfileFormatId());
                if (ipf != null) {
                    if (ipf.getTransactionsPerFile() != null && ipf.getTransactionsPerFile() > 1) {
                        sendToOutboundTable(containerEventOutbound, ipf);
                    } else {
                        sendToOutboundSqs(containerEventOutbound);
                    }
                    return List.of(String.format("Reprocessed requested Container Event Outbound Transaction (IPF ID: '%s', Sort Key '%s')", ipfId.toString(), sortKey));
                }
            }
        } catch (Exception e) {
            String error = String.format("Failed to reprocess requested Container Event Outbound Transaction (IPF ID '%s', Sort Key '%s')", ipfId.toString(), sortKey);
            log.error("{}", error, e);
            throw new WebApplicationException(error, Response.Status.INTERNAL_SERVER_ERROR);
        }
        throw new WebApplicationException(String.format("Did not reprocess requested Container Event Outbound Transaction (IPF ID '%s' and Sort Key '%s'", ipfId, sortKey), Response.Status.BAD_REQUEST);
    }

    private ContainerEventOutbound getContainerEventOutbound(Integer ipfId, String sortKey) {
        if (ipfId != null && Strings.isNotBlank(sortKey)) {
            ContainerEventOutbound containerEventOutbound = new ContainerEventOutbound();
            containerEventOutbound.setHashKey(ipfId.toString());
            containerEventOutbound.setSortKey(sortKey);
            return containerEventOutboundDao.findOne(containerEventOutbound).orElse(null);
        }
        return null;
    }

    private void sendToOutboundTable(ContainerEventOutbound containerEventOutbound,
                                       IntegrationProfileFormat integrationProfileFormat) {
        boolean incrementResult = containerEventOutboundThresholdDao.incrementTransactionCount(integrationProfileFormat.getIntegrationProfileFormatId(), integrationProfileFormat.getTransactionsPerFile(), integrationProfileFormat.getTimeLimitInMinutes());
        log.info("Reprocessed Container Event Outbound (IPF ID: {}}, Sort Key {}) -> sent as batched transaction in Container Event Outbound Table, with increment status {}",
                containerEventOutbound.getHashKey(),
                containerEventOutbound.getSortKey(),
                incrementResult);
    }

    protected void sendToOutboundSqs(ContainerEventOutbound containerEventOutbound) {
        log.info("Reprocessed Container Event Outbound (IPF ID: {}}, Sort Key {}) -> sent as single transaction to SQS {}",
                containerEventOutbound.getHashKey(),
                containerEventOutbound.getSortKey(),
                inboundProcessorConfig.getOutboundSqsConfig().getUrl());
        this.sqsClient.sendMessage(inboundProcessorConfig.getOutboundSqsConfig().getUrl(), Json.toJsonString(containerEventOutbound));
    }

}
