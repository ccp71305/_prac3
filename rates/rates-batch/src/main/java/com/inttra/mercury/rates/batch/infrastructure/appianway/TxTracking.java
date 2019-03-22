package com.inttra.mercury.rates.batch.infrastructure.appianway;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Singleton
public class TxTracking {
    private final EventLogger eventLogger;
    private final RatesAppianWayConfig appianWayConfig;
    private final IdFactory idFactory;
    private final Clock clock;
    private final ObjectMapper objectMapper;

    @Inject
    public TxTracking(EventLogger eventLogger,
                      RatesAppianWayConfig appianWayConfig,
                      IdFactory idFactory,
                      Clock clock, ObjectMapper objectMapper) {
        this.eventLogger = eventLogger;
        this.appianWayConfig = appianWayConfig;
        this.idFactory = idFactory;
        this.clock = clock;
        this.objectMapper = objectMapper;
    }

    public Event logStartRunEvent(WorkflowAware workflowAware, String pickUpQueue, String messageBody) {
        String runId = idFactory.get();
        return eventLogger.logStartRunEvent(workflowAware, runId, messageBody, pickUpQueue, appianWayConfig.getComponentName());
    }

    public void logFailureCloseEvent(MetaData metaData,
                                     Event startRunEvent,
                                     String error,
                                     int batchSize) {
        Map<String, String> map = Maps.newHashMap();
        map.put(AppianWayConstants.Token.ERROR_MESSAGE, error);
        map.put(AppianWayConstants.Token.UPLOAD_BATCH_SIZE, String.valueOf(batchSize));
        metaData.getUploadTrackingId().ifPresent(uploadTrackingId ->
                map.put(AppianWayConstants.Projection.UPLOAD_TRACKING_ID, uploadTrackingId)
        );
        MetaData errorMetaData = buildErrorMetaData(metaData);
        String content = getContent(errorMetaData);
        eventLogger.logCloseRunEvent(errorMetaData, startRunEvent, content, false, buildTokens(map));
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

    public void logDynamoFailCloseRun(MetaData metaData, Event startRunEvent, String error) {
        Map<String, String> map = Maps.newHashMap();
        map.put(AppianWayConstants.Token.ERROR_MESSAGE, error);
        metaData.getUploadTrackingId().ifPresent(uploadTrackingId ->
                map.put(AppianWayConstants.Token.UPLOAD_TRACKING_FAILURE, uploadTrackingId)
        );
        MetaData errorMetaData = buildErrorMetaData(metaData);
        String content = getContent(errorMetaData);
        eventLogger.logCloseRunEvent(errorMetaData, startRunEvent, content, false, buildTokens(map));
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

    private MetaData buildErrorMetaData(MetaData metaData) {
        return new MetaData.Builder(metaData.getWorkflowId(), metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                null, null, // skipping error log as rates are not part of AW platform
                appianWayConfig.getComponentName(), LocalDateTime.now(clock))
                .setProjections(metaData.getProjections())
                .setExitStatus(AppianWayConstants.Events.STATUS_FAILURE)
                .build();
    }

    private String getContent(MetaData errorMetaData) {
        try {
            return objectMapper.writeValueAsString(errorMetaData);
        } catch (Exception ex) {
            log.error("Failed serializing to json.", ex);
            return "{}";
        }
    }
}
