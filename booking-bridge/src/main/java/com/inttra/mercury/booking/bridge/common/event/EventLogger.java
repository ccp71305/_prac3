package com.inttra.mercury.booking.bridge.common.event;

import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.util.Json;
import com.inttra.mercury.messaging.model.MetaData;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Singleton
@Slf4j
public class EventLogger {

    private final EventPublisher eventPublisher;
    private final EventGenerator eventGenerator;
    private final BookingBridgeConfig bookingBridgeConfig;
    private final static String componentName = "booking-bridge";
    private final Clock clock;
    
    private Map<String, MetaData> workflows = new HashMap();
    
    @Inject
    public EventLogger(final EventPublisher eventPublisher, 
                       final EventGenerator eventGenerator,
                       final BookingBridgeConfig bookingBridgeConfig) {
        this.eventPublisher = eventPublisher;
        this.eventGenerator = eventGenerator;
        this.bookingBridgeConfig = bookingBridgeConfig;
        this.clock = Clock.systemUTC();
    }

    public Event logStartRunEvent(final MetaData metaData, final String componentSuffix) {
        final Event startRunEvent = eventGenerator.getStartRunEvent(
                metaData,
                UUID.randomUUID().toString(),
                Json.toJsonString(metaData),
                componentName + componentSuffix,
                bookingBridgeConfig.getInQueueUrl());

        startRunEvent.getTokens().put("pickupQueue", bookingBridgeConfig.getInQueueUrl());
        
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


    public void logCloseWorkflowEvent(final MetaData metaData,
                                      final boolean success) {
        final Event closeWorkflowEvent = eventGenerator.getCloseWorkflowEvent(metaData, componentName, success);
        eventPublisher.publishEvent(Arrays.asList(closeWorkflowEvent));

        log.debug("Published CLOSE_WORKFLOW_EVENT message: {}", closeWorkflowEvent);
    }




    public Event logStartRunEventWithMessage(final MetaData metaData, final String componentSuffix) {
        final Event startRunEvent = eventGenerator.getStartRunEvent(
                metaData,
                UUID.randomUUID().toString(),
                Json.toJsonString(metaData),
                componentName + componentSuffix,
                bookingBridgeConfig.getInQueueUrl());

        startRunEvent.getTokens().put("pickupQueue", bookingBridgeConfig.getInQueueUrl());
        startRunEvent.getTokens().put("pickupMessage", Json.toJsonString(metaData));

        eventPublisher.publishEvent(Arrays.asList(startRunEvent));

        log.debug("Published START_RUN_EVENT message: {}", startRunEvent);
        return startRunEvent;
    }
}
