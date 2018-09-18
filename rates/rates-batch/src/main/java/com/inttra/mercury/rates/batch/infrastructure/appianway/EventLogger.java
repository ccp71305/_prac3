package com.inttra.mercury.rates.batch.infrastructure.appianway;

import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Collections;
import java.util.Map;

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

    Event logStartRunEvent(final WorkflowAware workflowAware,
                           final Map<String, Object> content,
                           final String queueURL) {
        final Event startRunEvent = eventGenerator.getStartRunEvent(
                workflowAware, content, queueURL);
        eventPublisher.publishEvent(Collections.singletonList(startRunEvent));

        log.debug("Published START_RUN_EVENT message: {}", startRunEvent);
        return startRunEvent;
    }

    void logCloseRunEvent(final WorkflowAware workflowAware,
                          final Event startRunEvent,
                          final boolean success,
                          final Map<String, Object> content,
                          final Map<String, String> tokens) {
        final Event closeRunEvent = eventGenerator.getCloseRunEvent(
                workflowAware,
                startRunEvent,
                content,
                success,
                tokens
        );
        eventPublisher.publishEvent(Collections.singletonList(closeRunEvent));
        log.debug("Published CLOSE_RUN_EVENT message: {}", closeRunEvent);
    }

    void logCloseWorkflowEvent(WorkflowAware workflowAware, boolean success) {
        final Event closeWorkflowEvent = eventGenerator.getCloseWorkflowEvent(workflowAware, success);
        eventPublisher.publishEvent(Collections.singletonList(closeWorkflowEvent));

        log.debug("Published CLOSE_WORKFLOW_EVENT message: {}", closeWorkflowEvent);
    }
}

