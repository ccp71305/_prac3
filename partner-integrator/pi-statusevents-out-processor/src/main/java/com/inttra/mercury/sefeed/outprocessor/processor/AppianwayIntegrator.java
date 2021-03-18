package com.inttra.mercury.sefeed.outprocessor.processor;

import com.google.inject.Inject;
import com.inttra.mercury.common.appianway.MetaData;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.common.support.Json;
import com.inttra.mercury.common.workspace.S3WorkspaceService;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationConfig;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Slf4j
public class AppianwayIntegrator {
    private final static String COMPONENT_NAME = "pi-statusevents-out-processor";
    private final static String CONTEXT_CODE = "publishContainerEvent";
    private final S3WorkspaceService workspaceService;
    private final SQSClient sqsClient;
    private final SEFeedApplicationConfig configuration;
    private final IntegrationProfileFormatService integrationProfileFormatService;

    @Inject
    public AppianwayIntegrator(final SEFeedApplicationConfig configuration,
                               final SQSClient sqsClient,
                               final S3WorkspaceService workspaceService,
                               final IntegrationProfileFormatService integrationProfileFormatService) {
        this.workspaceService = workspaceService;
        this.sqsClient = sqsClient;
        this.configuration = configuration;
        this.integrationProfileFormatService = integrationProfileFormatService;
    }

    public void outbound(String outContent, List<Subscription> subscriptionList, String keyId) {
        String rootWorkflow = UUID.randomUUID().toString();
        String fileName = rootWorkflow + "/" + UUID.randomUUID().toString();
        workspaceService.putObject(configuration.getS3WorkspaceConfig().getBucket(),
                fileName,
                outContent);
        for (Subscription subscription : subscriptionList) {
            for(Action action : subscription.getActions()){
                if(action.getActionType().equals(ActionType.EDI) ||  action.getActionType().equals(ActionType.EDI_WEBHOOK))
                    sendSubscription(rootWorkflow, fileName, keyId, action, subscription.getHashKey());
            }
        }
    }

    private void sendSubscription(String rootWorkflow, String fileName,String ceId, Action action , String subscriptionId) {
        log.info("Message with workflowId:{} sent to {}", rootWorkflow, action.getRefId());
        IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatService.getIntegrationProfileFormat(action.getRefId());
        MetaData metaData = buildMetaData(rootWorkflow, configuration.getS3WorkspaceConfig().getBucket(),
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
        if(action.getActionType().equals(ActionType.EDI_WEBHOOK)){
            queueName = configuration.getSqsRestDistributorConfig().getQueueUrl();
        }
        sqsClient.sendMessage(queueName, Json.toJsonString(metaData));
    }

    private MetaData buildMetaData(String rootWorkflowId, String bucket, String fileName,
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
        if(actionType.equals(ActionType.EDI_WEBHOOK)){
            map.put(MetaData.Projection.DISTRIBUTOR_REST, "true" );
        }

        MetaData metaData = new MetaData();
        metaData.setRootWorkflowId(rootWorkflowId);
        metaData.setWorkflowId(rootWorkflowId);
        metaData.setBucket(bucket);
        metaData.setFileName(fileName);
        metaData.setComponent(componentName);
        metaData.setExitStatus(MetaData.EXIT_STATUS_SUCCESS);
        metaData.setProjections(map);
        return metaData;
    }
}
