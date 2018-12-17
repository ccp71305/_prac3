package com.inttra.atlantida.appianway.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.WorkflowAware;
import com.inttra.atlantida.id.IdFactory;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

import static com.inttra.atlantida.appianway.AppianWayConstants.Events.CLOSE_RUN;
import static com.inttra.atlantida.appianway.AppianWayConstants.Events.CLOSE_WORKLOW;
import static com.inttra.atlantida.appianway.AppianWayConstants.Events.RUN_POSTFIX;
import static com.inttra.atlantida.appianway.AppianWayConstants.Events.START_RUN;
import static com.inttra.atlantida.appianway.AppianWayConstants.Events.START_WORKLOW;
import static com.inttra.atlantida.appianway.AppianWayConstants.Events.STATUS_FAILURE;
import static com.inttra.atlantida.appianway.AppianWayConstants.Events.STATUS_SUCCESS;
import static com.inttra.atlantida.appianway.AppianWayConstants.Events.SYSTEM;
import static com.inttra.atlantida.appianway.AppianWayConstants.Token.PICK_UP_QUEUE;

@Singleton
public class EventGenerator {
    private final Clock clock;
    private final IdFactory randomGenerator;
    private final ObjectMapper objectMapper;

    @Inject
    public EventGenerator(final Clock clock, final IdFactory randomGenerator, ObjectMapper objectMapper) {
        this.clock = clock;
        this.randomGenerator = randomGenerator;
        this.objectMapper = objectMapper;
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
                .setEventContentFromJsonString(objectMapper, content)
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .build();
    }

    public Event getStartWorkflowEvent(final WorkflowAware workflowAware, String componentName) {
        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setType(START_WORKLOW)
                .setStartTimestamp(LocalDateTime.now(clock))
                .setStatus(STATUS_SUCCESS)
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
                .setEventContentFromJsonString(objectMapper, content)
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
                .setEventContentFromJsonString(objectMapper, content)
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
                .setEventContentFromJsonString(objectMapper, content)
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
                .setEventContentFromJsonString(objectMapper, content)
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
                randomGenerator.get(),
                LocalDateTime.now(clock));
    }
}
