package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;

import java.util.List;

/**
 * Main task manager for processing a carrier
 */
public class OceanScheduleLoaderTask {
    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    private final S3WorkspaceService s3WorkspaceService;

    @Inject
    public OceanScheduleLoaderTask(S3WorkspaceService s3WorkspaceService) {
        this.s3WorkspaceService = s3WorkspaceService;
    }

    public void process(List<Message> messages) {
        return;
    }
}
