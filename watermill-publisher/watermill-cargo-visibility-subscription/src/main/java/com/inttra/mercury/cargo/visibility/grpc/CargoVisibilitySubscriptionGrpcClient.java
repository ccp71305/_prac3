package com.inttra.mercury.cargo.visibility.grpc;

import com.e2open.watermill.proto.api.PingAck;
import com.e2open.watermill.proto.api.PingReq;
import com.e2open.watermill.proto.api.PublisherGrpc;
import com.e2open.watermill.proto.logistics.CWReference;
import com.e2open.watermill.proto.logistics.CWReferenceType;
import com.e2open.watermill.proto.logistics.INTTRACWSubscriptionRequestChangeEvent;
import com.google.inject.Inject;
import com.googlecode.protobuf.format.JsonFormat;
import com.inttra.mercury.cargo.visibility.config.CargoVisibilitySubscriptionConfig;
import com.inttra.mercury.cargo.visibility.config.PublisherInitializer;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import io.grpc.ManagedChannel;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Optional;


@Slf4j
public class CargoVisibilitySubscriptionGrpcClient {

    private final AuthCredentials authCredentials;
    private final CargoVisibilitySubscriptionConfig configuration;
    private final SQSClient sqsClient;
    private final JsonFormat jsonFormat;
    private final EventLogHandler eventLogHandler;
    PublisherInitializer publisherInit = PublisherInitializer.getPublisherInitSingleton();
    private StreamObserver<INTTRACWSubscriptionRequestChangeEvent> requestObserver;
    private ResponseObserver responseObserver;
    private PublisherGrpc.PublisherStub asyncStub;
    private PublisherGrpc.PublisherBlockingStub blockingStub;
    private boolean resetStream;
    private final int maxRetries;
    private final long baseDelay;
    private final Sleeper sleeper;


    @Inject
    public CargoVisibilitySubscriptionGrpcClient(final AuthCredentials authCredentials,
                                                 final SQSClient sqsClient,
                                                 final CargoVisibilitySubscriptionConfig configuration,
                                                 final EventLogHandler eventLogHandler) {
        this(authCredentials, sqsClient, configuration, eventLogHandler, 12, 5000, Thread::sleep);
    }

    // Testable constructor
    public CargoVisibilitySubscriptionGrpcClient(final AuthCredentials authCredentials,
                                                 final SQSClient sqsClient,
                                                 final CargoVisibilitySubscriptionConfig configuration,
                                                 final EventLogHandler eventLogHandler,
                                                 int maxRetries,
                                                 long baseDelay,
                                                 Sleeper sleeper) {
        this.authCredentials = authCredentials;
        this.configuration = configuration;
        this.sqsClient = sqsClient;
        this.jsonFormat = new JsonFormat();
        this.eventLogHandler = eventLogHandler;
        this.asyncStub = publisherInit.getAsyncStub();
        this.blockingStub = publisherInit.getBlockingStub();
        this.maxRetries = maxRetries;
        this.baseDelay = baseDelay;
        this.sleeper = sleeper;
        createObservers(authCredentials, sqsClient, configuration);

    }

    public void invoke(INTTRACWSubscriptionRequestChangeEvent subscriptionRequest,
                       MetaData metaData,
                       String sqsReceiptHandle) {
        invoke(subscriptionRequest, metaData, sqsReceiptHandle, null);
    }

    public void invoke(INTTRACWSubscriptionRequestChangeEvent subscriptionRequest,
                       MetaData metaData,
                       String sqsReceiptHandle,
                       Map<String, String> tokens) {
        // Validate messageId for response correlation
        String messageId = subscriptionRequest.getMessageId();
        if (messageId.isEmpty()) {
            log.error("⚠️ CRITICAL: messageId is null or empty in proto message! Response correlation will fail!");
            log.error("This will cause: 1) Response lookup failure, 2) SQS message not deleted, 3) Reprocessing");
            throw new IllegalStateException("Proto message must have a valid messageId for response correlation");
        }

        Optional<String> bookingNumber = subscriptionRequest.getUpserts(0)
                .getSubscription()
                .getReferencesList()
                .stream()
                .filter(reference -> reference.getReferenceType() == CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER)
                .map(CWReference::getReferenceValue)
                .findFirst();

        responseObserver.addMessageKeys(messageId,
                new MessageKeys(messageId,
                        sqsReceiptHandle, System.currentTimeMillis(), metaData,
                        "INTTRACWSubscriptionRequestChangeEvent", bookingNumber.orElse(null), tokens));

        log.info("Sending message {} for booking {}", messageId, bookingNumber.orElse("N/A"));
        log.debug("Message :{}", jsonFormat.printToString(subscriptionRequest).replace("\n", "").replace("\r", ""));

        // Check if stream needs to be reset before sending
        if (resetStream) {
            log.warn("Stream is marked for reset, recreating before sending message");
            handleStreamTermination();
        }

        try {
            requestObserver.onNext(subscriptionRequest);
            log.debug("Message {} sent successfully to gRPC stream", messageId);
        } catch (io.grpc.StatusRuntimeException e) {
            log.error("gRPC StatusRuntimeException during invoke. MessageId: {}, Status: {}, Description: {}, Message: {}",
                    messageId,
                    e.getStatus().getCode(),
                    e.getStatus().getDescription(),
                    e.getMessage(),
                    e);

            // Log the root cause if it's a connection issue
            Throwable cause = e.getCause();
            if (cause != null) {
                log.error("Root cause: {} - {}", cause.getClass().getName(), cause.getMessage());

                // Check for connection timeout specifically
                if (cause instanceof java.net.ConnectException) {
                    log.error("Connection timeout or refused - network issue or service unavailable");
                }
            }

            // Check if it's a PROTOCOL_ERROR or connection issue
            if (e.getStatus().getCode() == io.grpc.Status.Code.INTERNAL ||
                    e.getStatus().getCode() == io.grpc.Status.Code.UNAVAILABLE ||
                    e.getMessage().contains("PROTOCOL_ERROR") ||
                    e.getMessage().contains("RST_STREAM") ||
                    e.getMessage().contains("io exception")) {
                log.error("Critical stream error detected, forcing stream reset");
                resetStream();
            }
            throw e;
        } catch (IllegalStateException e) {
            log.error("IllegalStateException - stream may be closed: {}", e.getMessage(), e);
            resetStream();
            throw e;
        } catch (Exception ex) {
            log.error("Unexpected exception during invoke: {}", ex.getMessage(), ex);
            resetStream();
            throw ex;
        }
    }

    public void handleStreamTermination() {
        if (resetStream) {
            log.info("Handling stream termination and recreation");
            try {
                if (requestObserver != null) {
                    requestObserver.onCompleted();
                    log.info("Completed old request observer");
                }
            } catch (Exception e) {
                log.warn("Error completing old request observer: {}", e.getMessage());
            }
            resetStream = false;
            int retryCount = 0;
            while (retryCount < maxRetries) {
                PingAck.ErrorCode pingResult = invokePingApi();
                if (pingResult == PingAck.ErrorCode.OK) {
                    log.info("Connectivity restored after {} retries", retryCount);
                    break;
                }
                retryCount++;
                log.warn("Connectivity check failed (attempt {}/{}). Status: {}", retryCount, maxRetries, pingResult);
                if (retryCount >= maxRetries) {
                    log.error("Failed to establish connectivity after {} attempts. Will retry on next message.", maxRetries);
                    resetStream = true;
                    return;
                }
                long delay = Math.min(baseDelay * (long) Math.pow(1.5, retryCount - 1), 30000);
                try {
                    log.info("Waiting {} ms before next connectivity attempt...", delay);
                    sleeper.sleep(delay);
                    log.info("Reinitializing channel and stubs (attempt {})", retryCount);
                    ManagedChannel channel = publisherInit.initializeChannel(configuration.getWatermillServiceConfig());
                    this.asyncStub = publisherInit.initAsyncStub(channel);
                    this.blockingStub = publisherInit.initBlockingStub(channel);
                } catch (InterruptedException e) {
                    log.error("Interrupted while waiting for connectivity", e);
                    Thread.currentThread().interrupt();
                    resetStream = true;
                    throw new RuntimeException("Stream recreation interrupted", e);
                }
            }
            log.info("Connectivity restored, creating new observers");
            try {
                createObservers(authCredentials, sqsClient, configuration);
                log.info("Stream successfully recreated");
            } catch (Exception e) {
                log.error("Failed to create observers after connectivity restoration: {}", e.getMessage(), e);
                resetStream = true;
                throw new RuntimeException("Failed to recreate stream", e);
            }
        }
    }

    private PingAck.ErrorCode invokePingApi() {
        //TODO Update Entity Name
        PingReq pingReq = PingReq.newBuilder().setEntity("INTTRACWSUBSCRIPTIONREQUEST").build();
        try {
            // Add timeout to prevent indefinite blocking
            PingAck ack = blockingStub
                    .withCallCredentials(authCredentials)
                    .withDeadline(io.grpc.Deadline.after(10, java.util.concurrent.TimeUnit.SECONDS))
                    .ping(pingReq);

            if (ack.getErrorCode() != PingAck.ErrorCode.OK) {
                log.error("Ping failed.. Status : {} Error : {} ", ack.getErrorCode(), ack.getError());
            } else {
                log.debug("Ping successful");
            }
            return ack.getErrorCode();
        } catch (io.grpc.StatusRuntimeException ex) {
            log.error("gRPC StatusRuntimeException in ping call. Status: {}, Description: {}",
                    ex.getStatus().getCode(), ex.getStatus().getDescription(), ex);

            // Handle specific error cases
            if (ex.getStatus().getCode() == io.grpc.Status.Code.UNAVAILABLE) {
                log.warn("Service unavailable - network connectivity issue or service down");
            } else if (ex.getStatus().getCode() == io.grpc.Status.Code.DEADLINE_EXCEEDED) {
                log.warn("Ping call timed out after 10 seconds");
            } else if (ex.getStatus().getCode() == io.grpc.Status.Code.UNAUTHENTICATED) {
                log.error("Authentication failed - check credentials");
            }

            return PingAck.ErrorCode.UNAVAILABLE;
        } catch (Exception ex) {
            log.error("Unexpected exception in ping call: {}", ex.getClass().getName(), ex);
            return PingAck.ErrorCode.UNAVAILABLE;
        }
    }

    public void resetStream() {
        resetStream = true;
        //Lazy create streams..
    }


    private void createObservers(AuthCredentials authCredentials, SQSClient sqsClient,
                                 CargoVisibilitySubscriptionConfig configuration) {
        log.info("Creating new streams....");

        // Check channel state before creating observers
        ManagedChannel currentChannel = publisherInit.getChannel();
        if (currentChannel != null) {
            log.info("Current channel state: {}", currentChannel.getState(false));

            // Ensure channel is ready before creating streams
            if (currentChannel.getState(false) == io.grpc.ConnectivityState.SHUTDOWN ||
                    currentChannel.getState(false) == io.grpc.ConnectivityState.TRANSIENT_FAILURE) {
                log.warn("Channel is in bad state: {}, reinitializing", currentChannel.getState(false));
                currentChannel = publisherInit.initializeChannel(configuration.getWatermillServiceConfig());
                this.asyncStub = publisherInit.initAsyncStub(currentChannel);
                this.blockingStub = publisherInit.initBlockingStub(currentChannel);
            }
        } else {
            log.error("Channel is null, initializing new channel");
            currentChannel = publisherInit.initializeChannel(configuration.getWatermillServiceConfig());
            this.asyncStub = publisherInit.initAsyncStub(currentChannel);
            this.blockingStub = publisherInit.initBlockingStub(currentChannel);
        }

        this.responseObserver = new ResponseObserver(sqsClient, configuration, this, eventLogHandler);

        try {
            this.requestObserver = asyncStub.withCallCredentials(authCredentials)
                    //.withDeadline(Deadline.after(60, TimeUnit.SECONDS))
                    //.withExecutor(Executors.newFixedThreadPool(10))
                    .withCompression("gzip")
                    .publishINTTRACWSubscriptionRequestMicroBatch(responseObserver);

            log.info("New streams created successfully");
        } catch (Exception e) {
            log.error("Failed to create request observer: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create gRPC streams", e);
        }
    }
}
