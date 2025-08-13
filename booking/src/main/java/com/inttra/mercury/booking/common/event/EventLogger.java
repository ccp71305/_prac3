package com.inttra.mercury.booking.common.event;

import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Singleton
@Slf4j
public class EventLogger {

    private final EventPublisher eventPublisher;
    private final EventGenerator eventGenerator;
    private final AppianWayConfig appianWayConfig;
    private final static String COMPONENT_NAME = "booking";
    private final Clock clock;
    
    private Map<String, MetaData> workflows = new HashMap();
    
    @Inject
    public EventLogger(final EventPublisher eventPublisher, 
                       final EventGenerator eventGenerator,
                       final AppianWayConfig appianWayConfig) {
        this.eventPublisher = eventPublisher;
        this.eventGenerator = eventGenerator;
        this.appianWayConfig = appianWayConfig;
        this.clock = Clock.systemUTC();
    }

    public Event logStartRunEvent(final MetaData metaData, final String componentSuffix) {
        final Event startRunEvent = eventGenerator.getStartRunEvent(
                metaData,
                UUID.randomUUID().toString(),
                Json.toJsonString(metaData),
                COMPONENT_NAME + componentSuffix,
                appianWayConfig.getInQueueUrl());

        startRunEvent.getTokens().put("pickupQueue", appianWayConfig.getInQueueUrl());
        
        eventPublisher.publishEvent(Arrays.asList(startRunEvent));

        log.debug("Published START_RUN_EVENT message: {}", startRunEvent);
        return startRunEvent;
    }

    public void logCloseRunEvent(final Event startRunEvent,
                                 final MetaData metadata,
                                 final boolean success,
                                 final Map<String, String> tokens) {
        final Event closeRunEvent = eventGenerator.getCloseRunEvent(
                startRunEvent,
                metadata,
                success,
                tokens
        );
        eventPublisher.publishEvent(Arrays.asList(closeRunEvent));
        log.debug("Published CLOSE_RUN_EVENT message: {}", closeRunEvent);
    }

    public MetaData logStartRootWorkflowEvent(final boolean success) {
        MetaData metaData = buildInitialMetaData();
        
        final Event startWorkflowEvent = eventGenerator.getStartWorkflowEvent(
                metaData,
                Json.toJsonString(metaData),
                COMPONENT_NAME,
                success);
        
        eventPublisher.publishEvent(Arrays.asList(startWorkflowEvent));

        log.debug("Published START_WORKFLOW_EVENT message: {}", startWorkflowEvent);
        return metaData;
    }


    public MetaData logStartSubWorkflowEvent(final MetaData metaData,
                                      final boolean success) {
        
        MetaData newMetaData = createMetaData(metaData);
        
        final Event startWorkflowEvent = eventGenerator.getStartWorkflowEvent(
                metaData,
                Json.toJsonString(metaData),
                COMPONENT_NAME,
                success);
        eventPublisher.publishEvent(Arrays.asList(startWorkflowEvent));

        log.debug("Published START_WORKFLOW_EVENT message: {}", startWorkflowEvent);
        return newMetaData;
    }

    public void logCloseWorkflowEvent(final MetaData metaData,
                                      final boolean success) {
        final Event closeWorkflowEvent = eventGenerator.getCloseWorkflowEvent(metaData, COMPONENT_NAME, success);
        eventPublisher.publishEvent(Arrays.asList(closeWorkflowEvent));

        log.debug("Published CLOSE_WORKFLOW_EVENT message: {}", closeWorkflowEvent);
    }

    public MetaData createMetaData(MetaData metaData) {
        String workflowId = UUID.randomUUID().toString();
        String parentWorkflowId = metaData.getWorkflowId();
        String rootWorkflowId = metaData.getRootWorkflowId();

        return MetaData.builder().workflowId(workflowId).parentWorkflowId(parentWorkflowId)
                .rootWorkflowId(rootWorkflowId).bucket(metaData.getBucket()).fileName(metaData.getFileName())
                .component(COMPONENT_NAME).timestamp(LocalDateTime.now(clock))
                .projections(metaData.getProjections())
                .build();
    }

    public MetaData buildInitialMetaData() {
        final String rootWorkflowId = UUID.randomUUID().toString();
        return buildInitialMetaData(rootWorkflowId, rootWorkflowId, rootWorkflowId);
    }
    
    public MetaData buildInitialMetaData(String rootWorkflowId, String parentWorkflowId, String workflowId) {
        MetaData metaData = MetaData.builder()
                .rootWorkflowId(rootWorkflowId)
                .parentWorkflowId(parentWorkflowId)
                .workflowId(workflowId)
                .bucket(appianWayConfig.getS3WorkSpaceLocation())
                .component(COMPONENT_NAME)
                .timestamp(LocalDateTime.now(clock))
                .build();
        
        // This is so lombok doesn't set projections to an immutable emptylist!!! 
        metaData.setProjections(new HashMap<>());
        return metaData;
    }

    public Event logStartRunEventWithMessage(final MetaData metaData, final String componentSuffix) {
        final Event startRunEvent = eventGenerator.getStartRunEvent(
                metaData,
                UUID.randomUUID().toString(),
                Json.toJsonString(metaData),
                COMPONENT_NAME + componentSuffix,
                appianWayConfig.getInQueueUrl());

        startRunEvent.getTokens().put("pickupQueue", appianWayConfig.getInQueueUrl());
        startRunEvent.getTokens().put("pickupMessage", Json.toJsonString(metaData));

        eventPublisher.publishEvent(Arrays.asList(startRunEvent));

        log.debug("Published START_RUN_EVENT message: {}", startRunEvent);
        return startRunEvent;
    }
}
