package com.inttra.mercury.booking.common.event;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.inttra.mercury.booking.common.event.EventGenerator.DROP_OFF_QUEUE;

@Singleton
@Slf4j
public class EventLogger {

    private final EventPublisher eventPublisher;
    private final EventGenerator eventGenerator;
    private final static String componentName = "booking";
    private final Clock clock;
    
    private Map<String, MetaData> workflows = new HashMap();
    
    private Cache metaDataCache = CacheBuilder.newBuilder().maximumSize(30000).expireAfterWrite(30, TimeUnit.SECONDS).build();

    @Inject
    public EventLogger(final EventPublisher eventPublisher, final EventGenerator eventGenerator) {
        this.eventPublisher = eventPublisher;
        this.eventGenerator = eventGenerator;
        this.clock = Clock.systemUTC();
    }

    public Event logStartRunEvent(final MetaData metaData) {
        final Event startRunEvent = eventGenerator.getStartRunEvent(
                metaData,
                UUID.randomUUID().toString(),
                Json.toJsonString(metaData),
                componentName);
        
        eventPublisher.publishEvent(Arrays.asList(startRunEvent));

        log.debug("Published START_RUN_EVENT message: {}", startRunEvent);
        return startRunEvent;
    }

    public void logCloseRunEvent(final MetaData metaData,
                                 final Event startRunEvent,
                                 final boolean success,
                                 final Map<String, String> tokens) {
        final Event closeRunEvent = eventGenerator.getCloseRunEvent(
                metaData,
                startRunEvent,
                Json.toJsonString(metaData),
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
                componentName,
                success);
        
        metaDataCache.put(metaData.getWorkflowId(), metaData);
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
                componentName,
                success);
        eventPublisher.publishEvent(Arrays.asList(startWorkflowEvent));

        log.debug("Published START_WORKFLOW_EVENT message: {}", startWorkflowEvent);
        return newMetaData;
    }

    public void logCloseWorkflowEvent(final MetaData metaData,
                                      final boolean success) {
        final Event closeWorkflowEvent = eventGenerator.getCloseWorkflowEvent(metaData, componentName, success);
        eventPublisher.publishEvent(Arrays.asList(closeWorkflowEvent));

        log.debug("Published CLOSE_WORKFLOW_EVENT message: {}", closeWorkflowEvent);
    }

    private MetaData createMetaData(MetaData metaData) {
        String workflowId = UUID.randomUUID().toString();
        String parentWorkflowId = metaData.getWorkflowId();
        String rootWorkflowId = metaData.getRootWorkflowId();

        return MetaData.builder().workflowId(workflowId).parentWorkflowId(parentWorkflowId)
                .rootWorkflowId(rootWorkflowId).bucket(metaData.getBucket()).fileName(metaData.getFileName())
                .component(componentName).timestamp(LocalDateTime.now(clock))
                .projections(metaData.getProjections())
                .build();
    }

    private MetaData buildInitialMetaData() {
        final String rootWorkflowId = UUID.randomUUID().toString();
        return MetaData.builder()
                .rootWorkflowId(rootWorkflowId)
                .parentWorkflowId(rootWorkflowId)
                .workflowId(rootWorkflowId)
                .component(componentName)
                .timestamp(LocalDateTime.now(clock))
                .build();
    }
}
