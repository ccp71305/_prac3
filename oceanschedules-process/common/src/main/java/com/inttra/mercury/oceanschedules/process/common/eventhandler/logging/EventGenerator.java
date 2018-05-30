package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.WorkflowAware;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Code was copied over from AppianWay
 * Creates events for specific topics to be placed on SNS
 */
@Singleton
public class EventGenerator {

    public static final String START_RUN = "startRun";
    public static final String CLOSE_RUN = "closeRun";
    public static final String START_WORKLOW = "startWorkflow";
    public static final String CLOSE_WORKLOW = "closeWorkflow";
    public static final String TRANSFORMATION_SUPPLEMENT_TOKEN = "transformationSupplement";
    public static final String DROP_OFF_QUEUE = "dropOffQueue";
    public static final String NEXT_RETRY_TIME = "nextRetry";
    private static final String PICK_UP_QUEUE = "pickupQueue";
    private static final String SYSTEM = "system";
    private static final String STATUS_SUCCESS = "success";
    private static final String STATUS_FAILURE = "failure";
    private static final String RUN_POSTFIX = "Run";

    private final Clock clock;

    @Inject
    public EventGenerator(final Clock clock) {
        this.clock = clock;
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
                                  final String queueUrl,
                                  final String componentName) {
        final Map<String, String> map = ImmutableMap.of(PICK_UP_QUEUE, queueUrl);
        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setRunTag(componentName + RUN_POSTFIX)
                .setType(START_RUN)
                .setRunId(runId)
                .setEventContentFromJsonString(content)
                .setStartTimestamp(LocalDateTime.now(clock))
                .setTokens(map)
                .build();
    }

    public Event getStartRunEvent(final WorkflowAware workflowAware,
                                  final String runId,
                                  final String content,
                                  final String componentName) {
        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setRunTag(componentName + RUN_POSTFIX)
                .setType(START_RUN)
                .setRunId(runId)
                .setEventContentFromJsonString(content)
                .setStartTimestamp(LocalDateTime.now(clock))
                .build();
    }

    public Event getCloseRunEvent(final WorkflowAware workflowAware,
                                  final Event startRunEvent,
                                  final String runId,
                                  final String content,
                                  final String componentName,
                                  final boolean success,
                                  final Map<String, String> tokens) {

        ImmutableMap.Builder<String, String> mapBuilder = ImmutableMap.builder();
        tokens.forEach((key, value) -> {
            if (value != null && key != null) {
                mapBuilder.put(key, value);
            }
        });

        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setRunTag(componentName + RUN_POSTFIX)
                .setRunId(runId)
                .setType(CLOSE_RUN)
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .setEventContentFromJsonString(content)
                .setStartTimestamp(startRunEvent.getStartTimestamp())
                .setEndTimestamp(LocalDateTime.now(clock))
                .setTokens(mapBuilder.build())
                .build();
    }

    public Event getCloseRunEvent(final WorkflowAware workflowAware,
                                  final Event startRunEvent,
                                  final String content,
                                  final boolean success,
                                  final Map<String, String> tokens) {

        ImmutableMap.Builder<String, String> mapBuilder = ImmutableMap.builder();
        tokens.forEach((key, value) -> {
            if (value != null && key != null) {
                mapBuilder.put(key, value);
            }
        });

        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(startRunEvent.getComponent())
                .setRunTag(startRunEvent.getComponent() + RUN_POSTFIX)
                .setRunId(startRunEvent.getRunId())
                .setType(CLOSE_RUN)
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .setEventContentFromJsonString(content)
                .setStartTimestamp(startRunEvent.getStartTimestamp())
                .setEndTimestamp(LocalDateTime.now(clock))
                .setTokens(mapBuilder.build())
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
