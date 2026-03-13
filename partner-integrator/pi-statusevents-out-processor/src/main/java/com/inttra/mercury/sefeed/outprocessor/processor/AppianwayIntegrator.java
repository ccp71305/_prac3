package com.inttra.mercury.sefeed.outprocessor.processor;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.common.appianway.MetaData;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.common.support.Json;
import com.inttra.mercury.common.workspace.S3WorkspaceService;
import com.inttra.mercury.sefeed.model.ProcessRequest;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationConfig;
import com.inttra.mercury.common.Subscription.Action;
import com.inttra.mercury.common.Subscription.ActionType;
import com.inttra.mercury.common.Subscription.Subscription;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class AppianwayIntegrator {
    private final static String COMPONENT_NAME = "pi-statusevents-out-processor";
    private final static String CONTEXT_CODE = "publishContainerEvent";
    public static final String TOKEN_FILE_NAME = "fileName";
    public static final String TOKEN_SUBSCRIPTIONS = "subscriptions";
    public static final String TOKEN_SUBSCRIPTION_TARGETS = "subscriptionTargets";
    private final S3WorkspaceService workspaceService;
    private final SQSClient sqsClient;
    private final SEFeedApplicationConfig configuration;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final DXRouteService dxRouteService;

    @Inject
    public AppianwayIntegrator(final SEFeedApplicationConfig configuration,
                               final SQSClient sqsClient,
                               final S3WorkspaceService workspaceService,
                               final IntegrationProfileFormatService integrationProfileFormatService,
                               final DXRouteService dxRouteService) {
        this.workspaceService = workspaceService;
        this.sqsClient = sqsClient;
        this.configuration = configuration;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.dxRouteService = dxRouteService;
    }

    public void outbound(String outContent, List<Subscription> subscriptionList, String keyId,
                         com.inttra.mercury.messaging.model.MetaData metaData, Map<String, String> tokens,
                         ProcessRequest processRequest,
                         ContainerEvent containerEvent) {
        List<Integer> ipfs = new ArrayList<>();
        String rootWorkflow = metaData.getRootWorkflowId();
        String fileName = rootWorkflow + "/" + UUID.randomUUID();
        workspaceService.putObject(configuration.getS3WorkspaceConfig().getBucket(),
                fileName,
                outContent);
        tokens.put(TOKEN_FILE_NAME,fileName);
        List<String> subscriptionIds = new ArrayList<>();
        List<String> subscriptionTargets = new ArrayList<>();
        if (subscriptionList != null && !subscriptionList.isEmpty() &&
                (processRequest == null || !processRequest.isProcessWatermillAlone())) {
            processSubscriptions(subscriptionList, keyId, ipfs, rootWorkflow, metaData.getWorkflowId(), fileName, subscriptionIds, subscriptionTargets);
        }

        tokens.put(TOKEN_SUBSCRIPTIONS,subscriptionIds.toString());
        tokens.put(TOKEN_SUBSCRIPTION_TARGETS,subscriptionTargets.toString());
        if (processRequest == null || !processRequest.isDisableWatermillProcessing()) {
            sendToWatermillPublisher(rootWorkflow, metaData.getWorkflowId(), fileName, keyId, ipfs, containerEvent);
        }
    }
    private void processSubscriptions(List<Subscription> subscriptionList, String keyId, List<Integer> ipfs, String rootWorkflow, String workflowId, String fileName, List<String> subscriptionIds, List<String> subscriptionTargets) {
        for (Subscription subscription : subscriptionList) {
            subscriptionIds.add(subscription.getHashKey());
            for (Action action : subscription.getActions()) {
                subscriptionTargets.add(action.getActionType() +"_" + action.getRefId());
                if (action.getActionType().equals(ActionType.EDI) || action.getActionType().equals(ActionType.EDI_WEBHOOK)) {
                    sendSubscription(rootWorkflow, workflowId, fileName, keyId, action, subscription.getHashKey());
                    if (StringUtils.isNotEmpty(action.getRefId()) && StringUtils.isNumeric(action.getRefId())) {
                        ipfs.add(Integer.valueOf(action.getRefId()));
                    }
                }
            }
        }
    }

    private void sendSubscription(String rootWorkflow, String workflowId, String fileName, String ceId, Action action, String subscriptionId) {
        if (action.getRefId() != null) {
            IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatService.getIntegrationProfileFormat(action.getRefId());
            if (integrationProfileFormat != null) {
                MetaData metaData = buildMetaData(rootWorkflow, workflowId, configuration.getS3WorkspaceConfig().getBucket(),
                        fileName,
                        COMPONENT_NAME,
                        CONTEXT_CODE,
                        action.getRefId(),
                        integrationProfileFormat.getFormatId(),
                        integrationProfileFormat.getIntegrationProfileId(),
                        ceId,
                        action.getActionType(),
                        subscriptionId
                );
                log.debug(Json.toJsonString(metaData));
                String queueName = configuration.getSqsDistributorConfig().getQueueUrl();
                if (action.getActionType().equals(ActionType.EDI_WEBHOOK)) {
                    queueName = configuration.getSqsRestDistributorConfig().getQueueUrl();
                }
                sqsClient.sendMessage(queueName, Json.toJsonString(metaData));
                log.info("Message with workflowId:{} sent to {}", rootWorkflow, action.getRefId());
            } else {
                log.info("Message with workflowId:{} could not be sent to target IPF could not be found for IPF Id : {}", rootWorkflow, action.getRefId());
            }
        } else {
            log.info("Message with workflowId:{} could not be sent to target as action ref was null", rootWorkflow);
        }
    }

    private MetaData buildMetaData(String rootWorkflowId, String workflowId, String bucket, String fileName,
                                   String componentName,
                                   String contextCode,
                                   String targetId,
                                   Integer formatId,
                                   Integer ipId,
                                   String containerEventId,
                                   ActionType actionType,
                                   String subscriptionId) {
        HashMap<String, String> map = new HashMap<>();
        map.put(MetaData.Projection.TARGET_ID, targetId);
        map.put(MetaData.Projection.CONTEXT_CODE, contextCode);
        map.put(MetaData.Projection.TARGET_TYPE, "IntegrationProfileFormat");
        map.put(MetaData.Projection.OUTBOUND_INTEGRATION_PROFILE_FORMAT_ID, targetId);
        map.put(MetaData.Projection.OUTBOUND_FORMAT_ID, String.valueOf(formatId));
        map.put(MetaData.Projection.OUTBOUND_INTEGRATION_PROFILE_ID, String.valueOf(ipId));
        map.put(MetaData.Projection.CONTAINER_EVENT_ID, containerEventId);
        map.put(MetaData.Projection.SUBSCRIPTION_ID, subscriptionId);
        if (actionType.equals(ActionType.EDI_WEBHOOK)) {
            map.put(MetaData.Projection.DISTRIBUTOR_REST, "true");
        }

        MetaData metaData = new MetaData();
        metaData.setRootWorkflowId(rootWorkflowId);
        metaData.setWorkflowId(workflowId);
        metaData.setBucket(bucket);
        metaData.setFileName(fileName);
        metaData.setComponent(componentName);
        metaData.setExitStatus(MetaData.EXIT_STATUS_SUCCESS);
        metaData.setProjections(map);
        return metaData;
    }

    public void sendToWatermillPublisher(String rootWorkflow, String workflowId, String fileName, String ceId,
                                         List<Integer> ipfs, ContainerEvent containerEvent) {
        List<String> dxRoutes = dxRouteService.findDXRoutes(ipfs);
        sendtoSQS(rootWorkflow, workflowId, fileName, ceId, dxRoutes, containerEvent);
    }

    private void sendtoSQS(String rootWorkflow, String workflowId, String fileName, String ceId,
                           List<String> dxRoutes, ContainerEvent containerEvent) {
        log.info("Message with rootWorkflow:{} sent to {}", rootWorkflow, "watermill");
        String dxRoutesStr = String.join(",", dxRoutes);
        HashMap<String, String> map = new HashMap<>();
        map.put(MetaData.Projection.CONTEXT_CODE, CONTEXT_CODE);
        map.put(MetaData.Projection.OUTBOUND_FORMAT_ID,
                String.valueOf(configuration.getWatermillPublisherConfig().getFormatId()));
        map.put(MetaData.Projection.CONTAINER_EVENT_ID, ceId);
        if(!Strings.isNullOrEmpty(dxRoutesStr))
            map.put(MetaData.Projection.DX_ROUTES, dxRoutesStr);

        if (containerEvent != null && containerEvent.getContainerEventSubmission() != null) {
               String eventProvider = containerEvent.getContainerEventSubmission().getProvider();
               if (eventProvider != null) {
                   map.put(MetaData.Projection.EVENT_PROVIDER, eventProvider);
               }
        }
        MetaData metaData = new MetaData();
        metaData.setRootWorkflowId(rootWorkflow);
        metaData.setWorkflowId(workflowId);
        metaData.setBucket(configuration.getS3WorkspaceConfig().getBucket());
        metaData.setFileName(fileName);
        metaData.setComponent(COMPONENT_NAME);
        metaData.setExitStatus(MetaData.EXIT_STATUS_SUCCESS);
        metaData.setProjections(map);
        log.info(metaData.toString());
        sqsClient.sendMessage(configuration.getWatermillPublisherConfig().getQueueUrl(), Json.toJsonString(metaData));
    }
}