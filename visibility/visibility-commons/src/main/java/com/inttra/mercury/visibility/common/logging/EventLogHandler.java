package com.inttra.mercury.visibility.common.logging;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.messaging.logging.ErrorHelper;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.Annotations;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Singleton
public class EventLogHandler {
    private static final String ANNOTATIONS = "annotations";
    private final EventLogger eventLogger;
    private final S3WorkspaceService s3WorkspaceService;
    private final RandomGenerator randomGenerator;

    @Inject
    public EventLogHandler(EventLogger eventLogger,
                           RandomGenerator randomGenerator,
                           S3WorkspaceService s3WorkspaceService) {
        this.eventLogger = eventLogger;
        this.s3WorkspaceService = s3WorkspaceService;
        this.randomGenerator = randomGenerator;
    }
    //TODO: Write failure events to s3
    public void logEvent(MetaData metaData,
                         String pickupMessage,
                         String componentName,
                         boolean success,
                         Map<String, String> tokens,
                         Exception exception) {
        if (exception != null) {
            Annotations annotations = ErrorHelper.createAnnotations(exception, componentName);
            if (tokens == null) {
                tokens = Map.of(ANNOTATIONS, Json.toJsonString(annotations));
            } else {
                tokens.put(ANNOTATIONS, Json.toJsonString(annotations));
            }
        }

        eventLogger.logCloseRunEvent(metaData
                , null
                , randomGenerator.randomUUID()
                , pickupMessage
                , componentName
                , LocalDateTime.now(Clock.systemUTC())
                , success
                , tokens);
    }
}
