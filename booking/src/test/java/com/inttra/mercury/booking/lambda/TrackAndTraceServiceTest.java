package com.inttra.mercury.booking.lambda;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrackAndTraceServiceTest {

    @Test
    void testSendToTNT_withSuccessfulFirstAttempt_doesNotRetry() {
        Client mockClient = mock(Client.class);
        WebTarget mockTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);

        try (MockedStatic<jakarta.ws.rs.client.ClientBuilder> clientBuilderMock = mockStatic(jakarta.ws.rs.client.ClientBuilder.class)) {
            jakarta.ws.rs.client.ClientBuilder mockClientBuilder = mock(jakarta.ws.rs.client.ClientBuilder.class);
            clientBuilderMock.when(jakarta.ws.rs.client.ClientBuilder::newClient).thenReturn(mockClient);

            when(mockClient.target(anyString())).thenReturn(mockTarget);
            when(mockTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBuilder);
            when(mockBuilder.cookie(any())).thenReturn(mockBuilder);
            when(mockBuilder.post(any(Entity.class), eq(String.class))).thenReturn("success");

            TrackAndTraceService.sendToTNT("{\"booking\":\"test\"}", "http://tnt-api.com", "test-token");

            verify(mockBuilder, times(1)).post(any(Entity.class), eq(String.class));
        }
    }

    @Test
    void testSendToTNT_withWebApplicationExceptionOnFirstAttemptThenSuccess_retriesOnce() {
        Client mockClient = mock(Client.class);
        WebTarget mockTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);

        try (MockedStatic<jakarta.ws.rs.client.ClientBuilder> clientBuilderMock = mockStatic(jakarta.ws.rs.client.ClientBuilder.class)) {
            jakarta.ws.rs.client.ClientBuilder mockClientBuilder = mock(jakarta.ws.rs.client.ClientBuilder.class);
            clientBuilderMock.when(jakarta.ws.rs.client.ClientBuilder::newClient).thenReturn(mockClient);

            when(mockClient.target(anyString())).thenReturn(mockTarget);
            when(mockTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBuilder);
            when(mockBuilder.cookie(any())).thenReturn(mockBuilder);
            when(mockBuilder.post(any(Entity.class), eq(String.class)))
                    .thenThrow(WebApplicationException.class)
                    .thenReturn("success");

            TrackAndTraceService.sendToTNT("{\"booking\":\"test\"}", "http://tnt-api.com", "test-token");

            verify(mockBuilder, times(2)).post(any(Entity.class), eq(String.class));
        }
    }

    @Test
    void testSendToTNT_withWebApplicationExceptionOnBothAttempts_throwsException() {
        Client mockClient = mock(Client.class);
        WebTarget mockTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);

        try (MockedStatic<jakarta.ws.rs.client.ClientBuilder> clientBuilderMock = mockStatic(jakarta.ws.rs.client.ClientBuilder.class)) {
            jakarta.ws.rs.client.ClientBuilder mockClientBuilder = mock(jakarta.ws.rs.client.ClientBuilder.class);
            clientBuilderMock.when(jakarta.ws.rs.client.ClientBuilder::newClient).thenReturn(mockClient);

            when(mockClient.target(anyString())).thenReturn(mockTarget);
            when(mockTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBuilder);
            when(mockBuilder.cookie(any())).thenReturn(mockBuilder);
            when(mockBuilder.post(any(Entity.class), eq(String.class)))
                    .thenThrow(WebApplicationException.class);

            assertThatThrownBy(() -> TrackAndTraceService.sendToTNT("{\"booking\":\"test\"}", "http://tnt-api.com", "test-token"))
                    .isInstanceOf(WebApplicationException.class);

            verify(mockBuilder, times(2)).post(any(Entity.class), eq(String.class));
        }
    }

    @Test
    void testSendToTNT_withGenericExceptionOnFirstAttemptThenSuccess_retriesOnce() {
        Client mockClient = mock(Client.class);
        WebTarget mockTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);

        try (MockedStatic<jakarta.ws.rs.client.ClientBuilder> clientBuilderMock = mockStatic(jakarta.ws.rs.client.ClientBuilder.class)) {
            jakarta.ws.rs.client.ClientBuilder mockClientBuilder = mock(jakarta.ws.rs.client.ClientBuilder.class);
            clientBuilderMock.when(jakarta.ws.rs.client.ClientBuilder::newClient).thenReturn(mockClient);

            when(mockClient.target(anyString())).thenReturn(mockTarget);
            when(mockTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBuilder);
            when(mockBuilder.cookie(any())).thenReturn(mockBuilder);
            when(mockBuilder.post(any(Entity.class), eq(String.class)))
                    .thenThrow(new RuntimeException("Connection timeout"))
                    .thenReturn("success");

            TrackAndTraceService.sendToTNT("{\"booking\":\"test\"}", "http://tnt-api.com", "test-token");

            verify(mockBuilder, times(2)).post(any(Entity.class), eq(String.class));
        }
    }

    @Test
    void testSendToTNT_withGenericExceptionOnBothAttempts_throwsException() {
        Client mockClient = mock(Client.class);
        WebTarget mockTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);

        try (MockedStatic<jakarta.ws.rs.client.ClientBuilder> clientBuilderMock = mockStatic(jakarta.ws.rs.client.ClientBuilder.class)) {
            jakarta.ws.rs.client.ClientBuilder mockClientBuilder = mock(jakarta.ws.rs.client.ClientBuilder.class);
            clientBuilderMock.when(jakarta.ws.rs.client.ClientBuilder::newClient).thenReturn(mockClient);

            when(mockClient.target(anyString())).thenReturn(mockTarget);
            when(mockTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBuilder);
            when(mockBuilder.cookie(any())).thenReturn(mockBuilder);
            RuntimeException expectedException = new RuntimeException("Connection timeout");
            when(mockBuilder.post(any(Entity.class), eq(String.class)))
                    .thenThrow(expectedException);

            assertThatThrownBy(() -> TrackAndTraceService.sendToTNT("{\"booking\":\"test\"}", "http://tnt-api.com", "test-token"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Connection timeout");

            verify(mockBuilder, times(2)).post(any(Entity.class), eq(String.class));
        }
    }

    @Test
    void testSendToTNT_withMixedExceptions_retriesAndSucceeds() {
        Client mockClient = mock(Client.class);
        WebTarget mockTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);

        try (MockedStatic<jakarta.ws.rs.client.ClientBuilder> clientBuilderMock = mockStatic(jakarta.ws.rs.client.ClientBuilder.class)) {
            jakarta.ws.rs.client.ClientBuilder mockClientBuilder = mock(jakarta.ws.rs.client.ClientBuilder.class);
            clientBuilderMock.when(jakarta.ws.rs.client.ClientBuilder::newClient).thenReturn(mockClient);

            when(mockClient.target(anyString())).thenReturn(mockTarget);
            when(mockTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBuilder);
            when(mockBuilder.cookie(any())).thenReturn(mockBuilder);
            when(mockBuilder.post(any(Entity.class), eq(String.class)))
                    .thenThrow(new RuntimeException("First error"))
                    .thenReturn("success");

            TrackAndTraceService.sendToTNT("{\"booking\":\"test\"}", "http://tnt-api.com", "test-token");

            verify(mockBuilder, times(2)).post(any(Entity.class), eq(String.class));
        }
    }

    @Test
    void testSendToTNT_verifiesCorrectApiEndpoint() {
        Client mockClient = mock(Client.class);
        WebTarget mockTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);

        try (MockedStatic<jakarta.ws.rs.client.ClientBuilder> clientBuilderMock = mockStatic(jakarta.ws.rs.client.ClientBuilder.class)) {
            jakarta.ws.rs.client.ClientBuilder mockClientBuilder = mock(jakarta.ws.rs.client.ClientBuilder.class);
            clientBuilderMock.when(jakarta.ws.rs.client.ClientBuilder::newClient).thenReturn(mockClient);

            when(mockClient.target(anyString())).thenReturn(mockTarget);
            when(mockTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBuilder);
            when(mockBuilder.cookie(any())).thenReturn(mockBuilder);
            when(mockBuilder.post(any(Entity.class), eq(String.class))).thenReturn("success");

            TrackAndTraceService.sendToTNT("{\"booking\":\"test\"}", "http://custom-api.com/endpoint", "token123");

            verify(mockClient).target("http://custom-api.com/endpoint");
        }
    }

    @Test
    void testSendToTNT_verifiesCookieIsSet() {
        Client mockClient = mock(Client.class);
        WebTarget mockTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);

        try (MockedStatic<jakarta.ws.rs.client.ClientBuilder> clientBuilderMock = mockStatic(jakarta.ws.rs.client.ClientBuilder.class)) {
            jakarta.ws.rs.client.ClientBuilder mockClientBuilder = mock(jakarta.ws.rs.client.ClientBuilder.class);
            clientBuilderMock.when(jakarta.ws.rs.client.ClientBuilder::newClient).thenReturn(mockClient);

            when(mockClient.target(anyString())).thenReturn(mockTarget);
            when(mockTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBuilder);
            when(mockBuilder.cookie(any())).thenReturn(mockBuilder);
            when(mockBuilder.post(any(Entity.class), eq(String.class))).thenReturn("success");

            TrackAndTraceService.sendToTNT("{\"booking\":\"test\"}", "http://tnt-api.com", "mytoken");

            verify(mockBuilder).cookie(any());
        }
    }

    @Test
    void testSendToTNT_verifiesCorrectMediaType() {
        Client mockClient = mock(Client.class);
        WebTarget mockTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);

        try (MockedStatic<jakarta.ws.rs.client.ClientBuilder> clientBuilderMock = mockStatic(jakarta.ws.rs.client.ClientBuilder.class)) {
            jakarta.ws.rs.client.ClientBuilder mockClientBuilder = mock(jakarta.ws.rs.client.ClientBuilder.class);
            clientBuilderMock.when(jakarta.ws.rs.client.ClientBuilder::newClient).thenReturn(mockClient);

            when(mockClient.target(anyString())).thenReturn(mockTarget);
            when(mockTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBuilder);
            when(mockBuilder.cookie(any())).thenReturn(mockBuilder);
            when(mockBuilder.post(any(Entity.class), eq(String.class))).thenReturn("success");

            TrackAndTraceService.sendToTNT("{\"booking\":\"test\"}", "http://tnt-api.com", "token");

            verify(mockTarget).request(MediaType.APPLICATION_JSON_TYPE);
        }
    }

    @Test
    void testSendToTNT_withEmptyBookingDetail_sendsSuccessfully() {
        Client mockClient = mock(Client.class);
        WebTarget mockTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);

        try (MockedStatic<jakarta.ws.rs.client.ClientBuilder> clientBuilderMock = mockStatic(jakarta.ws.rs.client.ClientBuilder.class)) {
            jakarta.ws.rs.client.ClientBuilder mockClientBuilder = mock(jakarta.ws.rs.client.ClientBuilder.class);
            clientBuilderMock.when(jakarta.ws.rs.client.ClientBuilder::newClient).thenReturn(mockClient);

            when(mockClient.target(anyString())).thenReturn(mockTarget);
            when(mockTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBuilder);
            when(mockBuilder.cookie(any())).thenReturn(mockBuilder);
            when(mockBuilder.post(any(Entity.class), eq(String.class))).thenReturn("success");

            TrackAndTraceService.sendToTNT("", "http://tnt-api.com", "token");

            verify(mockBuilder, times(1)).post(any(Entity.class), eq(String.class));
        }
    }
}
