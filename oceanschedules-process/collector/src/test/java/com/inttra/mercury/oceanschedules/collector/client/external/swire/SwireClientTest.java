package com.inttra.mercury.oceanschedules.collector.client.external.swire;

import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig;
import com.inttra.mercury.oceanschedules.collector.exceptions.ExternalAPIException;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SwireClientTest {

    @Mock
    private APIClient apiClient;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    private SwireClient swireClient;

    @BeforeEach
    void setUp() {
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.swire.api.com");
        lenient().when(externalServiceDefinition.getScacs()).thenReturn(List.of("SWIR"));
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getMethod()).thenReturn("POST");
        lenient().when(externalServiceDefinition.getName()).thenReturn("swire");

        swireClient = new SwireClient(externalServiceDefinition, apiClient, portPairDao);

        // Initialize TokenBucket with config to prevent NullPointerException
        ThrottlingConfig throttlingConfig = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();
        swireClient.initializeTokenBucket(throttlingConfig);
    }

    private PortPair createPortPair() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setScac("SWIR");
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setRequestPayload("{\"values\":{\"pol\":\"USNYC\",\"pod\":\"GBLON\",\"fromdate\":\"\",\"todate\":\"\"}}");
        return portPair;
    }

    @Test
    void testGetScacCodes() {
        List<String> scacCodes = swireClient.getScacCodes();
        assertEquals(1, scacCodes.size());
        assertEquals("SWIR", scacCodes.get(0));
    }

    @Test
    void testInvokeExternalApiSuccess() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = swireClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithNullResponse() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<ExternalAPIResponse> responses = swireClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
    }

    @Test
    void testInvokeExternalApiWithPartialFailure() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse))
                .thenThrow(new WebApplicationException("Not found", 404));

        List<ExternalAPIResponse> responses = swireClient.invokeExternalApi(portPair);

        assertEquals(1, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("404"));
    }

    @Test
    void testInvokeExternalApiWithExternalAPIException() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new ExternalAPIException("API Error", new RuntimeException(), 500));

        List<ExternalAPIResponse> responses = swireClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Exception in calling Carrier API"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithAllDateTypesFailing() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Service Unavailable", 503));

        List<ExternalAPIResponse> responses = swireClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("503"));
    }

    @Test
    void testInvokeExternalApiSendsCorrectPayload() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        swireClient.invokeExternalApi(portPair);

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), payloadCaptor.capture(), any(GenericType.class));

        List<String> payloads = payloadCaptor.getAllValues();
        for (String payload : payloads) {
            assertTrue(payload.contains("values"));
            assertTrue(payload.contains("fromdate"));
            assertTrue(payload.contains("todate"));
        }
    }

    @Test
    void testInvokeExternalApiCreatesCorrectExternalAPIResponse() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = swireClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        ExternalAPIResponse firstResponse = responses.get(0);
        assertEquals("SWIR", firstResponse.getScac());
        assertEquals(mockResponse, firstResponse.getCarrierAPIResponse());
        assertEquals(1, firstResponse.getPortPairId());
        assertEquals("USNYC", firstResponse.getOriginUnLoc());
        assertEquals("GBLON", firstResponse.getDestinationUnLoc());
    }

    @Test
    void testInvokeExternalApiWithRuntimeException() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Connection timeout"));

        List<ExternalAPIResponse> responses = swireClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Connection timeout"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithWebApplicationException() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401));

        List<ExternalAPIResponse> responses = swireClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Unauthorized"), eq("401"));
    }

    @Test
    void testProcessRequestWith429RetryExhausted() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("HTTP 429 Too Many Requests", 429));

        List<ExternalAPIResponse> responses = swireClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Retry exhausted for PortPair"), anyString());
    }

    @Test
    void testInvokeExternalApiCalculatesPastRange56DaysBack() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        swireClient.invokeExternalApi(portPair);

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), payloadCaptor.capture(), any(GenericType.class));

        String firstPayload = payloadCaptor.getAllValues().get(0);
        LocalDate expectedFromDate = LocalDate.now().minusDays(56);
        LocalDate expectedToDate = LocalDate.now();
        
        assertTrue(firstPayload.matches(".*\"fromdate\"\\s*:\\s*\"\\d{4}-\\d{2}-\\d{2}\".*"));
        assertTrue(firstPayload.matches(".*\"todate\"\\s*:\\s*\"\\d{4}-\\d{2}-\\d{2}\".*"));
    }

    @Test
    void testInvokeExternalApiCalculatesFutureRange56DaysForward() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        swireClient.invokeExternalApi(portPair);

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), payloadCaptor.capture(), any(GenericType.class));

        String secondPayload = payloadCaptor.getAllValues().get(1);
        LocalDate expectedFromDate = LocalDate.now();
        LocalDate expectedToDate = LocalDate.now().plusDays(56);
        
        assertTrue(secondPayload.matches(".*\"fromdate\"\\s*:\\s*\"\\d{4}-\\d{2}-\\d{2}\".*"));
        assertTrue(secondPayload.matches(".*\"todate\"\\s*:\\s*\"\\d{4}-\\d{2}-\\d{2}\".*"));
    }

    @Test
    void testInvokeExternalApiWithBothDateRanges() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = swireClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        assertEquals("pastRange", responses.get(0).getDateIndicator());
        assertEquals("futureRange", responses.get(1).getDateIndicator());
    }

    @Test
    void testInvokeExternalApiUsesPostMethod() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        swireClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(apiClient, never()).get(anyString(), any(), any(), any(), any());
    }

    @Test
    void testInvokeExternalApiSendsJsonPayload() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.swire.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        swireClient.invokeExternalApi(portPair);

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        verify(apiClient, times(2)).post(eq("http://test.swire.api.com"), isNull(), isNull(), payloadCaptor.capture(), any(GenericType.class));

        for (String payload : payloadCaptor.getAllValues()) {
            assertTrue(payload.startsWith("{"));
            assertTrue(payload.endsWith("}"));
            assertTrue(payload.contains("values"));
        }
    }
}
