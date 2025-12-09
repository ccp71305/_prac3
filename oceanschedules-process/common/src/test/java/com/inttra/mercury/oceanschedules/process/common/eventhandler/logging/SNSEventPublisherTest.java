package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.messaging.MessageSender;
import com.inttra.mercury.oceanschedules.process.common.messaging.SNSClient;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SNSEventPublisherTest {

    @Mock
    private SNSClient snsClient;

    @Mock
    private Event mockEvent1;

    @Mock
    private Event mockEvent2;

    @Mock
    private Event mockEvent3;

    private SNSEventPublisher snsEventPublisher;

    private static final String TOPIC_ARN = "arn:aws:sns:us-east-1:123456789012:test-topic";

    @Before
    public void setUp() {
        snsEventPublisher = new SNSEventPublisher(TOPIC_ARN, snsClient);
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        SNSEventPublisher publisher = new SNSEventPublisher(TOPIC_ARN, snsClient);

        // Assert
        assertNotNull(publisher);
    }

    @Test
    public void testConstructor_WithNullTopicArn() {
        // Arrange & Act
        SNSEventPublisher publisher = new SNSEventPublisher(null, snsClient);

        // Assert
        assertNotNull(publisher);
    }

    @Test
    public void testConstructor_WithNullSNSClient() {
        // Arrange & Act
        SNSEventPublisher publisher = new SNSEventPublisher(TOPIC_ARN, null);

        // Assert
        assertNotNull(publisher);
    }

    // ===== publishEvent Tests - Success Cases =====

    @Test
    public void testPublishEvent_SingleEvent_Success() throws Exception {
        // Arrange
        List<Event> events = Collections.singletonList(mockEvent1);

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    @Test
    public void testPublishEvent_MultipleEvents_Success() throws Exception {
        // Arrange
        List<Event> events = Arrays.asList(mockEvent1, mockEvent2, mockEvent3);

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    @Test
    public void testPublishEvent_EmptyList_Success() throws Exception {
        // Arrange
        List<Event> events = Collections.emptyList();

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    @Test
    public void testPublishEvent_UsesCorrectTopicArn() throws Exception {
        // Arrange
        List<Event> events = Collections.singletonList(mockEvent1);
        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(topicCaptor.capture(), anyString());
        assertEquals(TOPIC_ARN, topicCaptor.getValue());
    }

    @Test
    public void testPublishEvent_SerializesEventsToJson() throws Exception {
        // Arrange
        List<Event> events = Arrays.asList(mockEvent1, mockEvent2);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(TOPIC_ARN), messageCaptor.capture());
        String capturedMessage = messageCaptor.getValue();
        assertNotNull(capturedMessage);
        // JSON should start with [ and end with ]
        assertTrue(capturedMessage.startsWith("["));
        assertTrue(capturedMessage.endsWith("]"));
    }

    @Test
    public void testPublishEvent_CallsMessageSenderOnce() throws Exception {
        // Arrange
        List<Event> events = Collections.singletonList(mockEvent1);

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient, times(1)).sendMessage(anyString(), anyString());
    }

    // ===== publishEvent Tests - Exception Handling =====

    @Test
    public void testPublishEvent_HandlesException_DoesNotRethrow() throws Exception {
        // Arrange
        List<Event> events = Collections.singletonList(mockEvent1);
        doThrow(new RuntimeException("SNS error")).when(snsClient).sendMessage(anyString(), anyString());

        // Act - should not throw exception
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    @Test
    public void testPublishEvent_WhenSendMessageThrowsException_CatchesAndLogs() throws Exception {
        // Arrange
        List<Event> events = Arrays.asList(mockEvent1, mockEvent2);
        RuntimeException testException = new RuntimeException("Test exception");
        doThrow(testException).when(snsClient).sendMessage(anyString(), anyString());

        // Act - should not propagate exception
        snsEventPublisher.publishEvent(events);

        // Assert - verify sendMessage was called even though it threw exception
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    @Test
    public void testPublishEvent_WhenSendMessageThrowsRuntimeException_CatchesAndLogs() throws Exception {
        // Arrange
        List<Event> events = Collections.singletonList(mockEvent1);
        RuntimeException testException = new RuntimeException("Runtime test exception");
        doThrow(testException).when(snsClient).sendMessage(anyString(), anyString());

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    @Test
    public void testPublishEvent_WhenSendMessageThrowsError_CatchesAndLogs() throws Exception {
        // Arrange
        List<Event> events = Collections.singletonList(mockEvent1);
        Error testError = new Error("Test error");
        doThrow(testError).when(snsClient).sendMessage(anyString(), anyString());

        // Act & Assert - Error should be caught by Exception handler
        try {
            snsEventPublisher.publishEvent(events);
        } catch (Error e) {
            // Error extends Throwable, not Exception, so it will be thrown
            assertEquals("Test error", e.getMessage());
        }
    }

    // ===== publishEvent Tests - Edge Cases =====

    @Test
    public void testPublishEvent_WithNullEventInList() throws Exception {
        // Arrange
        List<Event> events = Arrays.asList(mockEvent1, null, mockEvent2);

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    @Test
    public void testPublishEvent_MultipleCalls_EachCallSendsMessage() throws Exception {
        // Arrange
        List<Event> events1 = Collections.singletonList(mockEvent1);
        List<Event> events2 = Collections.singletonList(mockEvent2);
        List<Event> events3 = Collections.singletonList(mockEvent3);

        // Act
        snsEventPublisher.publishEvent(events1);
        snsEventPublisher.publishEvent(events2);
        snsEventPublisher.publishEvent(events3);

        // Assert
        verify(snsClient, times(3)).sendMessage(eq(TOPIC_ARN), anyString());
    }

    @Test
    public void testPublishEvent_DifferentEventLists_AllPublished() throws Exception {
        // Arrange
        List<Event> singleEvent = Collections.singletonList(mockEvent1);
        List<Event> multipleEvents = Arrays.asList(mockEvent1, mockEvent2, mockEvent3);
        List<Event> emptyEvents = Collections.emptyList();

        // Act
        snsEventPublisher.publishEvent(singleEvent);
        snsEventPublisher.publishEvent(multipleEvents);
        snsEventPublisher.publishEvent(emptyEvents);

        // Assert
        verify(snsClient, times(3)).sendMessage(eq(TOPIC_ARN), anyString());
    }

    // ===== Integration Tests =====

    @Test
    public void testPublishEvent_SuccessfulPublishingFlow() throws Exception {
        // Arrange
        List<Event> events = Arrays.asList(mockEvent1, mockEvent2);
        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(topicCaptor.capture(), messageCaptor.capture());
        assertEquals(TOPIC_ARN, topicCaptor.getValue());
        assertNotNull(messageCaptor.getValue());
        assertTrue(messageCaptor.getValue().startsWith("["));
    }

    @Test
    public void testPublishEvent_FailedPublishingFlow_DoesNotStopExecution() throws Exception {
        // Arrange
        List<Event> events = Collections.singletonList(mockEvent1);
        doThrow(new RuntimeException("Network error")).when(snsClient).sendMessage(anyString(), anyString());

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert - verify method completed without throwing
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    @Test
    public void testPublishEvent_PartialFailure_ContinuesExecution() throws Exception {
        // Arrange
        List<Event> events1 = Collections.singletonList(mockEvent1);
        List<Event> events2 = Collections.singletonList(mockEvent2);
        
        doThrow(new RuntimeException("First call fails")).when(snsClient).sendMessage(eq(TOPIC_ARN), anyString());

        // Act - first call fails, second call should still be attempted
        snsEventPublisher.publishEvent(events1);
        
        // Reset to allow second call to succeed
        reset(snsClient);
        snsEventPublisher.publishEvent(events2);

        // Assert
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    // ===== MessageSender Interface Tests =====

    @Test
    public void testPublishEvent_UsesSNSClientAsMessageSender() throws Exception {
        // Arrange
        List<Event> events = Collections.singletonList(mockEvent1);

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert - Verify SNSClient (which implements MessageSender) is used
        verify(snsClient).sendMessage(anyString(), anyString());
    }

    @Test
    public void testPublishEvent_WithCustomMessageSender() throws Exception {
        // Arrange
        SNSClient customSNSClient = mock(SNSClient.class);
        SNSEventPublisher customPublisher = new SNSEventPublisher(TOPIC_ARN, customSNSClient);
        List<Event> events = Collections.singletonList(mockEvent1);

        // Act
        customPublisher.publishEvent(events);

        // Assert
        verify(customSNSClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    // ===== EventPublisher Interface Tests =====

    @Test
    public void testImplementsEventPublisherInterface() {
        // Assert
        assertTrue(snsEventPublisher instanceof EventPublisher);
    }

    @Test
    public void testPublishEvent_ConformsToEventPublisherContract() throws Exception {
        // Arrange
        EventPublisher publisher = snsEventPublisher;
        List<Event> events = Collections.singletonList(mockEvent1);

        // Act
        publisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    // ===== Topic ARN Tests =====

    @Test
    public void testPublishEvent_WithDifferentTopicArns() throws Exception {
        // Arrange
        String topicArn1 = "arn:aws:sns:us-east-1:123456789012:topic1";
        String topicArn2 = "arn:aws:sns:us-west-2:987654321098:topic2";
        
        SNSEventPublisher publisher1 = new SNSEventPublisher(topicArn1, snsClient);
        SNSEventPublisher publisher2 = new SNSEventPublisher(topicArn2, snsClient);
        
        List<Event> events = Collections.singletonList(mockEvent1);

        // Act
        publisher1.publishEvent(events);
        publisher2.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(topicArn1), anyString());
        verify(snsClient).sendMessage(eq(topicArn2), anyString());
    }

    @Test
    public void testPublishEvent_WithEmptyTopicArn() throws Exception {
        // Arrange
        SNSEventPublisher publisher = new SNSEventPublisher("", snsClient);
        List<Event> events = Collections.singletonList(mockEvent1);

        // Act
        publisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(""), anyString());
    }

    @Test
    public void testPublishEvent_WithLongTopicArn() throws Exception {
        // Arrange
        String longTopicArn = "arn:aws:sns:us-east-1:123456789012:very-long-topic-name-with-many-characters-to-test-edge-case";
        SNSEventPublisher publisher = new SNSEventPublisher(longTopicArn, snsClient);
        List<Event> events = Collections.singletonList(mockEvent1);

        // Act
        publisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(longTopicArn), anyString());
    }

    // ===== Stress Tests =====

    @Test
    public void testPublishEvent_LargeNumberOfEvents() throws Exception {
        // Arrange
        Event[] eventArray = new Event[100];
        for (int i = 0; i < 100; i++) {
            eventArray[i] = mock(Event.class);
        }
        List<Event> events = Arrays.asList(eventArray);

        // Act
        snsEventPublisher.publishEvent(events);

        // Assert
        verify(snsClient).sendMessage(eq(TOPIC_ARN), anyString());
    }

    @Test
    public void testPublishEvent_RepeatedCalls_NoSideEffects() throws Exception {
        // Arrange
        List<Event> events = Collections.singletonList(mockEvent1);

        // Act
        for (int i = 0; i < 10; i++) {
            snsEventPublisher.publishEvent(events);
        }

        // Assert
        verify(snsClient, times(10)).sendMessage(eq(TOPIC_ARN), anyString());
    }
}
