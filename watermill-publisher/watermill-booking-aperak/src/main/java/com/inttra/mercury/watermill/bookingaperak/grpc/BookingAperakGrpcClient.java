package com.inttra.mercury.watermill.bookingaperak.grpc;

import com.e2open.watermill.proto.api.PingAck;
import com.e2open.watermill.proto.api.PingReq;
import com.e2open.watermill.proto.api.PublisherGrpc;
import com.e2open.watermill.proto.logistics.AperakEvent;
import com.google.inject.Inject;
import com.google.protobuf.InvalidProtocolBufferException;
import com.googlecode.protobuf.format.JsonFormat;
import com.inttra.mercury.booking.outbound.model.AperakMessage;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.bookingaperak.config.PublisherInitializer;
import com.inttra.mercury.watermill.bookingaperak.config.WatermillBookingAperakConfig;
import com.inttra.mercury.watermill.bookingaperak.transformer.BKAperakTransformer;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import io.grpc.ManagedChannel;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class BookingAperakGrpcClient {
    private StreamObserver<AperakEvent> requestObserver;
    private BookingAperakResponseObserver responseObserver;
    private  PublisherGrpc.PublisherStub asyncStub;
    private  PublisherGrpc.PublisherBlockingStub blockingStub;
    private final AuthCredentials authCredentials;
    private final BKAperakTransformer bkAperakTransformer;
    private final WatermillBookingAperakConfig configuration;
    private final SQSClient sqsClient;
    private boolean resetStream;
    private final JsonFormat jsonFormat;
    private final EventLogHandler eventLogHandler;
    PublisherInitializer publisherInit =  PublisherInitializer.getPublisherInitSingleton();


    @Inject
    public BookingAperakGrpcClient(final BKAperakTransformer bkAperakTransformer,
                                   final AuthCredentials authCredentials,
                                   final SQSClient sqsClient,
                                   final WatermillBookingAperakConfig configuration,
                                   final EventLogHandler eventLogHandler) {
        this.bkAperakTransformer = bkAperakTransformer;
        this.authCredentials = authCredentials;
        this.configuration = configuration;
        this.sqsClient = sqsClient;
        this.jsonFormat = new JsonFormat();
        this.eventLogHandler = eventLogHandler;
        this.asyncStub =publisherInit.getAsyncStub() ;
        this.blockingStub = publisherInit.getBlockingStub();
        createObservers(authCredentials, sqsClient, configuration);

    }

    public void invoke(AperakEvent aperakEvent,
                       MetaData metaData,
                       String sqsReceiptHandle, AperakMessage aperakMessage) {
        responseObserver.addMessageKeys(aperakEvent.getMessageId(),
                new MessageKeys(aperakEvent.getMessageId(),
                        sqsReceiptHandle,
                        System.currentTimeMillis(), metaData, StringUtils.isNotBlank(aperakMessage.getInttraReference()) ?
                        aperakMessage.getInttraReference() : "",
                        StringUtils.isNotBlank(aperakMessage.getShipmentId()) ? aperakMessage.getShipmentId() : "",
                        aperakMessage.getBookingState().name(), "AperakEvent"));
        log.info("Sending BookingAperak message " + aperakEvent.getMessageId());
        try {
            log.info("BookingAperak Message :" + com.google.protobuf.util.JsonFormat.printer().omittingInsignificantWhitespace().print(aperakEvent));
        } catch (InvalidProtocolBufferException e) {
            throw new RuntimeException(e);
        }
        try {
            requestObserver.onNext(aperakEvent);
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
        PingReq pingReq = PingReq.newBuilder().setEntity("BOOKINGAPERAK").build();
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
                                 WatermillBookingAperakConfig configuration) {
        this.responseObserver = new BookingAperakResponseObserver(sqsClient, configuration, this, eventLogHandler);
        this.requestObserver = asyncStub.withCallCredentials(authCredentials)
                .withCompression("gzip")
                .publishBookingAperakMicroBatch(responseObserver);
        log.info("Creating new streams for booking....");
    }
}