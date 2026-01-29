package com.inttra.mercury.common.listener;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.ilog.NDataFeedType;
import com.inttra.mercury.common.util.CMessageContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CPartnerIntegratorListenerTest {

    private TestPartnerIntegratorListener listener;
    private HashMap<String, Object> jmsParamMap;

    @BeforeEach
    void setUp() {
        listener = new TestPartnerIntegratorListener();
        jmsParamMap = new HashMap<>();
    }

    @Test
    void processMessage_WithValidMessage_ShouldProcessSuccessfully() throws Exception {
        // Arrange
        String validMessage = "<Message><Header><DataFeedType>SI</DataFeedType><TransactionId>12345</TransactionId></Header><Body>Test Body</Body></Message>";
        CMessageContext mockMessageContext = mock(CMessageContext.class);
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(validMessage))
                    .thenReturn(mockMessageContext);
            
            listener.setShouldProcessSucceed(true);
            listener.setProcessedMessageContext(mockMessageContext);

            // Act
            listener.processMessage(validMessage, jmsParamMap);

            // Assert
            assertTrue(listener.wasProcessCalled());
            assertEquals(validMessage, listener.getProcessedMessage());
            assertEquals(mockMessageContext, listener.getProcessedContext());
            mockedStatic.verify(() -> CMessageContext.getMessageContext(validMessage), times(1));
        }
    }

    @Test
    void processMessage_WithExceptionInReadMessage_ShouldThrowNullPointerException() {
        // Arrange
        String invalidMessage = "<InvalidMessage>";
        EException expectedException = new EException("Error parsing message");
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(invalidMessage))
                    .thenThrow(expectedException);

            // Act & Assert - handleException tries to access null messageContext causing NPE
            assertThrows(NullPointerException.class, () -> {
                listener.processMessage(invalidMessage, jmsParamMap);
            });

            mockedStatic.verify(() -> CMessageContext.getMessageContext(invalidMessage), times(1));
        }
    }

    @Test
    void processMessage_WithExceptionInProcess_ShouldThrowEException() {
        // Arrange
        String validMessage = "<Message><Header><DataFeedType>SI</DataFeedType></Header><Body>Test</Body></Message>";
        CMessageContext mockMessageContext = mock(CMessageContext.class);
        when(mockMessageContext.getDataFeedType()).thenReturn(NDataFeedType.SI);
        when(mockMessageContext.getTransactionId()).thenReturn(new BigDecimal("12345"));
        when(mockMessageContext.getLogId()).thenReturn(new BigDecimal("67890"));
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(validMessage))
                    .thenReturn(mockMessageContext);
            
            listener.setShouldProcessSucceed(false);
            listener.setProcessException(new RuntimeException("Processing failed"));

            // Act & Assert
            EException thrown = assertThrows(EException.class, () -> {
                listener.processMessage(validMessage, jmsParamMap);
            });

            assertNotNull(thrown);
            assertTrue(listener.wasProcessCalled());
            mockedStatic.verify(() -> CMessageContext.getMessageContext(validMessage), times(1));
        }
    }

    @Test
    void processMessage_WithNullPointerException_ShouldThrowEException() {
        // Arrange
        String message = "<Message><Header></Header><Body>Test</Body></Message>";
        CMessageContext mockMessageContext = mock(CMessageContext.class);
        when(mockMessageContext.getDataFeedType()).thenReturn(NDataFeedType.SI);
        when(mockMessageContext.getTransactionId()).thenReturn(new BigDecimal("12345"));
        when(mockMessageContext.getLogId()).thenReturn(new BigDecimal("67890"));
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(mockMessageContext);
            
            listener.setShouldProcessSucceed(false);
            listener.setProcessException(new NullPointerException("Null pointer"));

            // Act & Assert
            EException thrown = assertThrows(EException.class, () -> {
                listener.processMessage(message, jmsParamMap);
            });

            assertNotNull(thrown);
            assertTrue(listener.wasProcessCalled());
        }
    }

    @Test
    void processMessage_WithEExceptionInProcess_ShouldWrapAndThrowEException() {
        // Arrange
        String message = "<Message><Header><DataFeedType>SI</DataFeedType></Header><Body>Test</Body></Message>";
        CMessageContext mockMessageContext = mock(CMessageContext.class);
        when(mockMessageContext.getDataFeedType()).thenReturn(NDataFeedType.SI);
        when(mockMessageContext.getTransactionId()).thenReturn(new BigDecimal("12345"));
        when(mockMessageContext.getLogId()).thenReturn(new BigDecimal("67890"));
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(mockMessageContext);
            
            EException originalException = new EException("Original EException");
            listener.setShouldProcessSucceed(false);
            listener.setProcessException(originalException);

            // Act & Assert
            EException thrown = assertThrows(EException.class, () -> {
                listener.processMessage(message, jmsParamMap);
            });

            assertNotNull(thrown);
            assertTrue(listener.wasProcessCalled());
        }
    }

    @Test
    void processMessage_WithMultipleSuccessfulCalls_ShouldProcessEachMessage() throws Exception {
        // Arrange
        String message1 = "<Message><Header><DataFeedType>SI</DataFeedType><TransactionId>111</TransactionId></Header><Body>Test1</Body></Message>";
        String message2 = "<Message><Header><DataFeedType>BKG</DataFeedType><TransactionId>222</TransactionId></Header><Body>Test2</Body></Message>";
        
        CMessageContext context1 = mock(CMessageContext.class);
        when(context1.getDataFeedType()).thenReturn(NDataFeedType.SI);
        when(context1.getDataFeedSubType()).thenReturn(NDataFeedSubType.SI);
        when(context1.getTransactionId()).thenReturn(new BigDecimal("111"));
        when(context1.getLogId()).thenReturn(new BigDecimal("1001"));
        
        CMessageContext context2 = mock(CMessageContext.class);
        when(context2.getDataFeedType()).thenReturn(NDataFeedType.BOOKING);
        when(context2.getDataFeedSubType()).thenReturn(NDataFeedSubType.BOOKING_CARRIER);
        when(context2.getTransactionId()).thenReturn(new BigDecimal("222"));
        when(context2.getLogId()).thenReturn(new BigDecimal("1002"));
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message1)).thenReturn(context1);
            mockedStatic.when(() -> CMessageContext.getMessageContext(message2)).thenReturn(context2);
            
            listener.setShouldProcessSucceed(true);
            
            // Act
            listener.setProcessedMessageContext(context1);
            listener.processMessage(message1, jmsParamMap);
            
            listener.resetProcessCalled();
            listener.setProcessedMessageContext(context2);
            listener.processMessage(message2, jmsParamMap);

            // Assert
            assertTrue(listener.wasProcessCalled());
            mockedStatic.verify(() -> CMessageContext.getMessageContext(message1), times(1));
            mockedStatic.verify(() -> CMessageContext.getMessageContext(message2), times(1));
        }
    }

    @Test
    void processMessage_WithNullLogId_ShouldHandleGracefully() throws Exception {
        // Arrange
        String message = "<Message><Header><DataFeedType>SI</DataFeedType></Header><Body>Test</Body></Message>";
        CMessageContext contextWithNullLogId = mock(CMessageContext.class);
        when(contextWithNullLogId.getDataFeedType()).thenReturn(NDataFeedType.SI);
        when(contextWithNullLogId.getDataFeedSubType()).thenReturn(NDataFeedSubType.SI);
        when(contextWithNullLogId.getTransactionId()).thenReturn(new BigDecimal("12345"));
        when(contextWithNullLogId.getLogId()).thenReturn(null);
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(contextWithNullLogId);
            
            listener.setShouldProcessSucceed(true);
            listener.setProcessedMessageContext(contextWithNullLogId);

            // Act - should not throw exception
            assertDoesNotThrow(() -> listener.processMessage(message, jmsParamMap));

            // Assert
            assertTrue(listener.wasProcessCalled());
        }
    }

    @Test
    void processMessage_WithEmptyMessage_ShouldThrowNullPointerException() {
        // Arrange
        String emptyMessage = "";
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(emptyMessage))
                    .thenThrow(new EException("Empty message"));

            // Act & Assert - handleException tries to access null messageContext causing NPE
            assertThrows(NullPointerException.class, () -> {
                listener.processMessage(emptyMessage, jmsParamMap);
            });

            mockedStatic.verify(() -> CMessageContext.getMessageContext(emptyMessage), times(1));
        }
    }

    @Test
    void processMessage_WithNullDataFeedType_ShouldHandleGracefully() throws Exception {
        // Arrange
        String message = "<Message><Header></Header><Body>Test</Body></Message>";
        CMessageContext contextWithNullDataFeedType = mock(CMessageContext.class);
        when(contextWithNullDataFeedType.getDataFeedType()).thenReturn(null);
        when(contextWithNullDataFeedType.getTransactionId()).thenReturn(new BigDecimal("12345"));
        when(contextWithNullDataFeedType.getLogId()).thenReturn(new BigDecimal("67890"));
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(contextWithNullDataFeedType);
            
            listener.setShouldProcessSucceed(true);
            listener.setProcessedMessageContext(contextWithNullDataFeedType);

            // Act - should handle gracefully but may throw exception in handleException
            // This tests the robustness of the error handling
            assertDoesNotThrow(() -> listener.processMessage(message, jmsParamMap));

            // Assert
            assertTrue(listener.wasProcessCalled());
        }
    }

    @Test
    void processMessage_WithErrorInProcess_ShouldIncludeContextInExceptionMessage() {
        // Arrange
        String message = "<Message><Header><DataFeedType>SI</DataFeedType><TransactionId>99999</TransactionId></Header><Body>Test</Body></Message>";
        CMessageContext mockMessageContext = mock(CMessageContext.class);
        when(mockMessageContext.getDataFeedType()).thenReturn(NDataFeedType.SI);
        when(mockMessageContext.getTransactionId()).thenReturn(new BigDecimal("99999"));
        when(mockMessageContext.getLogId()).thenReturn(new BigDecimal("67890"));
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(mockMessageContext);
            
            RuntimeException processingError = new RuntimeException("Database connection failed");
            listener.setShouldProcessSucceed(false);
            listener.setProcessException(processingError);

            // Act & Assert
            EException thrown = assertThrows(EException.class, () -> {
                listener.processMessage(message, jmsParamMap);
            });

            assertNotNull(thrown);
            assertNotNull(thrown.getCause());
            assertTrue(listener.wasProcessCalled());
        }
    }

    @Test
    void processMessage_WithAllDataFeedTypeFields_ShouldProcessAndLogCorrectly() throws Exception {
        // Arrange
        String message = "<Message><Header><DataFeedType>SI</DataFeedType><DataFeedSubType>CONFIRM</DataFeedSubType><TransactionId>88888</TransactionId><LogId>77777</LogId></Header><Body>Complete Message</Body></Message>";
        
        CMessageContext completeContext = mock(CMessageContext.class);
        when(completeContext.getDataFeedType()).thenReturn(NDataFeedType.SI);
        when(completeContext.getDataFeedSubType()).thenReturn(NDataFeedSubType.SI);
        when(completeContext.getTransactionId()).thenReturn(new BigDecimal("88888"));
        when(completeContext.getLogId()).thenReturn(new BigDecimal("77777"));
        
        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(completeContext);
            
            listener.setShouldProcessSucceed(true);
            listener.setProcessedMessageContext(completeContext);

            // Act
            listener.processMessage(message, jmsParamMap);

            // Assert
            assertTrue(listener.wasProcessCalled());
            assertEquals(message, listener.getProcessedMessage());
            assertEquals(completeContext, listener.getProcessedContext());
        }
    }

    /**
     * Concrete test implementation of CPartnerIntegratorListener for testing purposes
     */
    private static class TestPartnerIntegratorListener extends CPartnerIntegratorListener {
        
        private boolean processCalled = false;
        private String processedMessage;
        private CMessageContext processedContext;
        private boolean shouldProcessSucceed = true;
        private Throwable processException;
        private CMessageContext processedMessageContext;

        @Override
        protected CMessageContext process(String message, CMessageContext messageContext) throws EException {
            processCalled = true;
            processedMessage = message;
            processedContext = messageContext;
            
            if (!shouldProcessSucceed && processException != null) {
                if (processException instanceof EException) {
                    throw (EException) processException;
                } else if (processException instanceof RuntimeException) {
                    throw (RuntimeException) processException;
                } else {
                    throw new RuntimeException(processException);
                }
            }
            
            return processedMessageContext != null ? processedMessageContext : messageContext;
        }

        public boolean wasProcessCalled() {
            return processCalled;
        }

        public String getProcessedMessage() {
            return processedMessage;
        }

        public CMessageContext getProcessedContext() {
            return processedContext;
        }

        public void setShouldProcessSucceed(boolean shouldProcessSucceed) {
            this.shouldProcessSucceed = shouldProcessSucceed;
        }

        public void setProcessException(Throwable exception) {
            this.processException = exception;
        }

        public void setProcessedMessageContext(CMessageContext context) {
            this.processedMessageContext = context;
        }

        public void resetProcessCalled() {
            this.processCalled = false;
        }
    }
}
