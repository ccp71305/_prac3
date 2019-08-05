package com.inttra.mercury.common.appianway;

import com.google.inject.Inject;
import com.inttra.mercury.common.config.S3Config;
import com.inttra.mercury.common.config.SQSConfig;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.common.support.Json;
import com.inttra.mercury.common.workspace.S3WorkspaceService;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Slf4j
public class AppianwayIntegrator {
    private final S3WorkspaceService workspaceService;
    private final SQSClient sqsClient;
    private final SQSConfig sqsPickupConfig;
    private final S3Config s3WorkspaceConfig;
    private final IntegrationProfileFormatService integrationProfileFormatService;

    @Inject
    public AppianwayIntegrator(final SQSConfig sqsPickupConfig, final S3Config s3WorkspaceConfig,
                               final SQSClient sqsClient,
                               final S3WorkspaceService workspaceService,
                               final IntegrationProfileFormatService integrationProfileFormatService) {
        this.workspaceService = workspaceService;
        this.sqsClient = sqsClient;
        this.sqsPickupConfig = sqsPickupConfig;
        this.s3WorkspaceConfig = s3WorkspaceConfig;
        this.integrationProfileFormatService = integrationProfileFormatService;
    }

    public void outbound(String outContent, List<String> ipfIds, String keyId,
                         String componentName, String contextCode) {
        String rootWorkflow = UUID.randomUUID().toString();
        String fileName = rootWorkflow + "/" + UUID.randomUUID().toString();
        workspaceService.putObject(s3WorkspaceConfig.getBucket(),
                fileName,
                outContent);
        ipfIds.forEach(ipfId -> sendSubscription(rootWorkflow, fileName, ipfId, keyId,
                componentName, contextCode));
    }

    private void sendSubscription(String rootWorkflow, String fileName, String ipfId, String ceId,
                                  String componentName, String contextCode) {
        log.info("Message with workflowId:{} sent to {}", rootWorkflow, ipfId);
        IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatService.getIntegrationProfileFormat(ipfId);
        MetaData metaData = buildMetaData(rootWorkflow, s3WorkspaceConfig.getBucket(),
                fileName,
                componentName,
                contextCode,
                ipfId,
                integrationProfileFormat.getFormatId(),
                integrationProfileFormat.getIntegrationProfileId(),
                ceId
        );
        log.debug(Json.toJsonString(metaData));
        sqsClient.sendMessage(sqsPickupConfig.getQueueUrl(),
                Json.toJsonString(metaData));
    }

    private MetaData buildMetaData(String rootWorkflowId, String bucket, String fileName,
                                   String componentName,
                                   String contextCode,
                                   String targetId,
                                   Integer formatId,
                                   Integer ipId,
                                   String containerEventId) {
        HashMap<String, String> map = new HashMap<>();
        map.put(MetaData.Projection.TARGET_ID, targetId);
        map.put(MetaData.Projection.CONTEXT_CODE, contextCode);
        map.put(MetaData.Projection.TARGET_TYPE, "IntegrationProfileFormat");
        map.put(MetaData.Projection.OUTBOUND_INTEGRATION_PROFILE_FORMAT_ID, targetId);
        map.put(MetaData.Projection.OUTBOUND_FORMAT_ID, String.valueOf(formatId));
        map.put(MetaData.Projection.OUTBOUND_INTEGRATION_PROFILE_ID, String.valueOf(ipId));
        map.put(MetaData.Projection.CONTAINER_EVENT_ID, containerEventId);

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

/*
SQSConfig sqsPickupConfig, S3Config s3WorkspaceConfig
    @JsonProperty
    @NotNull
    @Valid
    private SQSConfig sqsPickupConfig;

    @JsonProperty
    @NotNull
    @Valid
    private S3Config s3WorkspaceConfig;
 */