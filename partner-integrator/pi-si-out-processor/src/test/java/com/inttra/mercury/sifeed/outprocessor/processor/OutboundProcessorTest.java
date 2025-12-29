package com.inttra.mercury.sifeed.outprocessor.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.dynamodbv2.model.StreamRecord;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.common.appianway.AppianwayIntegrator;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.sifeed.outprocessor.dao.SIDao;
import com.inttra.mercury.sifeed.outprocessor.service.SubscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutboundProcessorTest {

    @Mock
    private SQSClient sqsClient;

    @Mock
    private SIDao dao;

    @Mock
    private SubscriptionService subscriptionService;

    @Mock
    private AppianwayIntegrator appianwayIntegrator;

    @Captor
    private ArgumentCaptor<String> outContentCaptor;

    @Captor
    private ArgumentCaptor<List<String>> ipfIdsCaptor;

    @Captor
    private ArgumentCaptor<String> keyIdCaptor;

    @Captor
    private ArgumentCaptor<String> componentCaptor;

    @Captor
    private ArgumentCaptor<String> contextCaptor;

    private OutboundProcessor outboundProcessor;

    private static final String TEST_KEY_ID = "test-si-id-123";
    private static final String TEST_SEQUENCE = "seq-001";
    private static final String COMPONENT_NAME = "pi-si-out-processor";
    private static final String CONTEXT_CODE = "submitShippingInstruction";

    @BeforeEach
    void setUp() {
        outboundProcessor = new OutboundProcessor(sqsClient, dao, subscriptionService, appianwayIntegrator);
    }

    @Test
    void testProcess_InsertOperation_ProcessesSuccessfully() throws Exception {
        // Arrange
        Message message = createMockMessage(OperationType.INSERT);
        String pickupQueueUrl = "test-queue-url";
        
        SIVersion siVersion = createMockSIVersion();
        List<String> ipfIds = Arrays.asList("ipf1", "ipf2");
        
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenReturn(ipfIds);

        // Act
        outboundProcessor.process(message, pickupQueueUrl);

        // Assert
        verify(dao).load(TEST_KEY_ID, TEST_SEQUENCE);
        verify(subscriptionService).getSubscribedIPFList(siVersion);
        verify(appianwayIntegrator).outbound(
                eq(siVersion.getMessage()),
                eq(ipfIds),
                eq(TEST_KEY_ID),
                eq(COMPONENT_NAME),
                eq(CONTEXT_CODE)
        );
    }

    @Test
    void testProcess_ModifyOperation_ProcessesSuccessfully() throws Exception {
        // Arrange
        Message message = createMockMessage(OperationType.MODIFY);
        String pickupQueueUrl = "test-queue-url";
        
        SIVersion siVersion = createMockSIVersion();
        List<String> ipfIds = Arrays.asList("ipf1", "ipf2");
        
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenReturn(ipfIds);

        // Act
        outboundProcessor.process(message, pickupQueueUrl);

        // Assert
        verify(dao).load(TEST_KEY_ID, TEST_SEQUENCE);
        verify(subscriptionService).getSubscribedIPFList(siVersion);
        verify(appianwayIntegrator).outbound(
                anyString(),
                anyList(),
                eq(TEST_KEY_ID),
                eq(COMPONENT_NAME),
                eq(CONTEXT_CODE)
        );
    }

    @Test
    void testProcess_RemoveOperation_DoesNotProcess() {
        // Arrange
        Message message = createMockMessage(OperationType.REMOVE);
        String pickupQueueUrl = "test-queue-url";

        // Act
        outboundProcessor.process(message, pickupQueueUrl);

        // Assert
        verify(dao, never()).load(anyString(), anyString());
        verify(subscriptionService, never()).getSubscribedIPFList(any());
        verify(appianwayIntegrator, never()).outbound(anyString(), anyList(), anyString(), anyString(), anyString());
    }

    @Test
    void testProcess_MissingIdKey_ThrowsException() {
        // Arrange
        Message message = createMockMessageWithMissingId();
        String pickupQueueUrl = "test-queue-url";

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            outboundProcessor.process(message, pickupQueueUrl);
        });
        
        assertEquals("id key not found.", exception.getMessage());
        verify(dao, never()).load(anyString(), anyString());
    }

    @Test
    void testProcessMessage_WithIPFIds_CallsAppianwayIntegrator() throws Exception {
        // Arrange
        SIVersion siVersion = createMockSIVersion();
        List<String> ipfIds = Arrays.asList("ipf1", "ipf2", "ipf3");
        
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenReturn(ipfIds);

        // Act
        outboundProcessor.processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert
        verify(dao).load(TEST_KEY_ID, TEST_SEQUENCE);
        verify(subscriptionService).getSubscribedIPFList(siVersion);
        verify(appianwayIntegrator).outbound(
                outContentCaptor.capture(),
                ipfIdsCaptor.capture(),
                keyIdCaptor.capture(),
                componentCaptor.capture(),
                contextCaptor.capture()
        );
        
        assertEquals(siVersion.getMessage(), outContentCaptor.getValue());
        assertEquals(ipfIds, ipfIdsCaptor.getValue());
        assertEquals(TEST_KEY_ID, keyIdCaptor.getValue());
        assertEquals(COMPONENT_NAME, componentCaptor.getValue());
        assertEquals(CONTEXT_CODE, contextCaptor.getValue());
    }

    @Test
    void testProcessMessage_WithNullIPFIds_DoesNotCallAppianwayIntegrator() throws Exception {
        // Arrange
        SIVersion siVersion = mock(SIVersion.class);
        
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenReturn(null);

        // Act
        outboundProcessor.processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert
        verify(dao).load(TEST_KEY_ID, TEST_SEQUENCE);
        verify(subscriptionService).getSubscribedIPFList(siVersion);
        verify(appianwayIntegrator, never()).outbound(anyString(), anyList(), anyString(), anyString(), anyString());
    }

    @Test
    void testProcessMessage_WithEmptyIPFIds_DoesNotCallAppianwayIntegrator() throws Exception {
        // Arrange
        SIVersion siVersion = mock(SIVersion.class);
        
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenReturn(Collections.emptyList());

        // Act
        outboundProcessor.processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert
        verify(dao).load(TEST_KEY_ID, TEST_SEQUENCE);
        verify(subscriptionService).getSubscribedIPFList(siVersion);
        verify(appianwayIntegrator, never()).outbound(anyString(), anyList(), anyString(), anyString(), anyString());
    }

    @Test
    void testProcessMessage_DaoThrowsException_ThrowsRuntimeException() throws Exception {
        // Arrange
        RuntimeException expectedException = new RuntimeException("DAO error");
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenThrow(expectedException);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            outboundProcessor.processMessage(TEST_KEY_ID, TEST_SEQUENCE);
        });
        
        assertEquals(expectedException, exception.getCause());
        verify(dao).load(TEST_KEY_ID, TEST_SEQUENCE);
        verify(subscriptionService, never()).getSubscribedIPFList(any());
        verify(appianwayIntegrator, never()).outbound(anyString(), anyList(), anyString(), anyString(), anyString());
    }

    @Test
    void testProcessMessage_SubscriptionServiceThrowsException_ThrowsRuntimeException() throws Exception {
        // Arrange
        SIVersion siVersion = mock(SIVersion.class);
        RuntimeException expectedException = new RuntimeException("Subscription error");
        
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenThrow(expectedException);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            outboundProcessor.processMessage(TEST_KEY_ID, TEST_SEQUENCE);
        });
        
        assertEquals(expectedException, exception.getCause());
        verify(dao).load(TEST_KEY_ID, TEST_SEQUENCE);
        verify(subscriptionService).getSubscribedIPFList(siVersion);
        verify(appianwayIntegrator, never()).outbound(anyString(), anyList(), anyString(), anyString(), anyString());
    }

    @Test
    void testProcessMessage_AppianwayIntegratorThrowsException_ThrowsRuntimeException() throws Exception {
        // Arrange
        SIVersion siVersion = createMockSIVersion();
        List<String> ipfIds = Arrays.asList("ipf1");
        RuntimeException expectedException = new RuntimeException("Appianway error");
        
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenReturn(ipfIds);
        doThrow(expectedException).when(appianwayIntegrator).outbound(
                anyString(), anyList(), anyString(), anyString(), anyString()
        );

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            outboundProcessor.processMessage(TEST_KEY_ID, TEST_SEQUENCE);
        });
        
        assertEquals(expectedException, exception.getCause());
        verify(dao).load(TEST_KEY_ID, TEST_SEQUENCE);
        verify(subscriptionService).getSubscribedIPFList(siVersion);
        verify(appianwayIntegrator).outbound(anyString(), anyList(), anyString(), anyString(), anyString());
    }

    @Test
    void testProcessMessage_SuccessfulProcessing_LogsSuccessMessage() throws Exception {
        // Arrange
        SIVersion siVersion = createMockSIVersion();
        List<String> ipfIds = Arrays.asList("ipf1");
        
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenReturn(ipfIds);

        // Act
        outboundProcessor.processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert - no exception thrown means success
        verify(dao).load(TEST_KEY_ID, TEST_SEQUENCE);
        verify(subscriptionService).getSubscribedIPFList(siVersion);
        verify(appianwayIntegrator).outbound(anyString(), anyList(), anyString(), anyString(), anyString());
    }

    @Test
    void testProcessMessage_WithSingleIPF_ProcessesCorrectly() throws Exception {
        // Arrange
        SIVersion siVersion = createMockSIVersion();
        List<String> ipfIds = Arrays.asList("single-ipf");
        
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenReturn(ipfIds);

        // Act
        outboundProcessor.processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert
        verify(appianwayIntegrator).outbound(
                eq(siVersion.getMessage()),
                ipfIdsCaptor.capture(),
                eq(TEST_KEY_ID),
                eq(COMPONENT_NAME),
                eq(CONTEXT_CODE)
        );
        
        assertEquals(1, ipfIdsCaptor.getValue().size());
        assertEquals("single-ipf", ipfIdsCaptor.getValue().get(0));
    }

    @Test
    void testProcessMessage_WithMultipleIPFs_ProcessesCorrectly() throws Exception {
        // Arrange
        SIVersion siVersion = createMockSIVersion();
        List<String> ipfIds = Arrays.asList("ipf1", "ipf2", "ipf3", "ipf4", "ipf5");
        
        when(dao.load(TEST_KEY_ID, TEST_SEQUENCE)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenReturn(ipfIds);

        // Act
        outboundProcessor.processMessage(TEST_KEY_ID, TEST_SEQUENCE);

        // Assert
        verify(appianwayIntegrator).outbound(
                anyString(),
                ipfIdsCaptor.capture(),
                eq(TEST_KEY_ID),
                eq(COMPONENT_NAME),
                eq(CONTEXT_CODE)
        );
        
        assertEquals(5, ipfIdsCaptor.getValue().size());
        assertTrue(ipfIdsCaptor.getValue().containsAll(ipfIds));
    }

    @Test
    void testProcess_WithDifferentSequenceNumbers_ProcessesCorrectly() throws Exception {
        // Arrange
        String differentSequence = "seq-999";
        Message message = createMockMessageWithSequence(OperationType.INSERT, differentSequence);
        String pickupQueueUrl = "test-queue-url";
        
        SIVersion siVersion = createMockSIVersion();
        List<String> ipfIds = Arrays.asList("ipf1");
        
        when(dao.load(TEST_KEY_ID, differentSequence)).thenReturn(siVersion);
        when(subscriptionService.getSubscribedIPFList(siVersion)).thenReturn(ipfIds);

        // Act
        outboundProcessor.process(message, pickupQueueUrl);

        // Assert
        verify(dao).load(TEST_KEY_ID, differentSequence);
    }

    // Helper methods

    private Message createMockMessage(OperationType operationType) {
        return createMockMessageWithSequence(operationType, TEST_SEQUENCE);
    }

    private Message createMockMessageWithSequence(OperationType operationType, String sequence) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            
            // Create DynamoDB stream record
            Map<String, AttributeValue> keys = new HashMap<>();
            keys.put("id", new AttributeValue().withS(TEST_KEY_ID));
            keys.put("sequenceNumber", new AttributeValue().withS(sequence));
            
            StreamRecord streamRecord = new StreamRecord();
            streamRecord.setKeys(keys);
            
            DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = new DynamodbEvent.DynamodbStreamRecord();
            dynamodbStreamRecord.setEventName(operationType.toString());
            dynamodbStreamRecord.setDynamodb(streamRecord);
            
            String dynamodbRecordJson = objectMapper.writeValueAsString(dynamodbStreamRecord);
            
            // Create SNS message
            SNSEvent.SNS snsMessage = new SNSEvent.SNS();
            snsMessage.setMessage(dynamodbRecordJson);
            
            String snsMessageJson = objectMapper.writeValueAsString(snsMessage);
            
            // Create SQS message
            Message message = new Message();
            message.setBody(snsMessageJson);
            
            return message;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private Message createMockMessageWithMissingId() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            
            // Create DynamoDB stream record without 'id' key
            Map<String, AttributeValue> keys = new HashMap<>();
            keys.put("sequenceNumber", new AttributeValue().withS(TEST_SEQUENCE));
            
            StreamRecord streamRecord = new StreamRecord();
            streamRecord.setKeys(keys);
            
            DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = new DynamodbEvent.DynamodbStreamRecord();
            dynamodbStreamRecord.setEventName(OperationType.INSERT.toString());
            dynamodbStreamRecord.setDynamodb(streamRecord);
            
            String dynamodbRecordJson = objectMapper.writeValueAsString(dynamodbStreamRecord);
            
            // Create SNS message
            SNSEvent.SNS snsMessage = new SNSEvent.SNS();
            snsMessage.setMessage(dynamodbRecordJson);
            
            String snsMessageJson = objectMapper.writeValueAsString(snsMessage);
            
            // Create SQS message
            Message message = new Message();
            message.setBody(snsMessageJson);
            
            return message;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private SIVersion createMockSIVersion() {
        SIVersion siVersion = mock(SIVersion.class);
        when(siVersion.getMessage()).thenReturn("Test SI message content");
        return siVersion;
    }
}
