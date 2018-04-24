package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.Projection;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;

/**
 * Main task manager for processing a carrier's inbound OS staging data
 */
@Slf4j
public class OceanScheduleLoaderTask {
    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.defaultMapper();
    private final S3WorkspaceService s3WorkspaceService;
    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final StagedPortPairProcessor stagedPortPairProcessor;

    @Inject
    public OceanScheduleLoaderTask(S3WorkspaceService s3WorkspaceService,
                                   OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                                   StagedPortPairProcessor stagedPortPairProcessor) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.stagedPortPairProcessor = stagedPortPairProcessor;
    }

    public void process(List<Message> messages) {
        String messageId = null;
        String scacCode = null;
        try {
            Message message = getMessage(messages);
            MetaData metaData = getMetaData(message);
            messageId = getMessageId(metaData);
            scacCode = getScacCode(metaData, messageId);
            stagedPortPairProcessor.process(scacCode);

        } catch (Exception ex) {
            log.error("Exception processing OS loader", ex);
            throw new RejectedExecutionException(ex);
        }
    }

    private Message getMessage(List<Message> messages) {
        if (messages == null || messages.size() == 0) {
            throw new NullPointerException("List of messages from SQS " + oceanSchedulesLoaderConfig.getAwsConfig().getInQueueUrl() + " is null or empty");
        }
        Message message = messages.get(0);
        if (message == null) {
            throw new NullPointerException("First message from SQS " + oceanSchedulesLoaderConfig.getAwsConfig().getInQueueUrl() + " is null ");
        }
        return message;
    }

    private MetaData getMetaData(Message message) throws IOException {
        String body = message.getBody();
        if (Strings.isNullOrEmpty(body)) {
            throw new NullPointerException("Meta data content is null or missing. Could not process SQS message ID " + message.getMessageId());
        }
        return OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
    }

    private String getMessageId(MetaData metaData) {
        String messageId = metaData.getMessageId();
        if (Strings.isNullOrEmpty(messageId)) {
            throw new NullPointerException("MessageId was not provided in projections.");
        }
        return messageId;
    }


    private String getScacCode(MetaData metaData, String messageId) {
        Projection projections = metaData.getProjections();
        if (projections == null ) {
            throw new NullPointerException("Projetion containing a SCAC code is missing from meta data for message " + messageId);
        }
        String scacCode = projections.getScacCode();
        if (Strings.isNullOrEmpty(scacCode)) {
            throw new NullPointerException("Projetion containing a SCAC code is missing from meta data for message " + messageId);
        }
        return scacCode;
    }
}
