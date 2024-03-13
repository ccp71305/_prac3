package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class WatermillService {

    private SQSClient sqsClient;
    private S3WorkspaceService s3Service;
    private AppianWayConfig appianWayConfig;


    @Inject
    public WatermillService(
            AppianWayConfig appianWayConfig,
            SQSClient sqsClient,
            S3WorkspaceService s3WorkspaceService) {
        this.appianWayConfig = appianWayConfig;
        this.sqsClient = sqsClient;
        this.s3Service = s3WorkspaceService;
    }


     void populateWatermillIdentifiers(MetaData metaData, Map<String, List<Action>> watermillActionMap) {
        if(watermillActionMap != null && !watermillActionMap.isEmpty()){
            Map<String, Set<String>> watermillIdentifiers = new LinkedHashMap<>();
            for(Map.Entry actionEntry : watermillActionMap.entrySet()){

                List<Action> actions = (List<Action>)actionEntry.getValue();
                populateIdentifiersFromActionParam(actions,watermillIdentifiers);

            }
            metaData.setExternalIdentifiers(watermillIdentifiers);
        }
    }

    private static Map<String,Set<String>> populateIdentifiersFromActionParam(List<Action> actions,Map<String,Set<String>> watermillIdentifiers) {
        for(Action action : actions){
            Set<String> formats = Arrays.stream(action.getActionParameters().get(0).getValue().split(",")).collect(Collectors.toSet());;
            if(watermillIdentifiers.containsKey(action.getRefId())){
                watermillIdentifiers.get(action.getRefId()).addAll(formats);
            }else{
                watermillIdentifiers.put(action.getRefId(),formats);
            }
        }
        return watermillIdentifiers;
    }


    void populateExternalIdentifiersForAperak(List<Action> actions, MetaData metaData) {
        if(actions != null && !actions.isEmpty()){
            Map<String,Set<String>> watermillIdentifiers = new LinkedHashMap<>();
            metaData.setExternalIdentifiers(populateIdentifiersFromActionParam(actions,watermillIdentifiers));
        }
    }
    boolean isWatermillSubscription(Subscription subscription) {

        return subscription != null && subscription.getActions().stream().
                anyMatch(action->action.getActionType()==ActionType.SQS && action.getRefId().contains("watermill"));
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

        BookingDetail watermillPayload = BookingDetail.builder().payload(payload).state(detail.getState())
                .enrichedAttributes(EnrichedAttributes.builder()
                        .multiVersionAttributes(MultiVersionAttributes.builder().
                                partyMap((detail.getEnrichedAttributes()!=null
                                        && detail.getEnrichedAttributes().getMultiVersionAttributes()!=null) ?
                                        detail.getEnrichedAttributes().getMultiVersionAttributes().getPartyMap(): Collections.emptyMap())
                                .build())
                        .build())
                .build();

        return watermillPayload;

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