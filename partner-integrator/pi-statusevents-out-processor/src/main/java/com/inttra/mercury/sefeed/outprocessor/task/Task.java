package com.inttra.mercury.sefeed.outprocessor.task;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.common.messaging.RecoverableException;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.task.AbstractTask;
import com.inttra.mercury.common.task.MetaData;
import com.inttra.mercury.common.workspace.S3WorkspaceService;
import com.inttra.mercury.sefeed.config.StatusEventPIApplicationConfig;
import com.inttra.mercury.sefeed.outprocessor.dao.CContainerEvent;
import com.inttra.mercury.sefeed.outprocessor.dao.CSEDao;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.UUID;

@Slf4j
public class Task extends AbstractTask {
    private final CSEDao dao;
    private final S3WorkspaceService workspaceService;
    private final SQSClient sqsClient;
    private final Clock clock;

    @Inject
    public Task(final StatusEventPIApplicationConfig configuration,
                final SQSClient sqsClient,
                final CSEDao dao,
                final S3WorkspaceService workspaceService,
                final Clock clock) {
        super(sqsClient);
        this.dao = dao;
        this.workspaceService = workspaceService;
        this.sqsClient = sqsClient;
        this.clock = clock;
    }

    @Override
    public void process(final Message message,
                        final String pickupQueueUrl) throws RecoverableException {
        CContainerEvent containerEvent = dao.load("24f397c5-60d3-4819-a1b0-0cc8ca700fb2");


        String rootWorkflow = UUID.randomUUID().toString();
        String fileName = UUID.randomUUID().toString();
        workspaceService.putObject("inttra-int-workspace", rootWorkflow + "/"
                + fileName, containerEvent.getMessage());
        MetaData metaData = buildMetaData(rootWorkflow, "inttra-int-workspace", fileName,
                "se-outbound", "contextCode",
                "targetId", "formatId", "ipId"
        );
        sqsClient.sendMessage("https://sqs.us-east-1.amazonaws.com/081020446316/jva001_dev_sqs_ce_enrich_pu",
                metaData.toJsonString());
    }

    public MetaData buildMetaData(String rootWorkflowId, String bucket, String fileName,
                                  String componentName,
                                  String contextCode,
                                  String targetId,
                                  String formatId,
                                  String ipId) {
        HashMap<String, String> map = new HashMap<>();
        map.put("targetId", targetId);
        map.put("contextCode", contextCode);
        map.put("targetType", "IntegrationProfileFormat");
        map.put("outboundIntegrationProfileFormatId", targetId);
        map.put("outboundFormatId", formatId);
        map.put("outboundIntegrationProfileId", ipId);

        MetaData metaData = new MetaData.Builder(
                rootWorkflowId, rootWorkflowId, rootWorkflowId, bucket, fileName, componentName, LocalDateTime.now(clock))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(map)
                .build();
        return metaData;
    }
}

