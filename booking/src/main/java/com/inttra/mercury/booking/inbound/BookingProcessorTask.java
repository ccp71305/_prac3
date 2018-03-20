package com.inttra.mercury.booking.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.common.listener.model.MetaData;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.common.listener.model.MetaData;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Processes the message, gets the file from S3 and maps it to Canonical Schedule Object POJO
 */
@Singleton
@Slf4j
public class BookingProcessorTask {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final S3WorkspaceService s3WorkspaceService;



    @Inject
    public BookingProcessorTask(S3WorkspaceService s3WorkspaceService) {
        this.s3WorkspaceService = s3WorkspaceService;
    }

    public boolean process(List<Message> messages) {
        log.debug("Processing Messages");
        if (!messages.isEmpty()) {
            for (Message message : messages) {
                try {
                    MetaData metaData = OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
                    String bucketName = metaData.getBucket();
                    String fileName = metaData.getFileName();
                    String responseString = s3WorkspaceService.getContent(bucketName, fileName);
                    log.debug("Received Message File: " + responseString);
                    return true;
                } catch (Exception e) {
                    log.error("Exception occurred in processing messages: ", e);
                }
            }
        }
        return true;
    }
}
