package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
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

    private BookingConfig bookingConfig;
    private String componentName;
    private SQSClient sqsClient;
    private S3WorkspaceService s3Service;

    @Inject
    public TransformerService(BookingConfig bookingConfig, SQSClient sqsClient, S3WorkspaceService s3WorkspaceService){
        this.bookingConfig = bookingConfig;
        this.componentName = "BookingApp"; // Todo: Remove harcoding.
        this.sqsClient = sqsClient;
        this.s3Service = s3WorkspaceService;
    }

    public void sendToTransformer(Contract contract, List<Action> tranformerEDIActions, String contextCode){

        if(tranformerEDIActions.size() > 0) {
            log.info("send to transformer started.");
            final String rootWorkflowId = UUID.randomUUID().toString();
            final String runId = UUID.randomUUID().toString();

            final String s3BucketName = bookingConfig.getAppianWayConfig().getS3WorkSpaceLocation();
            final String workspaceFileName = rootWorkflowId + "/" + UUID.randomUUID().toString();
            String sqsUrl = bookingConfig.getAppianWayConfig().getTransformerSQSUrl();

            // Send to S3
            sendToS3(s3BucketName, workspaceFileName, contract);
            log.info("Uploaded to bucket: " + s3BucketName + " , fileKey: " + workspaceFileName );


            // Send to Sqs
            tranformerEDIActions.forEach(subscriptionEDIAction ->
                sendToSqs(rootWorkflowId,
                    s3BucketName,
                    workspaceFileName,
                    sqsUrl,
                    contextCode,
                    subscriptionEDIAction));
        }
        else{
            log.info("No transformer subscription actions found.");
        }
    }



    private void sendToSqs(String rootWorkflowId,
                           String s3BucketName,
                           String workspaceFileName,
                           String sqsUrl,
                           String contextCode,
                           Action subscriptionAction){

        try {

            String targetType = SubscriptionHelper.getFormatFromActionType(subscriptionAction.getActionType());

            Map projections = new HashMap<String, String>();
            projections.put(MetaData.Projection.CONTEXT_CODE, contextCode);
            projections.put(MetaData.Projection.TARGET_ID, String.valueOf(subscriptionAction.getRefId()));
            projections.put(MetaData.Projection.TARGET_TYPE, targetType);


            MetaData metadata = MetaData.builder()
                    .messageId(rootWorkflowId)
                    .rootWorkflowId(rootWorkflowId)
                    .parentWorkflowId(rootWorkflowId)
                    .workflowId(rootWorkflowId)
                    .bucket(s3BucketName)
                    .fileName(workspaceFileName)
                    .component(componentName)
                    .timestamp(LocalDateTime.now(Clock.systemUTC()))
                    .projections(projections)
                    .build();

            String metadataStr = Json.toJsonString(metadata);
            log.info("Send metadata to SQS.");
            log.info("metadata:" + metadataStr);
            sqsClient.sendMessage(sqsUrl, metadataStr);
        }
        catch (Exception ex){
            throw  ex;
        }



    }

    private void sendToS3(String s3BucketName,String workspaceFileName,Contract contract){

        try {
            final String content = Json.toJsonString(contract);
            s3Service.putObject(s3BucketName, workspaceFileName, content);
        }
        catch (Exception ex){
            throw ex;
        }
    }
}
