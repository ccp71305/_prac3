package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
public class WatermillService {

    private SQSClient sqsClient;
    private S3WorkspaceService s3Service;
    private AppianWayConfig appianWayConfig;
    private NetworkParticipantService participantService;


    @Inject
    public WatermillService(
            AppianWayConfig appianWayConfig,
            SQSClient sqsClient,
            S3WorkspaceService s3WorkspaceService,
            NetworkParticipantService participantService) {
        this.appianWayConfig = appianWayConfig;
        this.sqsClient = sqsClient;
        this.s3Service = s3WorkspaceService;
        this.participantService = participantService;
    }

    public Map<String, String> sendToWatermill(Contract payload,
                                               List<Action> actions,
                                               MetaData metaData,
                                               Map<String, String> tokenAccumulator,
                                               BookingDetail detail) {


        final String s3BucketName = appianWayConfig.getS3WorkSpaceLocation();
        final String workspaceFileName = "watermill_"+metaData.getRootWorkflowId() + "/" + UUID.randomUUID();

        metaData.setFileName(workspaceFileName);
        tokenAccumulator.put(EventGenerator.TOKEN_OUTBOUND_JSON_FILE, workspaceFileName);
        metaData.getProjections().put(MetaData.Projection.CONTEXT_CODE, payload.getBookingStateValue().getContextCode());
        metaData.getProjections().put(MetaData.Projection.TARGET_TYPE, "Watermill_SQS");

        // Send to S3
        sendToS3(s3BucketName, workspaceFileName, createWatermillPayload(payload,detail));
        log.info("Uploaded watermill payload" +
                " to bucket  " + s3BucketName + " , fileKey: " + workspaceFileName +
                "for workflowId : "+ Booking.getWorkflowId(metaData));

        // Send to Sqs - should never really be greater than 1.
        for (Action action : actions) {
            metaData.getProjections().put(MetaData.Projection.TARGET_ID, String.valueOf(action.getRefId()));
            tokenAccumulator.put(EventGenerator.TOKEN_INTEGRATION_PROFILE_FORMAT_ID, String.valueOf(action.getRefId()));
            metaData.getProjections().remove(MetaData.Projection.DISTRIBUTOR_REST);
            metaData.getProjections().remove(MetaData.Projection.SUBSCRIPTION_ID);
            sendToSqs(metaData, action);
            tokenAccumulator.put(EventGenerator.DROP_OFF_QUEUE,action.getRefId());

        }
        return tokenAccumulator;
    }

    public BookingDetail createWatermillPayload(Contract payload, BookingDetail detail) {
        Optional<NetworkParticipant> carrierParticipant = participantService.getByInttraCompanyId(detail.getCarrierId());
        return BookingDetail.builder().payload(payload).state(detail.getState())
                .enrichedAttributes(EnrichedAttributes.builder()
                        .multiVersionAttributes(MultiVersionAttributes.builder().
                                partyMap((detail.getEnrichedAttributes() != null
                                        && detail.getEnrichedAttributes().getMultiVersionAttributes() != null) ?
                                        detail.getEnrichedAttributes().getMultiVersionAttributes().getPartyMap() : Collections.emptyMap())
                                .build())
                        .build())
                .carrierId(detail.getCarrierId())
                .carrierName(detail.getCarrierName() != null ? detail.getCarrierName() : carrierParticipant.map(NetworkParticipant::getName).orElse(null))
                .carrierScac(detail.getCarrierScac() != null ? detail.getCarrierScac() : carrierParticipant.map(NetworkParticipant::getScacCode).orElse(null))
                .build();
    }

    public void sendToS3(String s3BucketName, String workspaceFileName, Object payload) {
        try {
            s3Service.putObject(s3BucketName, workspaceFileName, Json.toJsonString(payload));
        } catch (Exception ex) {
            log.error("Exception while calling S3 putObject for watermill file "+workspaceFileName,ex);
            throw ex;
        }
    }

    public void sendToSqs(MetaData metaData,Action subscriptionAction) {
        try {
            String metadataStr = Json.toJsonString(metaData);
            if(subscriptionAction.getActionType() == ActionType.SQS ){
                sqsClient.sendMessage(subscriptionAction.getRefId(), metadataStr);
                log.info("Watermill metadata sent to sqs "+subscriptionAction.getRefId()+
                        " for workflowId : "+ Booking.getWorkflowId(metaData));
            }
        } catch (Exception ex) {
            log.error("Exception while sending to watermill SQS "+subscriptionAction.getRefId()+
                    " for workflowId : "+ Booking.getWorkflowId(metaData),ex);
            throw ex;
        }
    }

}