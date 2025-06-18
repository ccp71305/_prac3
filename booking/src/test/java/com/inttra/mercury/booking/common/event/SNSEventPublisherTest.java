package com.inttra.mercury.booking.common.event;

import com.inttra.mercury.booking.common.messaging.SNSClient;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.util.Json;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SNSEventPublisherTest {

    private AppianWayConfig mockConfig;
    private SNSClient mockSNSClient;
    private SNSEventPublisher snsEventPublisher;

    @BeforeEach
    void setUp() {
        mockConfig = mock(AppianWayConfig.class);
        mockSNSClient = mock(SNSClient.class);
        when(mockConfig.getSnsTopicARN()).thenReturn("mockTopicArn");
        snsEventPublisher = new SNSEventPublisher(mockConfig, mockSNSClient);
    }

    @Test
    void publishEvent_sendsMessageSuccessfully() {
        List<Event> mockEvents = List.of(mock(Event.class), mock(Event.class));
        String expectedJson = Json.toJsonString(mockEvents);

        snsEventPublisher.publishEvent(mockEvents);

        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        verify(mockSNSClient).sendMessage(topicCaptor.capture(), messageCaptor.capture());
        assertEquals("mockTopicArn", topicCaptor.getValue());
        assertEquals(expectedJson, messageCaptor.getValue());
    }

    @Test
    void publishEvent_logsErrorOnException() {
        List<Event> mockEvents = List.of(mock(Event.class));
        String expectedJson = Json.toJsonString(mockEvents);

        doThrow(new RuntimeException("Mock Exception")).when(mockSNSClient).sendMessage(anyString(), anyString());

        snsEventPublisher.publishEvent(mockEvents);

        verify(mockSNSClient).sendMessage(eq("mockTopicArn"), eq(expectedJson));
    }
}