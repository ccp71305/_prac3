package com.inttra.mercury.watermill.booking.grpc.booking;

import com.e2open.watermill.proto.api.PingAck;
import com.e2open.watermill.proto.api.PingReq;
import com.e2open.watermill.proto.api.PublisherGrpc;
import com.e2open.watermill.proto.logistics.BookingChangeEvent;
import com.google.inject.Inject;
import com.googlecode.protobuf.format.JsonFormat;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.booking.config.PublisherInitializer;
import com.inttra.mercury.watermill.booking.config.WatermillBookingConfig;
import com.inttra.mercury.watermill.booking.grpc.AuthCredentials;
import com.inttra.mercury.watermill.booking.grpc.MessageKeys;
import com.inttra.mercury.watermill.booking.model.WatermillBookingDetail;
import com.inttra.mercury.watermill.booking.transformer.bookingtransformer.BKProtobufTransformer;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import io.grpc.ManagedChannel;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingGrpcClient {
    private StreamObserver<BookingChangeEvent> requestObserver;
    private BookingResponseObserver responseObserver;
    private  PublisherGrpc.PublisherStub asyncStub;
    private  PublisherGrpc.PublisherBlockingStub blockingStub;
    private final AuthCredentials authCredentials;
    private final BKProtobufTransformer bkProtobufTransformer;
    private final WatermillBookingConfig configuration;
    private final SQSClient sqsClient;
    private boolean resetStream;
    private final JsonFormat jsonFormat;
    private final EventLogHandler eventLogHandler;
    PublisherInitializer publisherInit =  PublisherInitializer.getPublisherInitSingleton();


    @Inject
    public BookingGrpcClient(final BKProtobufTransformer bkProtobufTransformer,
                             final AuthCredentials authCredentials,
                             final SQSClient sqsClient,
                             final WatermillBookingConfig configuration,
                             final EventLogHandler eventLogHandler) {
        this.bkProtobufTransformer = bkProtobufTransformer;
        this.authCredentials = authCredentials;
        this.configuration = configuration;
        this.sqsClient = sqsClient;
        this.jsonFormat = new JsonFormat();
        this.eventLogHandler = eventLogHandler;
        this.asyncStub =publisherInit.getAsyncStub() ;
        this.blockingStub = publisherInit.getBlockingStub();
        createObservers(authCredentials, sqsClient, configuration);

    }

    public void invoke(BookingChangeEvent bkChangeEvent,
                       MetaData metaData,
                       String sqsReceiptHandle, WatermillBookingDetail bookingDetail) {
        responseObserver.addMessageKeys(bkChangeEvent.getMessageId(),
                new MessageKeys(bkChangeEvent.getMessageId(),
                        sqsReceiptHandle,
                        System.currentTimeMillis(), metaData,bookingDetail.getPayload().getInttraReference(),bookingDetail.getState().name(),"BookingChangeEvent"));
        log.info("Sending booking message " + bkChangeEvent.getMessageId());
        log.info("Generic Booking Message :" + jsonFormat.printToString(bkChangeEvent).replace("\n", "").replace("\r", ""));
        try {
            requestObserver.onNext(bkChangeEvent);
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
                    log.info("Reinitializing channel and stubs since ping failed");
                    ManagedChannel channel= publisherInit.initializeChannel(configuration);
                    this.asyncStub =publisherInit.initAsyncStub(channel) ;
                    this.blockingStub = publisherInit.initBlockingStub(channel);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            createObservers(authCredentials, sqsClient, configuration);
        }
    }

    private PingAck.ErrorCode invokePingApi() {
        PingReq pingReq = PingReq.newBuilder().setEntity("SHIPMENTSTATUS").build();
        try {
            PingAck ack = blockingStub.withCallCredentials(authCredentials).ping(pingReq);
            if(ack.getErrorCode()!=PingAck.ErrorCode.OK ){
                log.error("Ping failed.. Status : {} Error : {} ", ack.getErrorCode(), ack.getError());
            }
            return ack.getErrorCode();
        } catch (Exception ex) {
            log.error("Exception in ping call ",ex);
            return PingAck.ErrorCode.UNAVAILABLE;
        }
    }

    public void resetStream() {
        resetStream = true;
        //Lazy create streams..
    }



    private void createObservers(AuthCredentials authCredentials, SQSClient sqsClient,
                                 WatermillBookingConfig configuration) {
        this.responseObserver = new BookingResponseObserver(sqsClient, configuration, this, eventLogHandler);
        this.requestObserver = asyncStub.withCallCredentials(authCredentials)
                .withCompression("gzip")
                .publishBookingMicroBatch(responseObserver);
        log.info("Creating new streams for booking....");
    }
}