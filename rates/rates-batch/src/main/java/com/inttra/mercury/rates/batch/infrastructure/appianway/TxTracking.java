package com.inttra.mercury.rates.batch.infrastructure.appianway;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.DropOffQueue;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageConfig;
import com.inttra.mercury.rates.batch.infrastructure.queue.Bindings;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

import static com.inttra.mercury.rates.batch.infrastructure.appianway.EventGenerator.LOG_LOCATION;

@Singleton
public class TxTracking {
    private final ObjectMapper mapper;
    private final EventLogger eventLogger;
    private final Clock clock;
    private final DropOffQueue fileErrorQueue;
    private final FileStorageConfig fileStorageConfig;
    private final RatesAppianWayConfig appianWayConfig;


    @Inject
    public TxTracking(ObjectMapper mapper, EventLogger eventLogger, Clock clock,
                      @Bindings.FileErrorQueue DropOffQueue fileErrorQueue,
                      FileStorageConfig fileStorageConfig, RatesAppianWayConfig appianWayConfig) {
        this.mapper = mapper;
        this.eventLogger = eventLogger;
        this.clock = clock;
        this.fileErrorQueue = fileErrorQueue;
        this.fileStorageConfig = fileStorageConfig;
        this.appianWayConfig = appianWayConfig;
    }

    public Event start(MetaData metaData, String pickupQueue) {
        return eventLogger.logStartRunEvent(metaData, getEventLogContent(metaData), pickupQueue);
    }

    public void success(Event startRunEvent, MetaData metaData, String spyReportPath) {
        eventLogger.logCloseWorkflowEvent(metaData, true);
        eventLogger.logCloseRunEvent(metaData, startRunEvent, true, null,
                ImmutableMap.of(LOG_LOCATION, spyReportPath));
    }

    public void failure(Event startRunEvent, MetaData metaData, String spyReportPath) {
        MetaData failureMetaData = buildFailureMetadata(metaData, spyReportPath);
        String metadataJson = getMetadataJson(failureMetaData);
        fileErrorQueue.put(new Message().withBody(metadataJson));
        eventLogger.logCloseWorkflowEvent(metaData, false);
        eventLogger.logCloseRunEvent(failureMetaData, startRunEvent, false, getEventLogContent(failureMetaData),
                ImmutableMap.of(LOG_LOCATION, spyReportPath,
                        EventGenerator.DROP_OFF_QUEUE, fileErrorQueue.toString()));
    }

    private MetaData buildFailureMetadata(MetaData metaData, String spyReportPath) {
        Map<String, String> projections = ImmutableMap.<String, String>builder()
                .putAll(metaData.getProjections())
                .put(MetaData.Projection.REPORT_PATH, spyReportPath)
                .put(MetaData.Projection.REPORT_BUCKET, fileStorageConfig.getBucket())
                .build();
        return MetaData.builder()
                .rootWorkflowId(metaData.getRootWorkflowId())
                .parentWorkflowId(metaData.getParentWorkflowId())
                .workflowId(metaData.getWorkflowId())
                .exitStatus(MetaData.EXIT_STATUS_FAILURE)
                .bucket(metaData.getBucket())
                .fileName(metaData.getFileName())
                .projections(projections)
                .component(appianWayConfig.getComponentName())
                .timestamp(LocalDateTime.now(clock))
                .build();
    }


    private Map<String, Object> getEventLogContent(MetaData message) {
        try {
            String valueAsString = mapper.writeValueAsString(message);
            return mapper.readValue(valueAsString, new TypeReference<Map<String, Object>>() {
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String getMetadataJson(MetaData failureMetaData) {
        try {
            return mapper.writeValueAsString(failureMetaData);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException(e);
        }
    }
}
