package com.inttra.mercury.sefeed.outprocessor.task;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.common.messaging.RecoverableException;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.support.Json;
import com.inttra.mercury.common.task.AbstractTask;
import com.inttra.mercury.common.workspace.S3WorkspaceService;
import com.inttra.mercury.sefeed.outprocessor.config.StatusEventPIApplicationConfig;
import com.inttra.mercury.sefeed.outprocessor.dao.CContainerEvent;
import com.inttra.mercury.sefeed.outprocessor.dao.CSEDao;
import com.inttra.mercury.sefeed.outprocessor.services.SubscriptionService;
import com.inttra.mercury.sefeed.outprocessor.services.SupplementationService;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class Task extends AbstractTask {
    private final CSEDao dao;
    private final S3WorkspaceService workspaceService;
    private final SQSClient sqsClient;
    private final Clock clock;
    private final StatusEventPIApplicationConfig configuration;
    private final SubscriptionService subscriptionService;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final SupplementationService supplementationService;

    @Inject
    public Task(final StatusEventPIApplicationConfig configuration,
                final SQSClient sqsClient,
                final CSEDao dao,
                final S3WorkspaceService workspaceService,
                final Clock clock,
                final SubscriptionService subscriptionService,
                final IntegrationProfileFormatService integrationProfileFormatService,
                final SupplementationService supplementationService) {
        super(sqsClient);
        this.dao = dao;
        this.workspaceService = workspaceService;
        this.sqsClient = sqsClient;
        this.clock = clock;
        this.configuration = configuration;
        this.subscriptionService = subscriptionService;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.supplementationService = supplementationService;
    }

    @Override
    public void process(final Message message,
                        final String pickupQueueUrl) throws RecoverableException {
        ObjectMapper objectMapper = Utils.newObjectMapper();
        SNSEvent.SNS snsMessage = Utils.fromJson(objectMapper, message.getBody(), SNSEvent.SNS.class);
        DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = Utils.fromJson(objectMapper, snsMessage.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
        Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
        if (!keys.keySet().containsAll(Arrays.asList("id"))) {
            throw new RuntimeException("id key not found.");
        }
        String id = keys.get("id").getS();
        processMessage(id);
    }

    private void processMessage(String keyId) {
        log.info("Processing SE message with id :" + keyId);
        CContainerEvent containerEvent = dao.load(keyId);
        log.info("Message received from data store.");
        ExportSEPartInt se = null;
        try {
            se = Utils.unmarshalPayloadToObject(
                    containerEvent.getMessage(), ExportSEPartInt.class,
                    "com.inttra.mercury.common.schema.visibility.export.v1");
            log.info("Message unmarshelled to ExportSEPartInt.class");
            supplementationService.SupplementStatusEventsExport(se);
            log.info("Supplementation completed");
        } catch (Exception e) {
            log.error("Error while processing status event for key :" + keyId , e);
            throw new RuntimeException("Error in unmarshalPayloadToObject", e);
        }

        List<String> ipfIds = subscriptionService.getSubscriptionList(se);
        if (ipfIds != null && !ipfIds.isEmpty()) {
            //transform()
            String rootWorkflow = UUID.randomUUID().toString();
            String fileName = rootWorkflow + "/" + UUID.randomUUID().toString();
            workspaceService.putObject(configuration.getS3WorkspaceConfig().getBucket(),
                    fileName,
                    containerEvent.getMessage());
            for (String ipfId : ipfIds) {
                log.info("Message with workflowId:{} sent to {}", rootWorkflow, ipfId);
                sendSubscription(rootWorkflow, fileName, ipfId, keyId);
            }
        }
    }

    private void sendSubscription(String rootWorkflow, String fileName, String ipfId, String ceId) {
        IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatService.getIntegrationProfileFormat(ipfId);
        MetaData metaData = buildMetaData(rootWorkflow, configuration.getS3WorkspaceConfig().getBucket(),
                fileName,
                "pi-statusevents-out-processor",
                "publishContainerEvent",
                ipfId,
                integrationProfileFormat.getFormatId(),
                integrationProfileFormat.getIntegrationProfileId(),
                ceId
        );
        log.debug(Json.toJsonString(metaData));
        sqsClient.sendMessage(configuration.getSqsDestinationConfig().getQueueUrl(),
                Json.toJsonString(metaData));
    }

    public MetaData buildMetaData(String rootWorkflowId, String bucket, String fileName,
                                  String componentName,
                                  String contextCode,
                                  String targetId,
                                  Integer formatId,
                                  Integer ipId,
                                  String ceId) {
        HashMap<String, String> map = new HashMap<>();
        map.put("targetId", targetId);
        map.put("contextCode", contextCode);
        map.put("targetType", "IntegrationProfileFormat");
        map.put("outboundIntegrationProfileFormatId", targetId);
        map.put("outboundFormatId", String.valueOf(formatId));
        map.put("outboundIntegrationProfileId", String.valueOf(ipId));
        map.put("ceId", ceId);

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