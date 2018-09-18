package com.inttra.mercury.rates.batch.infrastructure.appianway;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

@Singleton
public class EventGenerator {

    private static final String START_RUN = "startRun";
    private static final String CLOSE_RUN = "closeRun";
    private static final String CLOSE_WORKLOW = "closeWorkflow";
    private static final String PICK_UP_QUEUE = "pickupQueue";
    public static final String DROP_OFF_QUEUE = "dropOffQueue";
    public static final String LOG_LOCATION = "logLocation";
    private static final String SYSTEM = "system";
    private static final String STATUS_SUCCESS = "success";
    private static final String STATUS_FAILURE = "failure";
    private static final String RUN_POSTFIX = "Run";

    private final Clock clock;
    private final UniqueIdFactory idGenerator;
    private final String componentName;

    @Inject
    public EventGenerator(RatesAppianWayConfig config, final Clock clock, final UniqueIdFactory idGenerator) {
        componentName = config.getComponentName();
        this.clock = clock;
        this.idGenerator = idGenerator;
    }

    Event getCloseWorkflowEvent(final WorkflowAware workflowAware,
                                final boolean success) {
        return eventFromWorkflowAware(workflowAware)
                .category(SYSTEM)
                .component(componentName)
                .type(CLOSE_WORKLOW)
                .startTimestamp(LocalDateTime.now(clock))
                .status(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .build();
    }


    Event getStartRunEvent(final WorkflowAware workflowAware,
                           final Map<String, Object> content,
                           final String queueUrl) {
        final Map<String, String> map = ImmutableMap.of(PICK_UP_QUEUE, queueUrl);
        return eventFromWorkflowAware(workflowAware)
                .category(SYSTEM)
                .component(componentName)
                .runTag(componentName + RUN_POSTFIX)
                .type(START_RUN)
                .runId(idGenerator.createUniqueId())
                .eventContent(content)
                .startTimestamp(LocalDateTime.now(clock))
                .tokens(map)
                .build();
    }

    Event getCloseRunEvent(final WorkflowAware workflowAware,
                           final Event startRunEvent,
                           final Map<String, Object> content,
                           final boolean success,
                           final Map<String, String> tokens) {

        return eventFromWorkflowAware(workflowAware)
                .category(SYSTEM)
                .component(startRunEvent.getComponent())
                .runTag(startRunEvent.getComponent() + RUN_POSTFIX)
                .runId(startRunEvent.getRunId())
                .type(CLOSE_RUN)
                .status(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .eventContent(content)
                .startTimestamp(startRunEvent.getStartTimestamp())
                .endTimestamp(LocalDateTime.now(clock))
                .tokens(tokens)
                .build();
    }


    private Event.EventBuilder eventFromWorkflowAware(final WorkflowAware workflowAware) {
        return Event.builder()
                .workflowId(workflowAware.getWorkflowId())
                .parentWorkflowId(workflowAware.getParentWorkflowId())
                .rootWorkflowId(workflowAware.getRootWorkflowId())
                .eventId(idGenerator.createUniqueId())
                .timestamp(LocalDateTime.now(clock));
    }
}
