package com.inttra.mercury.sifeed.listener.listener;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.listener.mq.MQService;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.sifeed.config.SIApplicationConfig;
import com.inttra.mercury.sifeed.impl.SIFeedHandler;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SIFeedTaskTest {

    @Mock
    private SIFeedHandler mockSIFeedHandler;

    @Mock
    private MQService mockMQService;

    @Mock
    private SIApplicationConfig mockConfig;

    @Mock
    private CMessageContext mockMessageContext;

    private SIFeedTask siFeedTask;

    @Before
    public void setUp() {
        siFeedTask = new SIFeedTask(mockSIFeedHandler, mockMQService, mockConfig);
    }

    @Test
    public void process_WithValidMessageAndContext_ShouldCallHandlerProcess() throws EException {
        // Arrange
        String message = "<SI>test message</SI>";
        when(mockSIFeedHandler.process(mockMessageContext)).thenReturn(mockMessageContext);

        // Act
        CMessageContext result = siFeedTask.process(message, mockMessageContext);

        // Assert
        assertNotNull(result);
        assertEquals(mockMessageContext, result);
        verify(mockSIFeedHandler).process(mockMessageContext);
    }

    @Test(expected = EException.class)
    public void process_WhenHandlerThrowsException_ShouldPropagateException() throws EException {
        // Arrange
        String message = "<SI>test</SI>";
        doThrow(new EException("Handler error")).when(mockSIFeedHandler).process(mockMessageContext);

        // Act
        siFeedTask.process(message, mockMessageContext);

        // Assert - exception expected
    }

    @Test
    public void processMessage_WithValidMessage_ShouldProcessSuccessfully() throws EException {
        // Arrange
        String message = "<SI><TransactionId>12345</TransactionId></SI>";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        
        try (MockedStatic<CMessageContext> mockedContext = mockStatic(CMessageContext.class)) {
            mockedContext.when(() -> CMessageContext.getMessageContext(message)).thenReturn(mockMessageContext);
            
            when(mockMessageContext.getTransactionId()).thenReturn(new java.math.BigDecimal("12345"));
            when(mockMessageContext.getLogId()).thenReturn(new java.math.BigDecimal("1"));
            
            when(mockSIFeedHandler.process(mockMessageContext)).thenReturn(mockMessageContext);

            // Act
            siFeedTask.processMessage(message, jmsParamMap);

            // Assert
            verify(mockSIFeedHandler).process(mockMessageContext);
            mockedContext.verify(() -> CMessageContext.getMessageContext(message));
        }
    }

    @Test(expected = EException.class)
    public void processMessage_WhenProcessThrowsException_ShouldWrapAndThrow() throws EException {
        // Arrange
        String message = "<SI><TransactionId>12345</TransactionId></SI>";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        
        try (MockedStatic<CMessageContext> mockedContext = mockStatic(CMessageContext.class)) {
            mockedContext.when(() -> CMessageContext.getMessageContext(message)).thenReturn(mockMessageContext);
            
            when(mockMessageContext.getTransactionId()).thenReturn(new java.math.BigDecimal("12345"));
            when(mockMessageContext.getLogId()).thenReturn(new java.math.BigDecimal("1"));
            
            doThrow(new RuntimeException("Processing failed")).when(mockSIFeedHandler).process(mockMessageContext);

            // Act
            siFeedTask.processMessage(message, jmsParamMap);

            // Assert - exception expected
        }
    }

    @Test
    public void processMessage_WithComplexMessage_ShouldLogAndProcess() throws EException {
        // Arrange
        String message = "<SI><TransactionId>TX-999</TransactionId><DataFeedSubType>UPDATE</DataFeedSubType></SI>";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        jmsParamMap.put("correlationId", "CORR-123");
        
        try (MockedStatic<CMessageContext> mockedContext = mockStatic(CMessageContext.class)) {
            mockedContext.when(() -> CMessageContext.getMessageContext(message)).thenReturn(mockMessageContext);
            
            when(mockMessageContext.getTransactionId()).thenReturn(new java.math.BigDecimal("999"));
            when(mockMessageContext.getLogId()).thenReturn(new java.math.BigDecimal("999"));
            
            when(mockSIFeedHandler.process(mockMessageContext)).thenReturn(mockMessageContext);

            // Act
            siFeedTask.processMessage(message, jmsParamMap);

            // Assert
            verify(mockSIFeedHandler).process(mockMessageContext);
        }
    }

    @Test
    public void process_WithLargeMessage_ShouldHandleCorrectly() throws EException {
        // Arrange
        StringBuilder largeMessage = new StringBuilder("<SI>");
        for (int i = 0; i < 1000; i++) {
            largeMessage.append("<Item>").append(i).append("</Item>");
        }
        largeMessage.append("</SI>");
        
        when(mockSIFeedHandler.process(mockMessageContext)).thenReturn(mockMessageContext);

        // Act
        CMessageContext result = siFeedTask.process(largeMessage.toString(), mockMessageContext);

        // Assert
        assertNotNull(result);
        verify(mockSIFeedHandler).process(mockMessageContext);
    }

    @Test
    public void processMessage_WithNullLogId_ShouldHandleGracefully() throws EException {
        // Arrange
        String message = "<SI><TransactionId>12345</TransactionId></SI>";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        
        try (MockedStatic<CMessageContext> mockedContext = mockStatic(CMessageContext.class)) {
            mockedContext.when(() -> CMessageContext.getMessageContext(message)).thenReturn(mockMessageContext);
            
            when(mockMessageContext.getTransactionId()).thenReturn(new java.math.BigDecimal("12345"));
            when(mockMessageContext.getLogId()).thenReturn(null);
            
            when(mockSIFeedHandler.process(mockMessageContext)).thenReturn(mockMessageContext);

            // Act
            siFeedTask.processMessage(message, jmsParamMap);

            // Assert
            verify(mockSIFeedHandler).process(mockMessageContext);
        }
    }

}
