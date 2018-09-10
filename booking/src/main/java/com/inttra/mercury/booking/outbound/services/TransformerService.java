package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionHelper;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.inject.Inject;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TransformerService {

    private AppianWayConfig appianWayConfig;
    private SQSClient sqsClient;
    private S3WorkspaceService s3Service;

    @Inject
    public TransformerService(AppianWayConfig appianWayConfig, SQSClient sqsClient, S3WorkspaceService s3WorkspaceService) {
        this.appianWayConfig = appianWayConfig;
        this.sqsClient = sqsClient;
        this.s3Service = s3WorkspaceService;
    }

    public Map<String, String> sendToTransformer(Object payload,
                                                 List<Action> tranformerEDIActions,
                                                 MetaData metaData,
                                                 Event startEvent,
                                                 Map<String, String> tokenAccumulator,
                                                 BookingState state) {
        log.info("send to transformer started.");
        final String s3BucketName = appianWayConfig.getS3WorkSpaceLocation();
        final String workspaceFileName = metaData.getRootWorkflowId() + "/" + UUID.randomUUID().toString();
        String sqsUrl = appianWayConfig.getTransformerSQSUrl();

        metaData.setFileName(workspaceFileName);
        tokenAccumulator.put(EventGenerator.TOKEN_OUTBOUND_JSON_FILE, String.valueOf(workspaceFileName));
        metaData.getProjections().put(MetaData.Projection.CONTEXT_CODE, state.getContextCode());
        metaData.getProjections().put(MetaData.Projection.TARGET_TYPE, "IntegrationProfileFormat");
        metaData.setBucket(s3BucketName);
        // Send to S3
        sendToS3(s3BucketName, workspaceFileName, payload);
        log.info("Uploaded to bucket: " + s3BucketName + " , fileKey: " + workspaceFileName);

        // Send to Sqs - should never really be greater than 1. 
        for (Action action : tranformerEDIActions) {
            metaData.getProjections().put(MetaData.Projection.TARGET_ID, String.valueOf(action.getRefId()));
            tokenAccumulator.put(EventGenerator.TOKEN_INTEGRATION_PROFILE_FORMAT_ID, String.valueOf(action.getRefId()));
            sendToSqs(metaData, sqsUrl, action);
        }
        
        return tokenAccumulator;
    }

    private void sendToSqs(MetaData metaData,
                           String sqsUrl,
                           Action subscriptionAction) {
        try {
            String metadataStr = Json.toJsonString(metaData);
            log.info("Send metadata to SQS.");
            log.info("metadata:" + metadataStr);
            sqsClient.sendMessage(sqsUrl, metadataStr);
        } catch (Exception ex) {
            throw ex;
        }
    }

    private void sendToS3(String s3BucketName, String workspaceFileName, Object payload) {
        try {
            final String content = Json.toJsonString(payload);
            s3Service.putObject(s3BucketName, workspaceFileName, content);
        } catch (Exception ex) {
            throw ex;
        }
    }
}
