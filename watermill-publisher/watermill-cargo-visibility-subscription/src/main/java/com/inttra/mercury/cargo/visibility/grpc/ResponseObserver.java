package com.inttra.mercury.cargo.visibility.grpc;

import com.e2open.watermill.proto.api.PublisherAck;
import com.inttra.mercury.cargo.visibility.config.CargoVisibilitySubscriptionConfig;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import io.grpc.stub.StreamObserver;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Singleton
public class ResponseObserver implements StreamObserver<PublisherAck> {
    private final SQSClient sqsClient;
    private final String queueName;
    private final Map<String, MessageKeys> messageKeys = new ConcurrentHashMap<>();
    private final CargoVisibilitySubscriptionGrpcClient grpcClient;
    private final EventLogHandler eventLogHandler;
    private double expiryInMillis = 60000;

    public ResponseObserver(SQSClient sqsClient, CargoVisibilitySubscriptionConfig configuration,
                            CargoVisibilitySubscriptionGrpcClient grpcClient,
                            EventLogHandler eventLogHandler) {
        this(sqsClient, configuration, grpcClient, eventLogHandler, true);
    }

    public ResponseObserver(SQSClient sqsClient, CargoVisibilitySubscriptionConfig configuration,
                            CargoVisibilitySubscriptionGrpcClient grpcClient,
                            EventLogHandler eventLogHandler,
                            boolean startCleanupThread) {
        this.sqsClient = sqsClient;
        this.queueName = configuration.getSqsPickupConfig().getQueueUrl();
        expiryInMillis = sqsClient.getVisibilityTimeout(queueName) * 1000;
        this.grpcClient = grpcClient;
        this.eventLogHandler = eventLogHandler;
        if (startCleanupThread) {
            startCleanupThread();
        }
    }

    @Override
    public void onNext(final PublisherAck response) {
        MessageKeys keys = messageKeys.get(response.getCorrelationId());
        if (keys != null) {
            log.info("Response for messageId: {} received in ms: {}", response.getCorrelationId(), (System.currentTimeMillis() - keys.getRequestSentTime()));
            sqsClient.deleteMessage(queueName, keys.getSqsRecipientId());
            messageKeys.remove(response.getCorrelationId());
            Map<String, String> tokens = MessageUtils.getPublisherTokens(keys);
            tokens.put("publishOffset", String.valueOf(response.getOffset()));
            eventLogHandler.logEvent(keys.getMetaData(), JsonSupport.toJsonString(keys.getMetaData()), "watermill-cargo-visibility-publisher", true, tokens, null);
        } else {
            log.error("correlationId not found -{}", response.getCorrelationId());
        }
    }


    @Override
    public void onError(final Throwable throwable) {
        log.error("Error in gRPC stream. Error type: {}, Message: {}",
                throwable.getClass().getName(),
                throwable.getMessage(),
                throwable);

        // Log additional details for StatusRuntimeException
        if (throwable instanceof io.grpc.StatusRuntimeException sre) {
            log.error("gRPC Status Code: {}, Description: {}",
                    sre.getStatus().getCode(),
                    sre.getStatus().getDescription());

            if (sre.getCause() != null) {
                log.error("Underlying cause: {}", sre.getCause().getMessage(), sre.getCause());
            }

            // Log specific details for PROTOCOL_ERROR
            if (sre.getMessage() != null && sre.getMessage().contains("PROTOCOL_ERROR")) {
                log.error("HTTP/2 PROTOCOL_ERROR detected. This may indicate:");
                log.error("  - Message size exceeded limits");
                log.error("  - Stream flow control window exceeded");
                log.error("  - Invalid HTTP/2 frame");
                log.error("  - Connection state issues");
            }
        }

        // Give some time for pending operations to complete before reset
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        reset();
    }

    @Override
    public void onCompleted() {
        log.info("gRPC stream completed normally");
        reset();
    }

    public void addMessageKeys(String key, MessageKeys messageKeys) {
        this.messageKeys.put(key, messageKeys);
    }

    public void reset() {
        grpcClient.resetStream();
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
                MessageKeys keys = entry.getValue();
                if (System.currentTimeMillis() > (keys.getRequestSentTime() + expiryInMillis)) {
                    messageKeys.remove(entry.getKey());
                    log.info("Ack not received ; Removing : {}", entry.getKey());
                    Map<String, String> tokens = MessageUtils.getPublisherTokens(keys);
                    tokens.put("publishOffset", "Not Received - Message Expired");
                    eventLogHandler.logEvent(keys.getMetaData(), JsonSupport.toJsonString(keys.getMetaData()), "watermill-cargo-visibility-publisher", true, tokens, null);
                }
            }
        }
    }
}
