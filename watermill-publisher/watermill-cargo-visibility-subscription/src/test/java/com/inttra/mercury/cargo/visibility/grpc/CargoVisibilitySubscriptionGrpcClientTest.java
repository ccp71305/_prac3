package com.inttra.mercury.cargo.visibility.grpc;

import com.e2open.watermill.proto.api.PingAck;
import com.e2open.watermill.proto.api.PingReq;
import com.e2open.watermill.proto.api.PublisherGrpc;
import com.e2open.watermill.proto.logistics.CWReference;
import com.e2open.watermill.proto.logistics.CWReferenceType;
import com.e2open.watermill.proto.logistics.CargowiseSubscription;
import com.e2open.watermill.proto.logistics.INTTRACWSubscriptionRequestChangeEvent;
import com.e2open.watermill.proto.logistics.SubscriptionMessage;
import com.inttra.mercury.cargo.visibility.config.CargoVisibilitySubscriptionConfig;
import com.inttra.mercury.cargo.visibility.config.PublisherInitializer;
import com.inttra.mercury.cargo.visibility.config.WatermillServiceConfig;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import io.grpc.ConnectivityState;
import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CargoVisibilitySubscriptionGrpcClientTest {
    @Mock AuthCredentials authCredentials;
    @Mock SQSClient sqsClient;
    @Mock CargoVisibilitySubscriptionConfig configuration;
    @Mock EventLogHandler eventLogHandler;
    @Mock PublisherInitializer publisherInit;
    @Mock PublisherGrpc.PublisherStub asyncStub;
    @Mock PublisherGrpc.PublisherBlockingStub blockingStub;
    @Mock ManagedChannel managedChannel;
    @Mock ResponseObserver responseObserver;
    @Mock StreamObserver<INTTRACWSubscriptionRequestChangeEvent> requestObserver;
    @Mock WatermillServiceConfig watermillServiceConfig;
    @Mock SQSConfig sqsConfig;

    CargoVisibilitySubscriptionGrpcClient client;

    @BeforeEach
    void setUp() throws Exception {
        when(publisherInit.getAsyncStub()).thenReturn(asyncStub);
        when(publisherInit.getBlockingStub()).thenReturn(blockingStub);
        when(publisherInit.getChannel()).thenReturn(managedChannel);
        when(configuration.getWatermillServiceConfig()).thenReturn(watermillServiceConfig);
        when(watermillServiceConfig.getHost()).thenReturn("localhost");
        when(watermillServiceConfig.getPort()).thenReturn(1234);
        when(configuration.getSqsPickupConfig()).thenReturn(sqsConfig);
        when(sqsConfig.getQueueUrl()).thenReturn("dummy-queue-url");
        when(managedChannel.getState(anyBoolean())).thenReturn(ConnectivityState.READY);
        when(asyncStub.withCallCredentials(any())).thenReturn(asyncStub);
        when(asyncStub.withCompression(any())).thenReturn(asyncStub);
        client = new CargoVisibilitySubscriptionGrpcClient(authCredentials, sqsClient, configuration, eventLogHandler, 2, 10, (millis) -> {});
        setPrivateField(client, "publisherInit", publisherInit);
        setPrivateField(client, "asyncStub", asyncStub);
        setPrivateField(client, "blockingStub", blockingStub);
        setPrivateField(client, "requestObserver", requestObserver);
        setPrivateField(client, "responseObserver", responseObserver);
    }

    @AfterEach
    void tearDown() {
        // Clean up if needed
    }

    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private boolean getResetStream() throws Exception {
        Field f = client.getClass().getDeclaredField("resetStream");
        f.setAccessible(true);
        return (boolean) f.get(client);
    }

    private void setResetStream(boolean value) throws Exception {
        Field f = client.getClass().getDeclaredField("resetStream");
        f.setAccessible(true);
        f.set(client, value);
    }

    @Test
    void invoke_success() {
        INTTRACWSubscriptionRequestChangeEvent event = INTTRACWSubscriptionRequestChangeEvent.newBuilder()
                .setMessageId("msgid")
                .addUpserts(CargowiseSubscription.newBuilder()
                        .setSubscription(SubscriptionMessage.newBuilder()
                                .addReferences(CWReference.newBuilder()
                                        .setReferenceType(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER)
                                        .setReferenceValue("BKG123")))
                        .build())
                .build();
        MetaData metaData = mock(MetaData.class);
        doNothing().when(requestObserver).onNext(any());
        client.invoke(event, metaData, "handle");
        verify(requestObserver).onNext(event);
    }

    @Test
    void invoke_emptyMessageId_throws() {
        INTTRACWSubscriptionRequestChangeEvent event = INTTRACWSubscriptionRequestChangeEvent.newBuilder().setMessageId("").build();
        assertThatThrownBy(() -> client.invoke(event, mock(MetaData.class), "h"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("messageId");
    }

    @Test
    void invoke_grpcStatusException_triggersReset() throws Exception {
        INTTRACWSubscriptionRequestChangeEvent event = INTTRACWSubscriptionRequestChangeEvent.newBuilder()
                .setMessageId("msgid")
                .addUpserts(CargowiseSubscription.newBuilder()
                        .setSubscription(SubscriptionMessage.newBuilder()
                                .addReferences(CWReference.newBuilder()
                                        .setReferenceType(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER)
                                        .setReferenceValue("BKG123")))
                        .build())
                .build();
        MetaData metaData = mock(MetaData.class);
        StatusRuntimeException ex = new StatusRuntimeException(Status.INTERNAL.withDescription("PROTOCOL_ERROR"));
        doThrow(ex).when(requestObserver).onNext(any());
        assertThatThrownBy(() -> client.invoke(event, metaData, "h"))
                .isInstanceOf(StatusRuntimeException.class);
        assertThat(getResetStream()).isTrue();
    }

    @Test
    void invoke_illegalStateException_triggersReset() throws Exception {
        INTTRACWSubscriptionRequestChangeEvent event = INTTRACWSubscriptionRequestChangeEvent.newBuilder()
                .setMessageId("msgid")
                .addUpserts(CargowiseSubscription.newBuilder()
                        .setSubscription(SubscriptionMessage.newBuilder()
                                .addReferences(CWReference.newBuilder()
                                        .setReferenceType(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER)
                                        .setReferenceValue("BKG123")))
                        .build())
                .build();
        MetaData metaData = mock(MetaData.class);
        doThrow(new IllegalStateException("closed")).when(requestObserver).onNext(any());
        assertThatThrownBy(() -> client.invoke(event, metaData, "h"))
                .isInstanceOf(IllegalStateException.class);
        assertThat(getResetStream()).isTrue();
    }

    @Test
    void invoke_otherException_triggersReset() throws Exception {
        INTTRACWSubscriptionRequestChangeEvent event = INTTRACWSubscriptionRequestChangeEvent.newBuilder()
                .setMessageId("msgid")
                .addUpserts(CargowiseSubscription.newBuilder()
                        .setSubscription(SubscriptionMessage.newBuilder()
                                .addReferences(CWReference.newBuilder()
                                        .setReferenceType(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER)
                                        .setReferenceValue("BKG123")))
                        .build())
                .build();
        MetaData metaData = mock(MetaData.class);
        doThrow(new RuntimeException("fail")).when(requestObserver).onNext(any());
        assertThatThrownBy(() -> client.invoke(event, metaData, "h"))
                .isInstanceOf(RuntimeException.class);
        assertThat(getResetStream()).isTrue();
    }

    @Test
    void handleStreamTermination_success() throws Exception {
        setResetStream(true);
        doNothing().when(requestObserver).onCompleted();
        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStub);
        when(blockingStub.withDeadline(any())).thenReturn(blockingStub);
        PingAck ack = PingAck.newBuilder().setErrorCode(PingAck.ErrorCode.OK).build();
        when(blockingStub.ping(any(PingReq.class))).thenReturn(ack);
        client.handleStreamTermination();
        assertThat(getResetStream()).isFalse();
    }

    @Test
    void handleStreamTermination_pingFails_retriesAndSetsReset() throws Exception {
        setResetStream(true);
        doNothing().when(requestObserver).onCompleted();
        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStub);
        when(blockingStub.withDeadline(any())).thenReturn(blockingStub);
        PingAck ack = PingAck.newBuilder().setErrorCode(PingAck.ErrorCode.UNAVAILABLE).build();
        when(blockingStub.ping(any(PingReq.class))).thenReturn(ack);
        client.handleStreamTermination();
        assertThat(getResetStream()).isTrue();
    }

    @Test
    void handleStreamTermination_pingThrowsException_setsReset() throws Exception {
        setResetStream(true);
        doNothing().when(requestObserver).onCompleted();
        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStub);
        when(blockingStub.withDeadline(any())).thenReturn(blockingStub);
        when(blockingStub.ping(any(PingReq.class))).thenThrow(new StatusRuntimeException(Status.UNAVAILABLE));
        client.handleStreamTermination();
        assertThat(getResetStream()).isTrue();
    }

    @Test
    void resetStream_setsFlag() throws Exception {
        setResetStream(false);
        client.resetStream();
        assertThat(getResetStream()).isTrue();
    }
}
