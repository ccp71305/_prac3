package com.inttra.mercury.rates.batch.application;

import com.amazonaws.services.s3.event.S3EventNotification;
import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.MessageQueue;
import com.inttra.mercury.rates.batch.infrastructure.MessagesHandler;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class RatesFileDispatcher implements MessagesHandler {
    private final RatesFileProcessor ratesFileProcessor;

    @Inject
    public RatesFileDispatcher(RatesFileProcessor ratesFileProcessor) {
        this.ratesFileProcessor = ratesFileProcessor;
    }

    @Timed
    @Override
    public void onMessagesPolled(MessageQueue queue, List<Message> messages) {
        if (messages != null && !messages.isEmpty()) {
            log.info("Received messages for file processing: " + messages.size());
            for (Message message : messages) {
                S3EventNotification s3EventNotification = S3EventNotification.parseJson(message.getBody());
                try {
                    handleNotification(s3EventNotification);
                    queue.ack(message.getReceiptHandle());
                } catch (Exception e) {
                    log.error("Error while processing message {}", message);
                }
            }
        }
    }

    private void handleNotification(S3EventNotification s3EventNotification) {
        if (s3EventNotification.getRecords() != null) {
            for (S3EventNotification.S3EventNotificationRecord s3EventNotificationRecord : s3EventNotification.getRecords()) {
                Long sizeAsLong = s3EventNotificationRecord.getS3().getObject().getSizeAsLong();
                if (sizeAsLong == null || sizeAsLong == 0) {
                    // ignore in case directory added or no-size item
                    continue;
                }

                FileStorageItem fileStorageItem = FileStorageItem.from(s3EventNotificationRecord);
                log.info("Started processing item: {}", fileStorageItem);
                ratesFileProcessor.process(fileStorageItem);
            }
        }
    }

}
