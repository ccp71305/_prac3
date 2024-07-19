package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.config.WatermillConfig;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.SOContract;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class TransformerService {

    private AppianWayConfig appianWayConfig;
    private SQSClient sqsClient;
    private S3WorkspaceService s3Service;
    private IntegrationProfileFormatService integrationProfileFormatService;

    private WatermillConfig watermillConfig;

    @Inject
    public TransformerService(AppianWayConfig appianWayConfig, SQSClient sqsClient, S3WorkspaceService s3WorkspaceService,
                              IntegrationProfileFormatService integrationProfileFormatService, WatermillConfig watermillConfig) {
        this.appianWayConfig = appianWayConfig;
        this.sqsClient = sqsClient;
        this.s3Service = s3WorkspaceService;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.watermillConfig = watermillConfig;
    }

    public Map<String, String> sendToTransformer(Object payload,
                                                 List<Action> tranformerActions,
                                                 MetaData metaData,
                                                 Event startEvent,
                                                 Map<String, String> tokenAccumulator,
                                                 BookingState state,
                                                 boolean isSOBooking,
                                                 String subscriptionId) {
        final String s3BucketName = appianWayConfig.getS3WorkSpaceLocation();
        final String workspaceFileName = metaData.getRootWorkflowId() + "/" + UUID.randomUUID().toString();
        String sqsUrl = appianWayConfig.getTransformerSQSUrl();

        metaData.setFileName(workspaceFileName);
        tokenAccumulator.put(EventGenerator.TOKEN_OUTBOUND_JSON_FILE, String.valueOf(workspaceFileName));
        metaData.getProjections().put(MetaData.Projection.CONTEXT_CODE, state.getContextCode());
        metaData.getProjections().put(MetaData.Projection.TARGET_TYPE, "IntegrationProfileFormat");
        // Send to S3
        sendToS3(s3BucketName, workspaceFileName, payload, isSOBooking);
        log.info("transformer Uploaded to bucket: " + s3BucketName + " , fileKey: "
                + workspaceFileName + "for workflowId "+ Booking.getWorkflowId(metaData));

        // Send to Sqs - should never really be greater than 1.
        for (Action action : tranformerActions) {
            metaData.getProjections().put(MetaData.Projection.TARGET_ID, String.valueOf(action.getRefId()));
            tokenAccumulator.put(EventGenerator.TOKEN_INTEGRATION_PROFILE_FORMAT_ID, String.valueOf(action.getRefId()));

            if (isSOBooking) {
                IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatService.getIntegrationProfileFormat(action.getRefId());
                metaData.getProjections().put(MetaData.Projection.OUTBOUND_INTEGRATION_PROFILE_FORMAT_ID, action.getRefId());
                metaData.getProjections().put(MetaData.Projection.OUTBOUND_FORMAT_ID, String.valueOf(integrationProfileFormat.getFormatId()));
                metaData.getProjections().put(MetaData.Projection.OUTBOUND_INTEGRATION_PROFILE_ID, String.valueOf(integrationProfileFormat.getIntegrationProfileId()));
                sendToSqs(metaData, appianWayConfig.getDistributorQueueUrl(), action);
            } else {
                if(action.getActionType().equals(ActionType.EDI_WEBHOOK)){
                    metaData.getProjections().put(MetaData.Projection.DISTRIBUTOR_REST, "true" );
                    metaData.getProjections().put(MetaData.Projection.SUBSCRIPTION_ID, subscriptionId);
                } else {
                    metaData.getProjections().remove(MetaData.Projection.DISTRIBUTOR_REST);
                    metaData.getProjections().remove(MetaData.Projection.SUBSCRIPTION_ID);
                }
                if(isWatermillAperak(action)){
                    sqsUrl = watermillConfig.getAperakWatermillSQS();
                }
                sendToSqs(metaData, sqsUrl, action);
                tokenAccumulator.put(EventGenerator.DROP_OFF_QUEUE,sqsUrl);
            }
        }
        return tokenAccumulator;
    }

    public boolean isWatermillAperak(Action action) {

        return (action.getActionType()==ActionType.APERAK_WATERMILL);
    }

    public void sendToSqs(MetaData metaData,
                          String sqsUrl,
                          Action subscriptionAction) {
        try {
            String metadataStr = Json.toJsonString(metaData);
            log.debug("Send metadata to SQS.");
            log.debug("metadata:" + metadataStr);
            if(subscriptionAction.getActionType() == ActionType.SQS ){
                sqsClient.sendMessage(subscriptionAction.getRefId(), metadataStr);
            } else {
                sqsClient.sendMessage(sqsUrl, metadataStr);
            }

        } catch (Exception ex) {
            throw ex;
        }
    }

    public void sendToS3(String s3BucketName, String workspaceFileName, Object payload, boolean isSOBooking) {
        try {
            String content;
            if (isSOBooking) {
                content = ((SOContract) payload).getXmlPayload();
            } else {
                content = Json.toJsonString(payload);
            }
            s3Service.putObject(s3BucketName, workspaceFileName, content);
        } catch (Exception ex) {
            throw ex;
        }
    }
}
