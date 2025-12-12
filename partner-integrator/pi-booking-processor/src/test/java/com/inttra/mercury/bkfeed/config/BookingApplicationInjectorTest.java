package com.inttra.mercury.bkfeed.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.inttra.mercury.bkfeed.listener.BookingFeedTask;
import com.inttra.mercury.bkfeed.listener.MQListener;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.listener.mq.MQConfig;
import com.inttra.mercury.common.listener.mq.MQService;

import io.dropwizard.core.setup.Environment;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BookingApplicationInjectorTest {

    @Mock
    private BookingApplicationConfig mockConfig;

    @Mock
    private Environment mockEnvironment;

    @Mock
    private BookingFeedTask mockBookingFeedTask;

    @Mock
    private MQConfig mockMqConfig;

    @Test
    void testGenerator_ShouldCreateInjectorInstance() {
        // Act
        BookingApplicationInjector result = BookingApplicationInjector.generator(mockConfig, mockEnvironment);

        // Assert
        assertNotNull(result, "Generator should create a non-null injector instance");
    }

    @Test
    void testGenerator_ShouldReturnNewInstanceEachTime() {
        // Act
        BookingApplicationInjector result1 = BookingApplicationInjector.generator(mockConfig, mockEnvironment);
        BookingApplicationInjector result2 = BookingApplicationInjector.generator(mockConfig, mockEnvironment);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertNotSame(result1, result2, "Generator should return new instances each time");
    }

    @Test
    void testBridgeListener_WithSingleThread_ShouldCreateOneListener() throws Exception {
        // Arrange
        when(mockConfig.getListenerThreads()).thenReturn(1);
        when(mockConfig.getMqPickupConfig()).thenReturn(mockMqConfig);
        
        BookingApplicationInjector injector = new BookingApplicationInjector(mockConfig, mockEnvironment);

        // Act - Mock MQService constructor to prevent real MQ connections
        try (MockedConstruction<MQService> mqServiceMock = mockConstruction(MQService.class)) {
            List<Listener> listeners = injector.bridgeListener(mockBookingFeedTask, mockConfig);

            // Assert
            assertNotNull(listeners, "Listener list should not be null");
            assertEquals(1, listeners.size(), "Should create exactly one listener");
            assertTrue(listeners.get(0) instanceof MQListener, "Listener should be instance of MQListener");
        }
    }

    @Test
    void testBridgeListener_WithMultipleThreads_ShouldCreateMultipleListeners() throws Exception {
        // Arrange
        when(mockConfig.getListenerThreads()).thenReturn(3);
        when(mockConfig.getMqPickupConfig()).thenReturn(mockMqConfig);
        
        BookingApplicationInjector injector = new BookingApplicationInjector(mockConfig, mockEnvironment);

        // Act - Mock MQService constructor to prevent real MQ connections
        try (MockedConstruction<MQService> mqServiceMock = mockConstruction(MQService.class)) {
            List<Listener> listeners = injector.bridgeListener(mockBookingFeedTask, mockConfig);

            // Assert
            assertNotNull(listeners, "Listener list should not be null");
            assertEquals(3, listeners.size(), "Should create exactly three listeners");
            for (Listener listener : listeners) {
                assertTrue(listener instanceof MQListener, "All listeners should be instances of MQListener");
            }
        }
    }

    @Test
    void testBridgeListener_WithZeroThreads_ShouldCreateEmptyList() throws Exception {
        // Arrange
        when(mockConfig.getListenerThreads()).thenReturn(0);
        when(mockConfig.getMqPickupConfig()).thenReturn(mockMqConfig);
        
        BookingApplicationInjector injector = new BookingApplicationInjector(mockConfig, mockEnvironment);

        // Act - Mock MQService constructor to prevent real MQ connections
        try (MockedConstruction<MQService> mqServiceMock = mockConstruction(MQService.class)) {
            List<Listener> listeners = injector.bridgeListener(mockBookingFeedTask, mockConfig);

            // Assert
            assertNotNull(listeners, "Listener list should not be null");
            assertTrue(listeners.isEmpty(), "Should create an empty list with zero threads");
        }
    }

    @Test
    void testBridgeListener_WithFiveThreads_ShouldCreateFiveListeners() throws Exception {
        // Arrange
        when(mockConfig.getListenerThreads()).thenReturn(5);
        when(mockConfig.getMqPickupConfig()).thenReturn(mockMqConfig);
        
        BookingApplicationInjector injector = new BookingApplicationInjector(mockConfig, mockEnvironment);

        // Act - Mock MQService constructor to prevent real MQ connections
        try (MockedConstruction<MQService> mqServiceMock = mockConstruction(MQService.class)) {
            List<Listener> listeners = injector.bridgeListener(mockBookingFeedTask, mockConfig);

            // Assert
            assertNotNull(listeners, "Listener list should not be null");
            assertEquals(5, listeners.size(), "Should create exactly five listeners");
        }
    }

    @Test
    void testBridgeListener_VerifiesCorrectNumberOfMQServiceInstances() throws Exception {
        // Arrange
        when(mockConfig.getListenerThreads()).thenReturn(2);
        when(mockConfig.getMqPickupConfig()).thenReturn(mockMqConfig);
        
        BookingApplicationInjector injector = new BookingApplicationInjector(mockConfig, mockEnvironment);

        // Act - Mock MQService constructor to prevent real MQ connections
        try (MockedConstruction<MQService> mqServiceMock = mockConstruction(MQService.class)) {
            List<Listener> listeners = injector.bridgeListener(mockBookingFeedTask, mockConfig);

            // Assert
            assertEquals(2, mqServiceMock.constructed().size(), "Should create two MQService instances");
            assertEquals(2, listeners.size(), "Should create two listeners");
        }
    }

    @Test
    void testBridgeListener_WhenMQServiceThrowsException_ShouldWrapInRuntimeException() {
        // Arrange
        when(mockConfig.getListenerThreads()).thenReturn(1);
        when(mockConfig.getMqPickupConfig()).thenThrow(new RuntimeException("MQ Config error"));
        
        BookingApplicationInjector injector = new BookingApplicationInjector(mockConfig, mockEnvironment);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            injector.bridgeListener(mockBookingFeedTask, mockConfig);
        });
        
        assertTrue(exception.getMessage().contains("MQ Config error"), 
                   "Exception should contain original error message");
    }
}

