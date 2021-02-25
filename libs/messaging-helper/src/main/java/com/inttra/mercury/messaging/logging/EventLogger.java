package com.inttra.mercury.messaging.logging;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.messaging.model.Annotations;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.WorkflowAware;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Arrays;
import java.util.Map;

import static com.inttra.mercury.messaging.logging.EventGenerator.DROP_OFF_QUEUE;

@Singleton
@Slf4j
public class EventLogger {

    private final EventPublisher eventPublisher;
    private final EventGenerator eventGenerator;

    @Inject
    public EventLogger(final EventPublisher eventPublisher, final EventGenerator eventGenerator) {
        this.eventPublisher = eventPublisher;
        this.eventGenerator = eventGenerator;
    }

    public Event logStartRunEvent(final WorkflowAware workflowAware,
                                  final String runId,
                                  final String content,
                                  final String queueURL,
                                  final String componentName) {
        final Event startRunEvent = eventGenerator.getStartRunEvent(
                workflowAware,
                runId,
                content,
                queueURL,
                componentName);
        eventPublisher.publishEvent(Arrays.asList(startRunEvent));

        log.debug("Published START_RUN_EVENT message: {}", startRunEvent);
        return startRunEvent;
    }

    public Event logStartRunEvent(final WorkflowAware workflowAware,
                                  final String runId,
                                  final String content,
                                  final String componentName) {
        final Event startRunEvent = eventGenerator.getStartRunEvent(
                workflowAware,
                runId,
                content,
                componentName);
        eventPublisher.publishEvent(Arrays.asList(startRunEvent));

        log.debug("Published START_RUN_EVENT message: {}", startRunEvent);
        return startRunEvent;
    }

    public void logCloseRunEvent(final WorkflowAware workflowAware,
                                 final Event startRunEvent,
                                 final String runId,
                                 final String content,
                                 final String queueURL,
                                 final String componentName,
                                 final boolean success) {
        logCloseRunEvent(
                workflowAware,
                startRunEvent,
                runId,
                content,
                componentName,
                success,
                ImmutableMap.of(DROP_OFF_QUEUE, queueURL));
    }

    public void logCloseRunEvent(final WorkflowAware workflowAware,
                                 final Event startRunEvent,
                                 final String content,
                                 final boolean success,
                                 final Map<String, String> tokens) {
        final Event closeRunEvent = eventGenerator.getCloseRunEvent(
                workflowAware,
                startRunEvent,
                content,
                success,
                tokens
        );
        eventPublisher.publishEvent(Arrays.asList(closeRunEvent));
        log.debug("Published CLOSE_RUN_EVENT message: {}", closeRunEvent);
    }

    public void logCloseRunEvent(final WorkflowAware workflowAware,
                                 final Event startRunEvent,
                                 final String runId,
                                 final String content,
                                 final String componentName,
                                 final boolean success,
                                 final Map<String, String> tokens) {
        logCloseRunEvent(workflowAware, startRunEvent, runId, content,
                componentName, success, tokens,null);
    }

    public void logStartWorkflowEvent(final WorkflowAware workflowAware,
                                      final String content,
                                      final String componentName,
                                      final boolean success) {
        final Event startWorkflowEvent = eventGenerator.getStartWorkflowEvent(
                workflowAware,
                content,
                componentName,
                success);
        eventPublisher.publishEvent(Arrays.asList(startWorkflowEvent));

        log.debug("Published START_WORKFLOW_EVENT message: {}", startWorkflowEvent);
    }

    public void logStartWorkflowEvent(final WorkflowAware workflowAware, String componentName) {
        final Event startWorkflowEvent = eventGenerator.getStartWorkflowEvent(
                workflowAware,
                componentName);
        eventPublisher.publishEvent(Arrays.asList(startWorkflowEvent));

        log.debug("Published START_WORKFLOW_EVENT message: {}", startWorkflowEvent);
    }

    public void logCloseWorkflowEvent(final WorkflowAware workflowAware,
                                      final String componentName,
                                      final boolean success) {
        final Event closeWorkflowEvent = eventGenerator.getCloseWorkflowEvent(workflowAware, componentName, success);
        eventPublisher.publishEvent(Arrays.asList(closeWorkflowEvent));

        log.debug("Published CLOSE_WORKFLOW_EVENT message: {}", closeWorkflowEvent);
    }

    public void logCloseRunEvent(final WorkflowAware workflowAware,
                                 final Event startRunEvent,
                                 final String runId,
                                 final String content,
                                 final String componentName,
                                 final boolean success,
                                 final Map<String, String> tokens,
                                 final Annotations annotations) {
        final Event closeRunEvent = eventGenerator.getCloseRunEvent(
                workflowAware,
                startRunEvent,
                runId,
                content,
                componentName,
                success,
                tokens
        );
        closeRunEvent.setAnnotations(annotations);
        eventPublisher.publishEvent(Arrays.asList(closeRunEvent));

        log.debug("Published CLOSE_RUN_EVENT message: {}", closeRunEvent);
    }
}
