package com.inttra.mercury.watermill.booking.grpc.booking;

import com.e2open.watermill.proto.api.PublisherAck;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.watermill.booking.config.WatermillBookingConfig;
import com.inttra.mercury.watermill.booking.grpc.MessageKeys;
import com.inttra.mercury.watermill.booking.grpc.MessageUtils;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Singleton
public class BookingResponseObserver implements StreamObserver<PublisherAck> {
    private final SQSClient sqsClient;
    private final String queueName;
    private volatile Map<String, MessageKeys> messageKeys = new ConcurrentHashMap<>();
    private double expiryInMillis = 60000;
    private BookingGrpcClient bookingGrpcClient;
    private EventLogHandler eventLogHandler;

    public BookingResponseObserver(SQSClient sqsClient, WatermillBookingConfig configuration,
                                   BookingGrpcClient bookingGrpcClient,
                                   EventLogHandler eventLogHandler) {
        this.sqsClient = sqsClient;
        this.queueName = configuration.getSqsPickupConfig().getQueueUrl();
        expiryInMillis = sqsClient.getVisibilityTimeout(queueName) * 1000;
        this.bookingGrpcClient = bookingGrpcClient;
        this.eventLogHandler = eventLogHandler;
        startCleanupThread();
    }

    @Override
    public void onNext(final PublisherAck response) {
        MessageKeys keys = messageKeys.get(response.getCorrelationId());
        if (keys != null) {
            log.info(String.format("Response for Booking messageId: %s received in ms: %s",
                    response.getCorrelationId(), (System.currentTimeMillis() - keys.getRequestSentTime())));
                sqsClient.deleteMessage(queueName, keys.getSqsRecipientId());
                messageKeys.remove(response.getCorrelationId());
                Map<String, String> tokens = MessageUtils.getPublisherTokens(keys);
                tokens.put("publishOffset", String.valueOf(response.getOffset()));
            eventLogHandler.logEvent(keys.getMetaData(), JsonSupport.toJsonString(keys.getMetaData()),
                        "watermill-publisher-booking", true,
                        tokens, null);
                log.info("Acknowledgement for Generic Booking publish received. InttraRef {}, BookingState {}, Offset {},  messageId {}", keys.getInttraReferenceNumber(),keys.getBookingState(),response.getOffset(),response.getCorrelationId());
        } else {
            log.error("correlationId for booking not found -" + response.getCorrelationId());
        }
    }

    @Override
    public void onError(final Throwable throwable) {
        log.error("Error " , throwable);
        reset();
    }

    @Override
    public void onCompleted() {
        reset();
    }

    public void addMessageKeys(String key, MessageKeys messageKeys) {
        this.messageKeys.put(key, messageKeys);
    }

    public void reset() {
        bookingGrpcClient.resetStream();
        this.messageKeys.clear();
    }

    void startCleanupThread() {
        new CleanerThread().start();
    }

    class CleanerThread extends Thread {
        @Override
        public void run() {
            while (true) {
                cleanMap();
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    log.error(e.getMessage());
                }
            }
        }

        private void cleanMap() {
            for (Map.Entry<String, MessageKeys> entry : messageKeys.entrySet()) {
                MessageKeys value = entry.getValue();
                if (System.currentTimeMillis() > (value.getRequestSentTime() + expiryInMillis)) {
                    messageKeys.remove(entry.getKey());
                    log.info("Ack not received for booking ; Removing : " + entry.getKey());
                }
            }
        }
    }
}
