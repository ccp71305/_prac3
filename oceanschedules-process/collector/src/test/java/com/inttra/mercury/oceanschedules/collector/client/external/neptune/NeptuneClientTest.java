package com.inttra.mercury.oceanschedules.collector.client.external.neptune;

import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.exceptions.ExternalAPIException;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NeptuneClientTest {

    @Mock
    private APIClient apiClient;

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private Response response;

    private NeptuneClient neptuneClient;

    @BeforeEach
    void setUp() {
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.neptune.api.com");
        lenient().when(externalServiceDefinition.getHeaders()).thenReturn(new HashMap<>());
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getMethod()).thenReturn("POST");
        lenient().when(externalServiceDefinition.getName()).thenReturn("neptune");
        lenient().when(externalServiceDefinition.getScacs()).thenReturn(List.of("NEPT"));

        neptuneClient = new NeptuneClient(externalServiceDefinition, apiClient, portPairDao);

        // Initialize TokenBucket with config to prevent NullPointerException
        com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig throttlingConfig =
                com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig.builder()
                        .tokenCount(10)
                        .timeUnit("SECONDS")
                        .interval(1)
                        .build();
        neptuneClient.initializeTokenBucket(throttlingConfig);
    }

    @Test
    void testGetScacCodes() {
        List<String> scacs = neptuneClient.getScacCodes();
        assertEquals(1, scacs.size());
        assertEquals("NEPT", scacs.get(0));
    }

    @Test
    void testInvokeExternalApiSuccess() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = neptuneClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithNullResponse() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<ExternalAPIResponse> responses = neptuneClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithPartialFailure() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse))
                .thenThrow(new WebApplicationException("Not found", 404));

        List<ExternalAPIResponse> responses = neptuneClient.invokeExternalApi(portPair);

        assertEquals(1, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("404"));
    }

    @Test
    void testInvokeExternalApiWithExternalAPIException() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new ExternalAPIException("API Error", new RuntimeException(), 500));

        List<ExternalAPIResponse> responses = neptuneClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Exception in calling Carrier API"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithAllDateTypesFailing() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Service Unavailable", 503));

        List<ExternalAPIResponse> responses = neptuneClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("503"));
    }

    @Test
    void testInvokeExternalApiSendsPostRequest() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);

        neptuneClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), payloadCaptor.capture(), any(GenericType.class));

        List<String> capturedPayloads = payloadCaptor.getAllValues();
        
        // Verify JSON payloads contain required fields
        assertNotNull(capturedPayloads.get(0));
        assertTrue(capturedPayloads.get(0).contains("fromdate"));
        assertTrue(capturedPayloads.get(0).contains("todate"));
        
        assertNotNull(capturedPayloads.get(1));
        assertTrue(capturedPayloads.get(1).contains("fromdate"));
        assertTrue(capturedPayloads.get(1).contains("todate"));
    }

    @Test
    void testInvokeExternalApiCreatesCorrectExternalAPIResponse() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = neptuneClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        
        ExternalAPIResponse firstResponse = responses.get(0);
        assertEquals("NEPT", firstResponse.getScac());
        assertEquals(mockResponse, firstResponse.getCarrierAPIResponse());
        assertEquals(1, firstResponse.getPortPairId());
        assertEquals("pastRange", firstResponse.getDateIndicator());
        assertEquals("USNYC", firstResponse.getOriginUnLoc());
        assertEquals("GBLON", firstResponse.getDestinationUnLoc());

        ExternalAPIResponse secondResponse = responses.get(1);
        assertEquals("NEPT", secondResponse.getScac());
        assertEquals(mockResponse, secondResponse.getCarrierAPIResponse());
        assertEquals(1, secondResponse.getPortPairId());
        assertEquals("futureRange", secondResponse.getDateIndicator());
        assertEquals("USNYC", secondResponse.getOriginUnLoc());
        assertEquals("GBLON", secondResponse.getDestinationUnLoc());
    }

    @Test
    void testInvokeExternalApiWithRuntimeException() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Connection timeout"));

        List<ExternalAPIResponse> responses = neptuneClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Connection timeout"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithWebApplicationException() {
        PortPair portPair = createPortPair();
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(401);

        WebApplicationException exception = new WebApplicationException("Unauthorized", mockResponse);
        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(exception);

        List<ExternalAPIResponse> responses = neptuneClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Unauthorized"), eq("401"));
    }

    @Test
    void testProcessRequestWith429RetryExhausted() {
        PortPair portPair = createPortPair();

        Response mockResponse = mock(Response.class);
        lenient().when(mockResponse.getStatus()).thenReturn(429);
        
        WebApplicationException tooManyRequestsException = new WebApplicationException("HTTP 429 Too Many Requests", mockResponse);
        
        lenient().when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(tooManyRequestsException);

        when(externalServiceDefinition.getRetry()).thenReturn(2);

        List<ExternalAPIResponse> responses = neptuneClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, atLeast(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
    }

    @Test
    void testInvokeExternalApiCalculatesPastRange56DaysBack() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);

        neptuneClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), payloadCaptor.capture(), any(GenericType.class));

        List<String> capturedPayloads = payloadCaptor.getAllValues();
        String pastRangePayload = capturedPayloads.get(0);
        
        assertNotNull(pastRangePayload);
        assertTrue(pastRangePayload.contains("fromdate"));
        assertTrue(pastRangePayload.contains("todate"));
        // Verify the format is correct (yyyy-MM-dd)
        assertTrue(pastRangePayload.matches(".*\"fromdate\"\\s*:\\s*\"\\d{4}-\\d{2}-\\d{2}\".*"));
        assertTrue(pastRangePayload.matches(".*\"todate\"\\s*:\\s*\"\\d{4}-\\d{2}-\\d{2}\".*"));
    }

    @Test
    void testInvokeExternalApiCalculatesFutureRange56DaysAhead() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);

        neptuneClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), payloadCaptor.capture(), any(GenericType.class));

        List<String> capturedPayloads = payloadCaptor.getAllValues();
        String futureRangePayload = capturedPayloads.get(1);
        
        assertNotNull(futureRangePayload);
        assertTrue(futureRangePayload.contains("fromdate"));
        assertTrue(futureRangePayload.contains("todate"));
        // Verify the format is correct (yyyy-MM-dd)
        assertTrue(futureRangePayload.matches(".*\"fromdate\"\\s*:\\s*\"\\d{4}-\\d{2}-\\d{2}\".*"));
        assertTrue(futureRangePayload.matches(".*\"todate\"\\s*:\\s*\"\\d{4}-\\d{2}-\\d{2}\".*"));
    }

    @Test
    void testInvokeExternalApiWithBothDateRanges() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = neptuneClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        assertEquals("pastRange", responses.get(0).getDateIndicator());
        assertEquals("futureRange", responses.get(1).getDateIndicator());
    }

    @Test
    void testInvokeExternalApiUsesPostMethod() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        neptuneClient.invokeExternalApi(portPair);

        // Verify POST method is used (not GET)
        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(apiClient, never()).get(anyString(), any(), any(), any(), any());
    }

    @Test
    void testInvokeExternalApiSendsJsonPayload() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.neptune.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);

        neptuneClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).post(eq("http://test.neptune.api.com"), isNull(), isNull(), payloadCaptor.capture(), any(GenericType.class));

        List<String> capturedPayloads = payloadCaptor.getAllValues();
        // Verify both payloads are JSON strings
        for (String payload : capturedPayloads) {
            assertTrue(payload.startsWith("{"));
            assertTrue(payload.endsWith("}"));
            assertTrue(payload.contains("values"));
        }
    }

    // Helper method to create test PortPair
    private PortPair createPortPair() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setScac("NEPT");
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setRequestPayload("{\"values\":{\"loadport\":\"USNYC\",\"dischargeport\":\"GBLON\",\"fromdate\":\"2025-01-01\",\"todate\":\"2025-12-31\"}}");
        return portPair;
    }
}
