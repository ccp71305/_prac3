package com.inttra.mercury.rates.batch.infrastructure.appianway;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.rates.batch.infrastructure.utils.JsonConverter;

import java.util.List;

@Singleton
public class SimpleTxTracking {
    private static final String DELIMITER = ", ";

    private final TxTracking txTracking;
    private final JsonConverter jsonConverter;
    private final RatesAppianWayConfig appianWayConfig;
    private final IdFactory idFactory;

    @Inject
    SimpleTxTracking(TxTracking txTracking, JsonConverter jsonConverter,
                     RatesAppianWayConfig appianWayConfig, IdFactory idFactory) {
        this.txTracking = txTracking;
        this.jsonConverter = jsonConverter;
        this.appianWayConfig = appianWayConfig;
        this.idFactory = idFactory;
    }

    public MetaData onSuccess(MetaData workflow) {
        MetaData dynamoMetadata = new MetaData.Builder(workflow)
                .setWorkflowId(idFactory.get())
                .setParentWorkflowId(workflow.getWorkflowId())
                .setComponent(appianWayConfig.getComponentName())
                .setExitStatus(AppianWayConstants.Events.STATUS_SUCCESS)
                .build();
        txTracking.logStartDynamoWorkflow(dynamoMetadata);
        return dynamoMetadata;
    }

    public void onError(MetaData workflow, List<String> errors) {
        MetaData dynamoMetadata = new MetaData.Builder(workflow)
                .setWorkflowId(idFactory.get())
                .setParentWorkflowId(workflow.getWorkflowId())
                .setComponent(appianWayConfig.getComponentName())
                .setExitStatus(AppianWayConstants.Events.STATUS_FAILURE)
                .build();
        txTracking.logStartDynamoWorkflow(dynamoMetadata);
        String metaDataJson = jsonConverter.toJson(dynamoMetadata);
        String pickUpQueue = workflow.getProjections().getOrDefault(AppianWayConstants.Token.PICK_UP_QUEUE, "");
        Event startRunEvent = txTracking.logStartRunEvent(dynamoMetadata, pickUpQueue, metaDataJson);
        txTracking.logFailCloseDynamoWorkflow(dynamoMetadata);
        txTracking.logDynamoFailCloseRun(dynamoMetadata, startRunEvent, String.join(DELIMITER, errors));
    }
}
