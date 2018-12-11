package com.inttra.mercury.cfast.batch.application;

import com.google.common.collect.ImmutableMap;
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

    public void logFailureCloseEvent(WorkflowAware workflowAware,
                                     Event startRunEvent,
                                     String content,
                                     String error,
                                     int batchSize) {
        eventLogger.logCloseRunEvent(workflowAware, startRunEvent, content, false,
                ImmutableMap.of(AppianWayConstants.Token.BATCH_SIZE, String.valueOf(batchSize),
                        AppianWayConstants.Token.ERROR_MESSAGE, error));
    }

    public void logFileSuccessCloseRun(WorkflowAware workflowAware,
                                       Event startRunEvent,
                                       String content,
                                       int batchSize) {
        eventLogger.logCloseRunEvent(workflowAware, startRunEvent, content, true,
                ImmutableMap.of(AppianWayConstants.Token.DROP_OFF_QUEUE, dynamoDropOffQueue.toString(),
                        AppianWayConstants.Token.BATCH_SIZE, String.valueOf(batchSize)));
    }

    public void logDynamoSuccessCloseRun(WorkflowAware workflowAware,
                                       Event startRunEvent,
                                       String content) {
        eventLogger.logCloseRunEvent(workflowAware, startRunEvent, content, true, ImmutableMap.of());
    }

    public void logDynamoFailCloseRun(MetaData metaData, Event startRunEvent, String content, String error) {
        eventLogger.logCloseRunEvent(metaData, startRunEvent, content, false,
                ImmutableMap.of(AppianWayConstants.Token.ERROR_MESSAGE, error));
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
}
