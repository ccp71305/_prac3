package com.inttra.mercury.booking.bridge.common.event;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.bridge.util.Json;
import com.inttra.mercury.messaging.model.Event;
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


    public static final String TOKEN_XLOG_ID = "xlogId";
    public static final String TOKEN_LOCK_STATE = "lockState";
    public static final String TOKEN_ROUTING_STATUS = "routingStatus";
    public static final String TOKEN_IGNORED = "ignored";

    private final Clock clock;

    @Inject
    public EventGenerator() {
        this.clock = Clock.systemUTC();
    }


    public Event getStartRunEvent(final MetaData workflowAware,
                                  final String runId,
                                  final String content,
                                  final String componentName,
                                  final String queueUrl) {

        HashMap tokens = new HashMap<>();
        tokens.put(PICK_UP_QUEUE, queueUrl);


        Event.Builder builder = eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setRunTag(componentName + RUN_POSTFIX)
                .setRunId(runId)
                .setType(START_RUN)
                .setEventContentFromJsonString(content)
                .setPickupMessage(Json.toJsonString(workflowAware))
                .setStartTimestamp(LocalDateTime.now(clock))
                .setTokens(tokens);

            builder.setSubType(Event.SubType.START_WORKFLOW.getName());

            return builder.build();
    }



    private Event.Builder eventFromWorkflowAware(final WorkflowAware workflowAware) {
        return new Event.Builder(
                workflowAware.getWorkflowId(),
                workflowAware.getParentWorkflowId(),
                workflowAware.getRootWorkflowId(),
                UUID.randomUUID().toString(),
                LocalDateTime.now(clock));
    }

    public Event getCloseRunEvent(final MetaData metaData,
                                  final Event.SubType subType,
                                  final String component,
                                  final String runId,
                                  final LocalDateTime startTimestamp,
                                  final boolean success,
                                  final Map<String, String> tokens) {

        ImmutableMap.Builder<String, String> mapBuilder = ImmutableMap.builder();
        tokens.forEach((key, value) -> {
            if (value != null && key != null) {
                mapBuilder.put(key, value);
            }
        });

        Event.Builder builder = eventFromWorkflowAware(metaData)
                .setCategory(SYSTEM)
                .setComponent(component)
                .setRunTag(component + RUN_POSTFIX)
                .setRunId(runId)
                .setType(CLOSE_RUN)
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .setEventContentFromJsonString(metaData.toJsonString())
                .setStartTimestamp(startTimestamp)
                .setEndTimestamp(LocalDateTime.now(clock))
                .setTokens(mapBuilder.build());

        if(subType != null) {
            builder.setSubType(subType.getName());
        }
        return builder.build();
    }
}
