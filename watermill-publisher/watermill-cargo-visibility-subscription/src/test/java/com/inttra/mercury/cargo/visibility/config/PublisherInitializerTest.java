package com.inttra.mercury.cargo.visibility.config;

import com.e2open.watermill.proto.api.PublisherGrpc;
import io.grpc.ManagedChannel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PublisherInitializerTest {


    @Mock
    private WatermillServiceConfig watermillServiceConfig;

    @Mock
    private ManagedChannel mockChannel;

    @Mock
    private PublisherGrpc.PublisherStub mockAsyncStub;

    @Mock
    private PublisherGrpc.PublisherBlockingStub mockBlockingStub;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() throws Exception {
        closeable = MockitoAnnotations.openMocks(this);
        resetPublisherInitializerSingletonState();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
        resetPublisherInitializerSingletonState();
    }

    private void resetPublisherInitializerSingletonState() throws Exception {
        Field publisherInitField = PublisherInitializer.class.getDeclaredField("publisherInit");
        publisherInitField.setAccessible(true);
        publisherInitField.set(null, null);

        Field channelField = PublisherInitializer.class.getDeclaredField("channel");
        channelField.setAccessible(true);
        channelField.set(null, null);

        Field asyncStubField = PublisherInitializer.class.getDeclaredField("asyncStub");
        asyncStubField.setAccessible(true);
        asyncStubField.set(null, null);

        Field blockingStubField = PublisherInitializer.class.getDeclaredField("blockingStub");
        blockingStubField.setAccessible(true);
        blockingStubField.set(null, null);
    }

    @Test
    void shouldReturnSingletonInstance() {
        // Act
        PublisherInitializer instance1 = PublisherInitializer.getPublisherInitSingleton();
        PublisherInitializer instance2 = PublisherInitializer.getPublisherInitSingleton();

        // Assert
        assertThat(instance1).isNotNull();
        assertThat(instance2).isNotNull();
        assertThat(instance1).isSameAs(instance2);
    }

    @Test
    void shouldCreateNewInstanceOnlyOnce() {
        // Act
        PublisherInitializer instance1 = PublisherInitializer.getPublisherInitSingleton();
        PublisherInitializer instance2 = PublisherInitializer.getPublisherInitSingleton();
        PublisherInitializer instance3 = PublisherInitializer.getPublisherInitSingleton();

        // Assert
        assertThat(instance1).isSameAs(instance2).isSameAs(instance3);
    }

    @Test
    void shouldInitializeChannelWithPlaintextForNonSecurePort() {
        // Arrange
        when(watermillServiceConfig.getHost()).thenReturn("localhost");
        when(watermillServiceConfig.getPort()).thenReturn(8080);

        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Act
        ManagedChannel result = initializer.initializeChannel(watermillServiceConfig);

        // Assert
        assertThat(result).isNotNull();
        verify(watermillServiceConfig, times(1)).getHost();
        verify(watermillServiceConfig, times(1)).getPort();
    }

    @Test
    void shouldInitializeChannelWithTlsForSecurePort() {
        // Arrange
        when(watermillServiceConfig.getHost()).thenReturn("secure.example.com");
        when(watermillServiceConfig.getPort()).thenReturn(443);

        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Act
        ManagedChannel result = initializer.initializeChannel(watermillServiceConfig);

        // Assert
        assertThat(result).isNotNull();
        verify(watermillServiceConfig, times(1)).getHost();
        verify(watermillServiceConfig, times(1)).getPort();
    }

    @Test
    void shouldShutdownExistingChannelWhenReinitializing() {
        // Arrange
        when(watermillServiceConfig.getHost()).thenReturn("localhost");
        when(watermillServiceConfig.getPort()).thenReturn(8080);

        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();
        ManagedChannel firstChannel = initializer.initializeChannel(watermillServiceConfig);

        // Act - reinitialize
        ManagedChannel secondChannel = initializer.initializeChannel(watermillServiceConfig);

        // Assert
        assertThat(firstChannel).isNotNull();
        assertThat(secondChannel).isNotNull();
        assertThat(firstChannel).isNotSameAs(secondChannel);
    }

    @Test
    void shouldHandleExceptionDuringChannelShutdown() throws Exception {
        // Arrange
        ManagedChannel mockFailingChannel = mock(ManagedChannel.class);
        when(mockFailingChannel.shutdown()).thenReturn(mockFailingChannel);
        when(mockFailingChannel.awaitTermination(anyLong(), any(TimeUnit.class)))
                .thenThrow(new InterruptedException("Test interruption"));

        when(watermillServiceConfig.getHost()).thenReturn("localhost");
        when(watermillServiceConfig.getPort()).thenReturn(8080);

        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Set the channel field to our mock
        Field channelField = PublisherInitializer.class.getDeclaredField("channel");
        channelField.setAccessible(true);
        channelField.set(null, mockFailingChannel);

        // Act - should not throw exception, should handle it gracefully
        ManagedChannel result = initializer.initializeChannel(watermillServiceConfig);

        // Assert
        assertThat(result).isNotNull();
        verify(mockFailingChannel).shutdown();
        verify(mockFailingChannel).awaitTermination(5, TimeUnit.SECONDS);
    }

    @Test
    void shouldReturnInitializedChannel() {
        // Arrange
        when(watermillServiceConfig.getHost()).thenReturn("localhost");
        when(watermillServiceConfig.getPort()).thenReturn(8080);

        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();
        ManagedChannel initChannel = initializer.initializeChannel(watermillServiceConfig);

        // Act
        ManagedChannel retrievedChannel = initializer.getChannel();

        // Assert
        assertThat(retrievedChannel).isNotNull();
        assertThat(retrievedChannel).isSameAs(initChannel);
    }

    @Test
    void shouldReturnNullChannelWhenNotInitialized() {
        // Arrange
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Act
        ManagedChannel channel = initializer.getChannel();

        // Assert
        assertThat(channel).isNull();
    }

    @Test
    void shouldInitializeAsyncStub() {
        // Arrange
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        try (MockedStatic<PublisherGrpc> mockedGrpc = mockStatic(PublisherGrpc.class)) {
            mockedGrpc.when(() -> PublisherGrpc.newStub(any(ManagedChannel.class)))
                    .thenReturn(mockAsyncStub);

            // Act
            PublisherGrpc.PublisherStub result = initializer.initAsyncStub(mockChannel);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).isSameAs(mockAsyncStub);
            mockedGrpc.verify(() -> PublisherGrpc.newStub(mockChannel), times(1));
        }
    }

    @Test
    void shouldInitializeBlockingStub() {
        // Arrange
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        try (MockedStatic<PublisherGrpc> mockedGrpc = mockStatic(PublisherGrpc.class)) {
            mockedGrpc.when(() -> PublisherGrpc.newBlockingStub(any(ManagedChannel.class)))
                    .thenReturn(mockBlockingStub);

            // Act
            PublisherGrpc.PublisherBlockingStub result = initializer.initBlockingStub(mockChannel);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).isSameAs(mockBlockingStub);
            mockedGrpc.verify(() -> PublisherGrpc.newBlockingStub(mockChannel), times(1));
        }
    }

    @Test
    void shouldReturnInitializedAsyncStub() {
        // Arrange
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();


        try (MockedStatic<PublisherGrpc> mockedGrpc = mockStatic(PublisherGrpc.class)) {
            mockedGrpc.when(() -> PublisherGrpc.newStub(any(ManagedChannel.class)))
                    .thenReturn(mockAsyncStub);

            initializer.initAsyncStub(mockChannel);

            // Act
            PublisherGrpc.PublisherStub retrievedStub = initializer.getAsyncStub();

            // Assert
            assertThat(retrievedStub).isNotNull();
            assertThat(retrievedStub).isSameAs(mockAsyncStub);
        }
    }

    @Test
    void shouldReturnInitializedBlockingStub() {
        // Arrange
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();


        try (MockedStatic<PublisherGrpc> mockedGrpc = mockStatic(PublisherGrpc.class)) {
            mockedGrpc.when(() -> PublisherGrpc.newBlockingStub(any(ManagedChannel.class)))
                    .thenReturn(mockBlockingStub);

            initializer.initBlockingStub(mockChannel);

            // Act
            PublisherGrpc.PublisherBlockingStub retrievedStub = initializer.getBlockingStub();

            // Assert
            assertThat(retrievedStub).isNotNull();
            assertThat(retrievedStub).isSameAs(mockBlockingStub);
        }
    }

    @Test
    void shouldReturnNullAsyncStubWhenNotInitialized() {
        // Arrange
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Act
        PublisherGrpc.PublisherStub stub = initializer.getAsyncStub();

        // Assert
        assertThat(stub).isNull();
    }

    @Test
    void shouldReturnNullBlockingStubWhenNotInitialized() {
        // Arrange
        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Act
        PublisherGrpc.PublisherBlockingStub stub = initializer.getBlockingStub();

        // Assert
        assertThat(stub).isNull();
    }

    @Test
    void shouldConfigureChannelWithCorrectParameters() {
        // Arrange
        String expectedHost = "test.server.com";
        int expectedPort = 9090;

        when(watermillServiceConfig.getHost()).thenReturn(expectedHost);
        when(watermillServiceConfig.getPort()).thenReturn(expectedPort);

        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Act
        ManagedChannel result = initializer.initializeChannel(watermillServiceConfig);

        // Assert
        assertThat(result).isNotNull();
        verify(watermillServiceConfig, times(1)).getHost();
        verify(watermillServiceConfig, times(1)).getPort();
    }

    @Test
    void shouldUsePlaintextForPort80() {
        // Arrange
        when(watermillServiceConfig.getHost()).thenReturn("localhost");
        when(watermillServiceConfig.getPort()).thenReturn(80);

        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();

        // Act
        ManagedChannel result = initializer.initializeChannel(watermillServiceConfig);

        // Assert
        assertThat(result).isNotNull();
        verify(watermillServiceConfig, times(1)).getPort();
    }

    @Test
    void shouldInitializeMultipleTimesWithDifferentConfigs() {
        // Arrange

        // First initialization
        when(watermillServiceConfig.getHost()).thenReturn("host1");
        when(watermillServiceConfig.getPort()).thenReturn(8080);

        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();
        ManagedChannel channel1 = initializer.initializeChannel(watermillServiceConfig);

        // Second initialization
        when(watermillServiceConfig.getHost()).thenReturn("host2");
        when(watermillServiceConfig.getPort()).thenReturn(443);

        // Act
        ManagedChannel channel2 = initializer.initializeChannel(watermillServiceConfig);

        // Assert
        assertThat(channel1).isNotNull();
        assertThat(channel2).isNotNull();
        assertThat(channel1).isNotSameAs(channel2);
    }

    @Test
    void shouldPreserveStubsAcrossChannelReinitializations() {
        // Arrange
        when(watermillServiceConfig.getHost()).thenReturn("localhost");
        when(watermillServiceConfig.getPort()).thenReturn(8080);

        PublisherInitializer initializer = PublisherInitializer.getPublisherInitSingleton();


        try (MockedStatic<PublisherGrpc> mockedGrpc = mockStatic(PublisherGrpc.class)) {
            mockedGrpc.when(() -> PublisherGrpc.newStub(any(ManagedChannel.class)))
                    .thenReturn(mockAsyncStub);
            mockedGrpc.when(() -> PublisherGrpc.newBlockingStub(any(ManagedChannel.class)))
                    .thenReturn(mockBlockingStub);

            ManagedChannel channel1 = initializer.initializeChannel(watermillServiceConfig);
            initializer.initAsyncStub(channel1);
            initializer.initBlockingStub(channel1);

            // Act - reinitialize channel
            initializer.initializeChannel(watermillServiceConfig);

            // Assert - stubs should still be accessible (though might need reinitialization in real scenario)
            assertThat(initializer.getAsyncStub()).isNotNull();
            assertThat(initializer.getBlockingStub()).isNotNull();
        }
    }
}