package com.inttra.mercury.rates.batch.infrastructure.appianway;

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

import java.util.Map;

@Singleton
public class TxTracking {
    private final EventLogger eventLogger;
    private final RatesAppianWayConfig appianWayConfig;
    private final IdFactory idFactory;

    @Inject
    public TxTracking(EventLogger eventLogger, RatesAppianWayConfig appianWayConfig, IdFactory idFactory) {
        this.eventLogger = eventLogger;
        this.appianWayConfig = appianWayConfig;
        this.idFactory = idFactory;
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
                map.put(AppianWayConstants.Token.UPLOAD_TRACKING_SUCCESS, uploadTrackingId)
        );
        eventLogger.logCloseRunEvent(metaData, startRunEvent, content, true, buildTokens(map));
    }

    public void logDynamoFailCloseRun(MetaData metaData, Event startRunEvent, String content, String error) {
        Map<String, String> map = Maps.newHashMap();
        map.put(AppianWayConstants.Token.ERROR_MESSAGE, error);
        metaData.getUploadTrackingId().ifPresent(uploadTrackingId ->
                map.put(AppianWayConstants.Token.UPLOAD_TRACKING_FAILURE, uploadTrackingId)
        );
        eventLogger.logCloseRunEvent(metaData, startRunEvent, content, false, buildTokens(map));
    }

    public void logSplitterSuccessCloseWorkflow(com.inttra.atlantida.appianway.WorkflowAware workflowAware) {
        eventLogger.logCloseWorkflowEvent(workflowAware, appianWayConfig.getComponentName(), true);
    }

    public void logSplitterFailCloseWorkflow(com.inttra.atlantida.appianway.WorkflowAware workflowAware) {
        eventLogger.logCloseWorkflowEvent(workflowAware, appianWayConfig.getComponentName(), false);
    }

    public void logStartDynamoWorkflow(com.inttra.atlantida.appianway.WorkflowAware workflow) {
        eventLogger.logStartWorkflowEvent(workflow, appianWayConfig.getComponentName());
    }


    public void logSuccessCloseDynamoWorkflow(com.inttra.atlantida.appianway.WorkflowAware workflow) {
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
