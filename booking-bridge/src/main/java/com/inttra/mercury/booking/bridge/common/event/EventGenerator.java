package com.inttra.mercury.booking.bridge.common.event;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.bridge.util.Json;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.model.WorkflowAware;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Singleton
public class EventGenerator {


    public static final String TOKEN_DLQ = "dlq";
    private static final String START_RUN = "startRun";
    private static final String CLOSE_RUN = "closeRun";
    private static final String START_WORKLOW = "startWorkflow";
    private static final String CLOSE_WORKLOW = "closeWorkflow";
    public static final String DROP_OFF_QUEUE = "dropOffQueue";
    private static final String PICK_UP_QUEUE = "pickupQueue";
    private static final String SYSTEM = "system";
    private static final String STATUS_SUCCESS = "success";
    private static final String STATUS_FAILURE = "failure";
    private static final String RUN_POSTFIX = "Run";
    
    
    public static final String TOKEN_INTTRA_REFERENCE_NUMBER = "inttraReferenceNumber";
    public static final String TOKEN_XLOG_ID = "xlogId";
    public static final String TOKEN_IS_LEGACY = "isLegacy";
    public static final String TOKEN_LOCK_STATE = "lockState";
    public static final String TOKEN_ROUTING_STATUS = "routingStatus";

    private final Clock clock;

    @Inject
    public EventGenerator() {
        this.clock = Clock.systemUTC();
    }

    public Event getStartWorkflowEvent(final WorkflowAware workflowAware,
                                       final String content,
                                       final String componentName,
                                       final boolean success) {
        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setType(START_WORKLOW)
                .setStartTimestamp(LocalDateTime.now(clock))
                .setEventContentFromJsonString(content)
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .build();
    }

    public Event getCloseWorkflowEvent(final WorkflowAware workflowAware,
                                       final String componentName,
                                       final boolean success) {
        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setType(CLOSE_WORKLOW)
                .setStartTimestamp(LocalDateTime.now(clock))
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .build();
    }
    
    public Event getStartRunEvent(final WorkflowAware workflowAware,
                                  final String runId,
                                  final String content,
                                  final String componentName,
                                  final String queueUrl) {

        HashMap tokens = new HashMap<>();
        tokens.put(PICK_UP_QUEUE, queueUrl);

        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setRunTag(componentName + RUN_POSTFIX)
                .setType(START_RUN)
                .setRunId(runId)
                .setEventContentFromJsonString(content)
                .setStartTimestamp(LocalDateTime.now(clock))
                .setTokens(tokens)
                .build();
    }


    public Event getCloseRunEvent(final Event startRunEvent,
                                  final MetaData metadata,
                                  final boolean success,
                                  final Map<String, String> tokens) {
        return eventFromWorkflowAware(startRunEvent)
                .setCategory(SYSTEM)
                .setComponent(startRunEvent.getComponent())
                .setEventContentFromJsonString(Json.toJsonString(metadata))
                .setRunTag(startRunEvent.getComponent() + RUN_POSTFIX)
                .setRunId(startRunEvent.getRunId())
                .setType(CLOSE_RUN)
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .setStartTimestamp(startRunEvent.getStartTimestamp())
                .setEndTimestamp(LocalDateTime.now(clock))
                .setTokens(tokens)
                .build();
    }


    public Event getCloseRunEvent(final Event startRunEvent,
                                  final String content,
                                  final boolean success,
                                  final Map<String, String> tokens) {
        return eventFromWorkflowAware(startRunEvent)
                .setCategory(SYSTEM)
                .setComponent(startRunEvent.getComponent())
                .setRunTag(startRunEvent.getComponent() + RUN_POSTFIX)
                .setRunId(startRunEvent.getRunId())
                .setType(CLOSE_RUN)
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .setEventContentFromJsonString(content)
                .setStartTimestamp(startRunEvent.getStartTimestamp())
                .setEndTimestamp(LocalDateTime.now(clock))
                .setTokens(tokens)
                .build();
    }


    private Event.Builder eventFromWorkflowAware(final WorkflowAware workflowAware) {
        return new Event.Builder(
                workflowAware.getWorkflowId(),
                workflowAware.getParentWorkflowId(),
                workflowAware.getRootWorkflowId(),
                UUID.randomUUID().toString(),
                LocalDateTime.now(clock));
    }
}
