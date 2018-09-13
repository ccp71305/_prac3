package com.inttra.mercury.rates.batch.application;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.InformationLogger;
import com.inttra.mercury.rates.batch.infrastructure.MessageQueue;
import com.inttra.mercury.rates.batch.infrastructure.MessagesHandler;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageConfig;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.batch.infrastructure.logging.InformationLoggerFactory;
import com.inttra.mercury.rates.batch.infrastructure.logging.S3InformationLogger;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Singleton
public class RatesFileDispatcher implements MessagesHandler {
    private final RatesFileProcessor ratesFileProcessor;
    private final FileStorageConfig fileStorageConfig;
    private final ObjectMapper mapper;
    private final InformationLoggerFactory loggerFactory;

    private static final String PICKUP_FILE_NAME_KEY = "pickupFileName";
    private static final String S3_PATH_DELIMITER = "/";
    private final Clock clock;
    private static final DateTimeFormatter UTC_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);

    @Inject
    public RatesFileDispatcher(RatesFileProcessor ratesFileProcessor, RatesBatchApplicationConfig config,
                               ObjectMapper mapper, Clock clock, InformationLoggerFactory loggerFactory) {
        this.loggerFactory = loggerFactory;
        this.fileStorageConfig = config.getFileStorageConfig();
        this.mapper = mapper;
        this.clock = clock;
        this.ratesFileProcessor = ratesFileProcessor;
    }

    @Timed
    @Override
    public void onMessagesPolled(MessageQueue queue, List<Message> messages) {
        String processDate = LocalDateTime.now(clock).format(UTC_DATE_FORMATTER);
        String logPath = fileStorageConfig.getLogPath() + S3_PATH_DELIMITER + processDate;
        InformationLogger informationLogger = loggerFactory.getS3InformationLogger(fileStorageConfig.getBucket(), logPath);

        if (messages != null && !messages.isEmpty()) {
            informationLogger.addInfoLog("Received messages for file processing: " + messages.size());

            for (Message message : messages) {
                try {
                    informationLogger.addDebugLog("Message for processing: " + message);
                    MetaData metaData = getMetaData(message);
                    informationLogger.addInfoLog("MetaData extracted: " + metaData);

                    if (metaData.getProjections() == null || metaData.getProjections().isEmpty()) {
                        informationLogger.addErrorLog("No Projections found in Metadata");
                        throw new IllegalArgumentException("No Projections found in Metadata");
                    }
                    informationLogger.addDebugLog("Projections in metadata: "
                            + Joiner.on(", ").withKeyValueSeparator(" - ").join(metaData.getProjections()));

                    FileStorageItem fileStorageItem = FileStorageItem.from(metaData);
                    informationLogger.addInfoLog("Started item processing: " + fileStorageItem);
                    ratesFileProcessor.process(fileStorageItem, informationLogger);

                    informationLogger.addDebugLog("Sending acknowledge to queue");
                    queue.ack(message.getReceiptHandle());

                    String pickupFileName = metaData.getProjections().get(PICKUP_FILE_NAME_KEY);
                    loggerFactory.getS3InformationLoggerWithFileName((S3InformationLogger) informationLogger, pickupFileName)
                            .save();
                } catch (Exception ex) {
                    informationLogger.addErrorLog("Error while processing message " + message, ex);
                }
            }
        } else {
            informationLogger.addDebugLog("Polled 0 messages. File pickup queue is empty.");
        }
    }

    private MetaData getMetaData(Message message) throws IOException {
        String body = message.getBody();
        if (Strings.isNullOrEmpty(body)) {
            throw new NullPointerException("Meta data content is null or missing. Could not process SQS message ID "
                    + message.getMessageId());
        }
        return mapper.readValue(message.getBody(), MetaData.class);
    }
}