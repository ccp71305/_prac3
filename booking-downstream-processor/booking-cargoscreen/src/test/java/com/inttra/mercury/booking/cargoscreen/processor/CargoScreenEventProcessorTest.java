package com.inttra.mercury.booking.cargoscreen.processor;

import com.amazonaws.services.lambda.runtime.events.SNSEvent;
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
import com.inttra.mercury.messaging.sqs.SQSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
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
        mockSqsConfig = mock(SQSConfig.class);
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

    @Test
    void testProcess_ValidMessage() throws Exception {
        Message mockMessage = mock(Message.class);
        CargoScreeningOutbound mockOutbound = mock(CargoScreeningOutbound.class);
        when(mockMessage.getBody()).thenReturn("{\"messageAttributes\":{\"attribute1\":{\"type\":\"String\",\"value\":\"exampleValue\"}},\"signingCertUrl\":\"https://example.com/cert.pem\",\"messageId\":\"12345678-1234-5678-1234-567812345678\",\"message\":{\"awsRegion\":\"us-west-2\",\"eventName\":\"ObjectCreated:Put\",\"eventSource\":\"aws:s3\",\"eventTime\":\"2024-06-20T12:34:56.000Z\",\"eventVersion\":\"2.1\",\"requestParameters\":{\"sourceIPAddress\":\"192.0.2.1\"},\"responseElements\":{\"x-amz-id-2\":\"EXAMPLEid2\",\"x-amz-request-id\":\"EXAMPLErequestid\"},\"s3\":{\"configurationId\":\"testConfigRule\",\"bucket\":{\"name\":\"example-bucket\",\"ownerIdentity\":{\"principalId\":\"EXAMPLE\"},\"arn\":\"arn:aws:s3:::example-bucket\"},\"object\":{\"key\":\"test/key.txt\",\"size\":1024,\"eTag\":\"0123456789abcdef0123456789abcdef\",\"versionId\":\"1\",\"sequencer\":\"0055AED6DCD90281E5\"},\"s3SchemaVersion\":\"1.0\"},\"userIdentity\":{\"principalId\":\"EXAMPLE\"},\"glacierEventData\":null,\"lifecycleEventData\":null,\"intelligentTieringEventData\":null,\"replicationEventDataEntity\":null},\"subject\":\"Test Subject\",\"unsubscribeUrl\":\"https://example.com/unsubscribe\",\"type\":\"Notification\",\"signatureVersion\":\"1\",\"signature\":\"EXAMPLE_SIGNATURE\",\"timestamp\":\"2024-06-13T12:34:56.789Z\",\"topicArn\":\"arn:aws:sns:us-east-1:123456789012:MyTopic\"}");
        when(mockOutbound.getTransactionHeader()).thenReturn(mock(OutboundTransactionHeader.class));
        when(mockOutbound.getTransactionHeader().getSourceTxId()).thenReturn("123");
        when(mockOutbound.getTransactionHeader().getExStatus()).thenReturn("CLEAR");
        when(mockS3WorkspaceService.getEncodedContent(anyString(), anyString())).thenReturn("test-content");

        try (MockedStatic<SNSMapper> snsMapperMockedStatic = mockStatic(SNSMapper.class)) {

            // Simulate the static method behavior
            SNSEvent.SNS snsMock = mock(SNSEvent.SNS.class);
            snsMapperMockedStatic.when(() -> SNSMapper.fromJsonString(anyString(), eq(SNSEvent.SNS.class)))
                    .thenReturn(snsMock);
            when(snsMock.getMessage()).thenReturn("{\"Records\":[{\"eventSource\":\"aws:s3\",\"eventName\":\"ObjectCreated:Put\",\"s3\":{\"bucket\":{\"name\":\"example-bucket\"},\"object\":{\"key\":\"test/key.txt\"}}}]}");
            snsMapperMockedStatic.when(() -> SNSMapper.fromJsonString(anyString(), eq(CargoScreeningOutbound.class))).thenReturn(mockOutbound);
            processor.process(mockMessage);

        }


        verify(mockCargoScreeningService, times(1)).process("123", "CLEAR");
    }

    @Test
    void testProcess_NullOutbound() {
        Message mockMessage = mock(Message.class);
        when(mockMessage.getBody()).thenReturn("test-body");

        assertThrows(ProcessingException.class, () -> processor.process(mockMessage));
    }

    @Test
    void testCreateTokens_NullOutbound() {
        Map<String, String> tokens = processor.createTokens(null);

        assert tokens.isEmpty();
    }

   
}