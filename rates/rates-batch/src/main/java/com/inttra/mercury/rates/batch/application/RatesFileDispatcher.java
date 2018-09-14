package com.inttra.mercury.rates.batch.application;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.MessageQueue;
import com.inttra.mercury.rates.batch.infrastructure.MessagesHandler;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageConfig;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.batch.infrastructure.logging.InMemorySpy;
import com.inttra.mercury.rates.batch.infrastructure.logging.LoggingSpy;
import com.inttra.mercury.rates.batch.infrastructure.logging.PrettifiedSpy;
import com.inttra.mercury.rates.batch.infrastructure.logging.SpyWriterFactory;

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
    private final SpyWriterFactory spyFactory;

    private static final String S3_PATH_DELIMITER = "/";
    private final Clock clock;
    private static final DateTimeFormatter UTC_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);

    @Inject
    public RatesFileDispatcher(RatesFileProcessor ratesFileProcessor, RatesBatchApplicationConfig config,
                               ObjectMapper mapper, Clock clock, SpyWriterFactory spyFactory) {
        this.spyFactory = spyFactory;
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
        Spy spy = new PrettifiedSpy(new LoggingSpy(new InMemorySpy()), clock);

        if (messages != null && !messages.isEmpty()) {
            spy.obtainInfoData("Received messages for file processing: " + messages.size());

            for (Message message : messages) {
                try {
                    spy.obtainDebugData("Message for processing: " + message);
                    MetaData metaData = getMetaData(message);
                    spy.obtainInfoData("MetaData extracted: " + metaData);

                    if (metaData.getProjections() == null || metaData.getProjections().isEmpty()) {
                        spy.obtainErrorData("No Projections found in Metadata");
                        throw new IllegalArgumentException("No Projections found in Metadata");
                    }
                    spy.obtainDebugData("Projections in metadata: "
                            + Joiner.on(", ").withKeyValueSeparator(" - ").join(metaData.getProjections()));

                    FileStorageItem fileStorageItem = FileStorageItem.from(metaData);
                    spy.obtainInfoData("Started item processing: " + fileStorageItem);
                    ratesFileProcessor.process(fileStorageItem, spy);

                    spy.obtainDebugData("Sending acknowledge to queue");
                    queue.ack(message.getReceiptHandle());
                } catch (Exception ex) {
                    spy.obtainErrorData("Error while processing message " + message, ex);
                } finally {
                    spyFactory.getS3SpyWriter(fileStorageConfig.getBucket(), logPath).writeData(spy);
                }
            }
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