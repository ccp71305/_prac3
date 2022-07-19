package com.inttra.mercury.watermill.booking.grpc;

import com.e2open.watermill.proto.api.PingAck;
import com.e2open.watermill.proto.api.PingReq;
import com.e2open.watermill.proto.api.PublisherGrpc;
import com.e2open.watermill.proto.logistics.BookingConfirmationChangeEvent;
import com.google.inject.Inject;
import com.googlecode.protobuf.format.JsonFormat;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.booking.config.WatermillBookingConfig;
import com.inttra.mercury.watermill.booking.transformer.BKConfirmProtobufTransformer;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingConfirmGrpcClient {
    private StreamObserver<BookingConfirmationChangeEvent> requestObserver;
    private ResponseObserver responseObserver;
    private final PublisherGrpc.PublisherStub asyncStub;
    private final PublisherGrpc.PublisherBlockingStub blockingStub;
    private final AuthCredentials authCredentials;
    private final BKConfirmProtobufTransformer bkConfirmProtobufTransformer;
    private final WatermillBookingConfig configuration;
    private final SQSClient sqsClient;
    private boolean resetStream;
    private final JsonFormat jsonFormat;
    private final EventLogHandler eventLogHandler;

    @Inject
    public BookingConfirmGrpcClient(final BKConfirmProtobufTransformer bkConfirmProtobufTransformer,
                                    final AuthCredentials authCredentials,
                                    final PublisherGrpc.PublisherStub asyncStub,
                                    final PublisherGrpc.PublisherBlockingStub blockingStub,
                                    final SQSClient sqsClient,
                                    final WatermillBookingConfig configuration,
                                    final EventLogHandler eventLogHandler) {

        this.bkConfirmProtobufTransformer = bkConfirmProtobufTransformer;
        this.asyncStub = asyncStub;
        this.authCredentials = authCredentials;
        this.configuration = configuration;
        this.sqsClient = sqsClient;
        this.blockingStub = blockingStub;
        this.jsonFormat = new JsonFormat();
        this.eventLogHandler = eventLogHandler;
        createObservers(authCredentials, sqsClient, configuration);

    }

    public void invoke(BookingConfirmationChangeEvent bkConfirmationChangeEvent,
                       MetaData metaData,
                       String sqsReceiptHandle, ConfirmPendingMessage confirm) {
        responseObserver.addMessageKeys(bkConfirmationChangeEvent.getMessageId(),
                new MessageKeys(bkConfirmationChangeEvent.getMessageId(),
                        sqsReceiptHandle,
                        System.currentTimeMillis(), metaData,confirm.getInttraReference(),confirm.getBookingState().name(),"BookingConfirmationChangeEvent"));
        log.info("Sending message " + bkConfirmationChangeEvent.getMessageId());
        log.info("Message :" + jsonFormat.printToString(bkConfirmationChangeEvent).replace("\n", "").replace("\r", ""));
        try {
            requestObserver.onNext(bkConfirmationChangeEvent);
        } catch (Exception ex) {
            resetStream();
            throw ex;
        }
    }

    public void handleStreamTermination() {
        if (resetStream) {
            requestObserver.onCompleted();
            resetStream = false;
            while (invokePingApi() != PingAck.ErrorCode.OK) {
                log.info("Waiting for Connectivity...");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            createObservers(authCredentials, sqsClient, configuration);
        }
    }

    public void resetStream() {
        resetStream = true;
        //Lazy create streams..
    }

    private PingAck.ErrorCode invokePingApi() {
        PingReq pingReq = PingReq.newBuilder().setEntity("SHIPMENTSTATUS").build();
        try {
            PingAck ack = blockingStub.withCallCredentials(authCredentials).ping(pingReq);
            return ack.getErrorCode();
        } catch (Exception ex) {
            return PingAck.ErrorCode.UNAVAILABLE;
        }
    }

    private void createObservers(AuthCredentials authCredentials, SQSClient sqsClient,
                                 WatermillBookingConfig configuration) {
        this.responseObserver = new ResponseObserver(sqsClient, configuration, this, eventLogHandler);
        this.requestObserver = asyncStub.withCallCredentials(authCredentials)
                //.withDeadline(Deadline.after(60, TimeUnit.SECONDS))
                //.withExecutor(Executors.newFixedThreadPool(10))
                .withCompression("gzip")
                .publishBookingConfirmationMicroBatch(responseObserver);
        log.info("Creating new streams....");
    }
}