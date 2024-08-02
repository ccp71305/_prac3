package com.inttra.mercury.booking.bridge.common.event;

import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.util.Json;
import com.inttra.mercury.messaging.model.Annotations;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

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

    public void logCloseRunEvent(MetaData metaData, Event.SubType subType, String runId, String componentName, LocalDateTime startDateTime, boolean success, Map<String, String> tokens) {
        this.logCloseRunEvent(metaData, subType, runId, componentName, startDateTime, success, tokens, (Annotations)null);
    }

    public void logCloseRunEvent(MetaData metaData,Event.SubType subType, String runId, String componentName, LocalDateTime startDateTime, boolean success, Map<String, String> tokens, Annotations annotations) {
        Event closeRunEvent = eventGenerator.getCloseRunEvent(metaData, subType, componentName, runId, startDateTime, success, tokens);
        closeRunEvent.setAnnotations(annotations);
        eventPublisher.publishEvent(Arrays.asList(closeRunEvent));
        log.debug("Published CLOSE_RUN_EVENT message: {}", closeRunEvent);
    }
}
