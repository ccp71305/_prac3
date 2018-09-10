package com.inttra.mercury.rates.batch.application;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.MessageQueue;
import com.inttra.mercury.rates.batch.infrastructure.MessagesHandler;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

@Slf4j
@Singleton
public class RatesFileDispatcher implements MessagesHandler {
    private final RatesFileProcessor ratesFileProcessor;
    private final ObjectMapper mapper;

    @Inject
    public RatesFileDispatcher(ObjectMapper mapper, RatesFileProcessor ratesFileProcessor) {
        this.mapper = mapper;
        this.ratesFileProcessor = ratesFileProcessor;
    }

    @Timed
    @Override
    public void onMessagesPolled(MessageQueue queue, List<Message> messages) {
        if (messages != null && !messages.isEmpty()) {
            log.info("Received messages for file processing: " + messages.size());
            for (Message message : messages) {
                try {
                    MetaData metaData = getMetaData(message);
                    if (metaData.getProjections() == null) {
                        log.error("No Projections found in Metadata");
                        throw new IllegalArgumentException("No Projections found in Metadata");
                    }

                    log.info("MetaData received: " + metaData);

                    handleMetaData(metaData);
                    queue.ack(message.getReceiptHandle());
                } catch (Exception ex) {
                    log.error("Error while processing message " + message, ex);
                }
            }
        } else {
            log.debug("Polled 0 messages. File pickup queue is empty.");
        }
    }

    private void handleMetaData(MetaData metaData) {
        FileStorageItem fileStorageItem = FileStorageItem.from(metaData);
        log.info("Started processing item: {}", fileStorageItem);
        ratesFileProcessor.process(fileStorageItem);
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