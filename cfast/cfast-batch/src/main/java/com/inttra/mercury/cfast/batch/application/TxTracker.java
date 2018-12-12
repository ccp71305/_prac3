package com.inttra.mercury.cfast.batch.application;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.appianway.WorkflowAware;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.appianway.event.EventLogger;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.atlantida.queue.DropOffQueue;
import com.inttra.mercury.cfast.batch.infrastructure.configs.AppianWayConfig;
import com.inttra.mercury.cfast.batch.infrastructure.modules.Bindings;

import java.util.Map;

@Singleton
public class TxTracker {
    private final AppianWayConfig appianWayConfig;
    private final EventLogger eventLogger;
    private final IdFactory idFactory;
    private final DropOffQueue dynamoDropOffQueue;

    @Inject
    public TxTracker(AppianWayConfig appianWayConfig, EventLogger eventLogger, IdFactory idFactory,
                     @Bindings.DynamoDropOffQueue DropOffQueue dynamoDropOffQueue) {
        this.appianWayConfig = appianWayConfig;
        this.eventLogger = eventLogger;
        this.idFactory = idFactory;
        this.dynamoDropOffQueue = dynamoDropOffQueue;
    }

    public Event logStartRunEvent(WorkflowAware workflowAware, String pickUpQueue, String messageBody) {
        String runId = idFactory.get();
        return eventLogger.logStartRunEvent(workflowAware, runId, messageBody, pickUpQueue, appianWayConfig.getComponentName());
    }

    public void logFailureCloseEvent(MetaData workflowAware,
                                     Event startRunEvent,
                                     String content,
                                     String error,
                                     int batchSize) {
        Map<String, String> map = Maps.newHashMap();
        map.put(AppianWayConstants.Token.ERROR_MESSAGE, error);
        map.put(AppianWayConstants.Token.UPLOAD_BATCH_SIZE, String.valueOf(batchSize));
        workflowAware.getUploadTrackingId().ifPresent(uploadTrackingId ->
                map.put(AppianWayConstants.Projection.UPLOAD_TRACKING_ID, uploadTrackingId)
        );
        eventLogger.logCloseRunEvent(workflowAware, startRunEvent, content, false, buildTokens(map));
    }

    public void logFileSuccessCloseRun(MetaData workflowAware,
                                       Event startRunEvent,
                                       String content,
                                       int batchSize) {
        Map<String, String> map = Maps.newHashMap();
        map.put(AppianWayConstants.Token.DROP_OFF_QUEUE, dynamoDropOffQueue.toString());
        map.put(AppianWayConstants.Token.UPLOAD_BATCH_SIZE, String.valueOf(batchSize));
        workflowAware.getUploadTrackingId().ifPresent(uploadTrackingId ->
                map.put(AppianWayConstants.Projection.UPLOAD_TRACKING_ID, uploadTrackingId)
        );
        eventLogger.logCloseRunEvent(workflowAware, startRunEvent, content, true, buildTokens(map));
    }

    public void logDynamoSuccessCloseRun(MetaData metaData,
                                         Event startRunEvent,
                                         String content) {
        Map<String, String> map = Maps.newHashMap();
        metaData.getUploadTrackingId().ifPresent(uploadTrackingId ->
                map.put(AppianWayConstants.Projection.UPLOAD_TRACKING_UNIT, uploadTrackingId)
        );
        eventLogger.logCloseRunEvent(metaData, startRunEvent, content, true, buildTokens(map));
    }

    public void logDynamoFailCloseRun(MetaData metaData, Event startRunEvent, String content, String error) {
        Map<String, String> map = Maps.newHashMap();
        map.put(AppianWayConstants.Token.ERROR_MESSAGE, error);
        metaData.getUploadTrackingId().ifPresent(uploadTrackingId ->
                map.put(AppianWayConstants.Projection.UPLOAD_TRACKING_UNIT, uploadTrackingId)
        );
        eventLogger.logCloseRunEvent(metaData, startRunEvent, content, false, buildTokens(map));
    }

    public void logSplitterSuccessCloseWorkflow(WorkflowAware workflowAware) {
        eventLogger.logCloseWorkflowEvent(workflowAware, appianWayConfig.getComponentName(), true);
    }

    public void logSplitterFailCloseWorkflow(WorkflowAware workflowAware) {
        eventLogger.logCloseWorkflowEvent(workflowAware, appianWayConfig.getComponentName(), false);
    }

    public void logStartDynamoWorkflow(WorkflowAware workflow) {
        eventLogger.logStartWorkflowEvent(workflow, appianWayConfig.getComponentName());
    }


    public void logSuccessCloseDynamoWorkflow(WorkflowAware workflow) {
        eventLogger.logCloseWorkflowEvent(workflow, appianWayConfig.getComponentName(), true);
    }

    public void logFailCloseDynamoWorkflow(WorkflowAware workflow) {
        eventLogger.logCloseWorkflowEvent(workflow, appianWayConfig.getComponentName(), false);
    }

    private Map<String, String> buildTokens(Map<String, String> tokens) {
        ImmutableMap.Builder<String, String> mapBuilder = ImmutableMap.builder();
        tokens.forEach((key, value) -> {
            if (value != null && key != null) {
                mapBuilder.put(key, value);
            }
        });
        return mapBuilder.build();
    }
}
