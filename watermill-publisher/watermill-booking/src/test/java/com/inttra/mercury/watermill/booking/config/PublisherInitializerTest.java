package com.inttra.mercury.watermill.booking.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.e2open.watermill.proto.api.PublisherGrpc;

import io.grpc.ManagedChannel;

/**
 * Unit tests for PublisherInitializer class.
 * Covers singleton pattern, channel initialization, stub creation, and all getter methods.
 * Note: This class uses static fields, so tests may affect each other's state.
 */
@ExtendWith(MockitoExtension.class)
class PublisherInitializerTest {

    @Mock
    private WatermillBookingConfig config;

    @Mock
    private WatermillServiceConfig watermillServiceConfig;

    @Mock
    private ManagedChannel mockChannel;

    @BeforeEach
    void setUp() {
        // Setup mock behavior
        lenient().when(config.getWatermillServiceConfig()).thenReturn(watermillServiceConfig);
        lenient().when(watermillServiceConfig.getHost()).thenReturn("localhost");
        lenient().when(watermillServiceConfig.getPort()).thenReturn(8080);
    }

    @Test
    void shouldGetSingletonInstance() {
        // Execute
        PublisherInitializer instance1 = PublisherInitializer.getPublisherInitSingleton();
        PublisherInitializer instance2 = PublisherInitializer.getPublisherInitSingleton();

        // Verify - both calls return the same instance (singleton pattern)
        assertNotNull(instance1);
        assertNotNull(instance2);
        assertSame(instance1, instance2, "Should return the same singleton instance");
    }

    @Test
    void shouldInitializeChannelWithConfiguration() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Execute
        ManagedChannel result = initializer.initializeChannel(config);

        // Verify
        assertNotNull(result);
        verify(config, atLeastOnce()).getWatermillServiceConfig();
        verify(watermillServiceConfig, atLeastOnce()).getHost();
        verify(watermillServiceConfig, atLeastOnce()).getPort();
    }

    @Test
    void shouldReinitializeExistingChannel() {
        // Setup - Initialize channel first time
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();
        ManagedChannel firstChannel = initializer.initializeChannel(config);
        assertNotNull(firstChannel);

        // Execute - Initialize channel second time (should shutdown first channel)
        ManagedChannel secondChannel = initializer.initializeChannel(config);

        // Verify - new channel created
        assertNotNull(secondChannel);
        verify(config, atLeastOnce()).getWatermillServiceConfig();
    }

    @Test
    void shouldGetChannelAfterInitialization() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();
        ManagedChannel initializedChannel = initializer.initializeChannel(config);

        // Execute
        ManagedChannel retrievedChannel = initializer.getChannel();

        // Verify
        assertNotNull(retrievedChannel);
        assertSame(initializedChannel, retrievedChannel, "Should return the same channel instance");
    }

    @Test
    void shouldInitializeAsyncStubWithChannel() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Execute
        PublisherGrpc.PublisherStub asyncStub = initializer.initAsyncStub(mockChannel);

        // Verify
        assertNotNull(asyncStub);
    }

    @Test
    void shouldInitializeBlockingStubWithChannel() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Execute
        PublisherGrpc.PublisherBlockingStub blockingStub = initializer.initBlockingStub(mockChannel);

        // Verify
        assertNotNull(blockingStub);
    }

    @Test
    void shouldGetAsyncStubAfterInitialization() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();
        PublisherGrpc.PublisherStub createdStub = initializer.initAsyncStub(mockChannel);

        // Execute
        PublisherGrpc.PublisherStub retrievedStub = initializer.getAsyncStub();

        // Verify
        assertNotNull(retrievedStub);
        assertSame(createdStub, retrievedStub, "Should return the same async stub instance");
    }

    @Test
    void shouldGetBlockingStubAfterInitialization() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();
        PublisherGrpc.PublisherBlockingStub createdStub = initializer.initBlockingStub(mockChannel);

        // Execute
        PublisherGrpc.PublisherBlockingStub retrievedStub = initializer.getBlockingStub();

        // Verify
        assertNotNull(retrievedStub);
        assertSame(createdStub, retrievedStub, "Should return the same blocking stub instance");
    }

    @Test
    void shouldReinitializeAsyncStubWithNewChannel() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();
        PublisherGrpc.PublisherStub firstStub = initializer.initAsyncStub(mockChannel);
        assertNotNull(firstStub);

        // Execute - reinitialize with the same channel
        PublisherGrpc.PublisherStub secondStub = initializer.initAsyncStub(mockChannel);

        // Verify - new stub created
        assertNotNull(secondStub);
        assertNotSame(firstStub, secondStub, "Should create a new async stub instance");
    }

    @Test
    void shouldReinitializeBlockingStubWithNewChannel() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();
        PublisherGrpc.PublisherBlockingStub firstStub = initializer.initBlockingStub(mockChannel);
        assertNotNull(firstStub);

        // Execute - reinitialize with the same channel
        PublisherGrpc.PublisherBlockingStub secondStub = initializer.initBlockingStub(mockChannel);

        // Verify - new stub created
        assertNotNull(secondStub);
        assertNotSame(firstStub, secondStub, "Should create a new blocking stub instance");
    }

    @Test
    void shouldInitializeChannelWithDifferentHostAndPort() {
        // Setup - configure different host and port
        when(watermillServiceConfig.getHost()).thenReturn("remote-host");
        when(watermillServiceConfig.getPort()).thenReturn(9090);
        
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Execute
        ManagedChannel result = initializer.initializeChannel(config);

        // Verify
        assertNotNull(result);
        verify(watermillServiceConfig, atLeastOnce()).getHost();
        verify(watermillServiceConfig, atLeastOnce()).getPort();
    }

    @Test
    void shouldHandleMultipleChannelInitializationCycles() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Execute - Initialize channel multiple times
        ManagedChannel channel1 = initializer.initializeChannel(config);
        assertNotNull(channel1);
        
        ManagedChannel channel2 = initializer.initializeChannel(config);
        assertNotNull(channel2);
        
        ManagedChannel channel3 = initializer.initializeChannel(config);
        assertNotNull(channel3);

        // Verify - config was called multiple times
        verify(config, atLeast(3)).getWatermillServiceConfig();
    }

    @Test
    void shouldCreateBothStubsForSameChannel() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Execute - Create both async and blocking stubs for the same channel
        PublisherGrpc.PublisherStub asyncStub = initializer.initAsyncStub(mockChannel);
        PublisherGrpc.PublisherBlockingStub blockingStub = initializer.initBlockingStub(mockChannel);

        // Verify
        assertNotNull(asyncStub);
        assertNotNull(blockingStub);
        
        // Verify getters return the same instances
        assertSame(asyncStub, initializer.getAsyncStub());
        assertSame(blockingStub, initializer.getBlockingStub());
    }

    @Test
    void shouldMaintainSingletonAcrossMultipleGetCalls() {
        // Execute - Get singleton multiple times
        PublisherInitializer instance1 = PublisherInitializer.getPublisherInitSingleton();
        PublisherInitializer instance2 = PublisherInitializer.getPublisherInitSingleton();
        PublisherInitializer instance3 = PublisherInitializer.getPublisherInitSingleton();

        // Verify - all are the same instance
        assertSame(instance1, instance2);
        assertSame(instance2, instance3);
        assertSame(instance1, instance3);
    }

    @Test
    void shouldInitializeChannelAndRetrieveItImmediately() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Execute
        ManagedChannel initializedChannel = initializer.initializeChannel(config);
        ManagedChannel retrievedChannel = initializer.getChannel();

        // Verify - both references point to the same channel
        assertNotNull(initializedChannel);
        assertNotNull(retrievedChannel);
        assertSame(initializedChannel, retrievedChannel);
    }

    @Test
    void shouldCreateStubsIndependently() {
        // Setup
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();
        ManagedChannel channel1 = mock(ManagedChannel.class);
        ManagedChannel channel2 = mock(ManagedChannel.class);

        // Execute - create async stub with channel1 and blocking stub with channel2
        PublisherGrpc.PublisherStub asyncStub = initializer.initAsyncStub(channel1);
        PublisherGrpc.PublisherBlockingStub blockingStub = initializer.initBlockingStub(channel2);

        // Verify - both stubs created successfully
        assertNotNull(asyncStub);
        assertNotNull(blockingStub);
        assertSame(asyncStub, initializer.getAsyncStub());
        assertSame(blockingStub, initializer.getBlockingStub());
    }
}
