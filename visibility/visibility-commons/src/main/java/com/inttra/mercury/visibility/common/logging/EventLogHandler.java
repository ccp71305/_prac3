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
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Singleton
public class EventLogHandler {
    private static final String ANNOTATIONS = "annotations";
    private final EventLogger eventLogger;
    private final S3WorkspaceService s3WorkspaceService;
    private final RandomGenerator randomGenerator;
    private final Clock clock = Clock.systemUTC();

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
        //TODO: Remove if annotations can be added directly to Event
        if (exception != null) {
            Annotations annotations =ErrorHelper.createAnnotations(exception, componentName);
            if (tokens == null) {
                tokens = new HashMap<>();
            }
            tokens.put("EXCEPTION", Json.toJsonString(annotations));
        }

        MetaData updatedMetaData = new MetaData.Builder(
                randomGenerator.randomUUID(),
                metaData.getParentWorkflowId(),
                metaData.getRootWorkflowId(),
                metaData.getBucket(),
                metaData.getFileName(),
                componentName,
                LocalDateTime.now(clock))
                .setExitStatus((success)?MetaData.EXIT_STATUS_SUCCESS:MetaData.EXIT_STATUS_FAILURE)
                .setMessageId(randomGenerator.randomUUID())
                .setProjections(metaData.getProjections())
                .build();

        eventLogger.logCloseRunEvent(updatedMetaData
                , null
                , randomGenerator.randomUUID()
                , pickupMessage
                , componentName
                , LocalDateTime.now(Clock.systemUTC())
                , success
                , tokens
                , null);
    }
}
