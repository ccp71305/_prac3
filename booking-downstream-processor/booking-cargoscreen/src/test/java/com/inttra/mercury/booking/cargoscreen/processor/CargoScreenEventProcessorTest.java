package com.inttra.mercury.booking.cargoscreen.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.booking.cargoscreen.config.BookingCargoScreenProcessorConfig;
import com.inttra.mercury.booking.cargoscreen.config.SQSConfig;
import com.inttra.mercury.booking.cargoscreen.config.ThreadPoolConfig;
import com.inttra.mercury.booking.cargoscreen.logging.EventLogHandler;
import com.inttra.mercury.booking.cargoscreen.processor.exception.ProcessingException;
import com.inttra.mercury.booking.cargoscreen.processor.model.CargoScreeningOutbound;
import com.inttra.mercury.booking.cargoscreen.processor.model.OutboundTransactionHeader;
import com.inttra.mercury.booking.cargoscreen.service.CargoScreeningService;
import com.inttra.mercury.booking.cargoscreen.service.S3WorkspaceService;
import com.inttra.mercury.booking.cargoscreen.service.SNSMapper;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyMap;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CargoScreenEventProcessorTest {

    private CargoScreenEventProcessor processor;
    private SQSClient mockSqsClient;
    private BookingCargoScreenProcessorConfig mockConfig;
    private EventLogHandler mockEventLogHandler;
    private S3WorkspaceService mockS3WorkspaceService;
    private CargoScreeningService mockCargoScreeningService;
    private SQSConfig mockSqsConfig;

    @BeforeEach
    void setUp() {
        mockSqsClient = mock(SQSClient.class);
        mockConfig = mock(BookingCargoScreenProcessorConfig.class);
        mockEventLogHandler = mock(EventLogHandler.class);
        mockS3WorkspaceService = mock(S3WorkspaceService.class);
        mockCargoScreeningService = mock(CargoScreeningService.class);
        ThreadPoolConfig mockThreadPoolConfig = mock(ThreadPoolConfig.class); // Initialize mock

        when(mockConfig.isEnabled()).thenReturn(true);
        when(mockConfig.getInboundSqsConfig()).thenReturn(mockSqsConfig);
        when(mockConfig.getThreadPoolConfig()).thenReturn(mockThreadPoolConfig);
        when(mockThreadPoolConfig.getThreads()).thenReturn(10); // Mock required method

        processor = new CargoScreenEventProcessor(
                mockSqsClient,
                mockConfig,
                mockEventLogHandler,
                mockS3WorkspaceService,
                mockCargoScreeningService
        );
    }

    

    @Test
    void testStop() {
        processor.stop();
        // No exception expected
    }

    @Test
    void testIsEnabled() {
        boolean result = processor.isEnabled();
        verify(mockConfig, times(1)).isEnabled();
    }

    /*@Test
    void testProcess_ValidMessage() throws Exception {
        Message mockMessage = mock(Message.class);
        CargoScreeningOutbound mockOutbound = mock(CargoScreeningOutbound.class);
        when(mockMessage.getBody()).thenReturn("test-body");
        when(mockOutbound.getTransactionHeader()).thenReturn(mock(OutboundTransactionHeader.class));
        when(mockOutbound.getTransactionHeader().getSourceTxId()).thenReturn("123");
        when(mockOutbound.getTransactionHeader().getExStatus()).thenReturn("CLEAR");
        when(mockS3WorkspaceService.getEncodedContent(anyString(), anyString())).thenReturn("test-content");
        when(SNSMapper.fromJsonString(anyString(), eq(CargoScreeningOutbound.class))).thenReturn(mockOutbound);

        processor.process(mockMessage);

        verify(mockCargoScreeningService, times(1)).process("123", "CLEAR");
    }

    @Test
    void testProcess_NullOutbound() {
        Message mockMessage = mock(Message.class);
        when(mockMessage.getBody()).thenReturn("test-body");

        assertThrows(ProcessingException.class, () -> processor.process(mockMessage));
    }

    @Test
    void testProcess_InvalidTransactionHeader() throws Exception {
        Message mockMessage = mock(Message.class);
        CargoScreeningOutbound mockOutbound = mock(CargoScreeningOutbound.class);
        when(mockMessage.getBody()).thenReturn("test-body");
        when(mockOutbound.getTransactionHeader()).thenReturn(null);
        when(SNSMapper.fromJsonString(anyString(), eq(CargoScreeningOutbound.class))).thenReturn(mockOutbound);

        processor.process(mockMessage);

        verify(mockCargoScreeningService, never()).process(anyString(), anyString());
    }

    @Test
    void testProcess_ExceptionThrown() throws Exception {
        Message mockMessage = mock(Message.class);
        when(mockMessage.getBody()).thenReturn("test-body");
        when(SNSMapper.fromJsonString(anyString(), eq(CargoScreeningOutbound.class))).thenThrow(IOException.class);

        assertThrows(ProcessingException.class, () -> processor.process(mockMessage));
    }

    @Test
    void testCreateTokens_NullOutbound() {
        Map<String, String> tokens = processor.createTokens(null);

        assert tokens.isEmpty();
    }

    @Test
    void testLogEvent() {
        MetaData mockMetaData = new MetaData();
        Map<String, String> tokens = new HashMap<>();
        tokens.put("key", "value");

        processor.logEvent(mockMetaData, "content", tokens, true, null);

        verify(mockEventLogHandler, times(1)).logEvent(any(), any(), anyString(), eq(true), anyMap(), isNull());
    }*/
}