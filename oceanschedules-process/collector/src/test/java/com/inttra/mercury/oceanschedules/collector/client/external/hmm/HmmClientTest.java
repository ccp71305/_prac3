package com.inttra.mercury.oceanschedules.collector.client.external.hmm;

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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HmmClientTest {

    @Mock
    private APIClient apiClient;

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private Response response;

    private HmmClient hmmClient;

    @BeforeEach
    void setUp() {
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.api.com");
        lenient().when(externalServiceDefinition.getHeaders()).thenReturn(new HashMap<>());
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getMethod()).thenReturn("POST");
        lenient().when(externalServiceDefinition.getName()).thenReturn("hmm");
        lenient().when(externalServiceDefinition.getScacs()).thenReturn(List.of("HDMU"));

        hmmClient = new HmmClient(externalServiceDefinition, apiClient, portPairDao);
        
        // Initialize TokenBucket with config to prevent NullPointerException
        com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig throttlingConfig = 
            com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();
        hmmClient.initializeTokenBucket(throttlingConfig);
    }

    @Test
    void testGetScacCodes() {
        List<String> scacs = hmmClient.getScacCodes();
        assertEquals(1, scacs.size());
        assertEquals("HDMU", scacs.get(0));
    }

    @Test
    void testInvokeExternalApiSuccess() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = hmmClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithNullResponse() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<ExternalAPIResponse> responses = hmmClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        assertNull(responses.get(0).getCarrierAPIResponse());
        assertNull(responses.get(1).getCarrierAPIResponse());
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithPartialFailure() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse))
                .thenThrow(new WebApplicationException("Connection timeout", response));

        when(response.getStatus()).thenReturn(503);

        List<ExternalAPIResponse> responses = hmmClient.invokeExternalApi(portPair);

        assertEquals(1, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("503"));
    }

    @Test
    void testInvokeExternalApiWithExternalAPIException() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Unexpected error", response));

        when(response.getStatus()).thenReturn(500);

        List<ExternalAPIResponse> responses = hmmClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("500"));
    }

    @Test
    void testInvokeExternalApiWithAllDateTypesFailing() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("API Error", response));

        when(response.getStatus()).thenReturn(400);

        List<ExternalAPIResponse> responses = hmmClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("400"));
    }

    @Test
    void testInvokeExternalApiSetsPeriodDateCorrectly() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";
        
        LocalDate currentDate = LocalDate.now(Clock.systemUTC());
        LocalDate pastDate = currentDate.minusDays(28);
        
        // Capture the actual periodDate values sent in the requests
        List<String> capturedPeriodDates = new ArrayList<>();
        
        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenAnswer(invocation -> {
                    String payload = invocation.getArgument(3);
                    // Extract periodDate from JSON payload using regex pattern
                    if (payload.contains("\"periodDate\":")) {
                        String periodDate = payload.replaceAll(".*\"periodDate\":\"([^\"]+)\".*", "$1");
                        capturedPeriodDates.add(periodDate);
                    }
                    return Optional.of(mockResponse);
                });

        hmmClient.invokeExternalApi(portPair);

        assertEquals(2, capturedPeriodDates.size());
        assertEquals(pastDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")), capturedPeriodDates.get(0));
        assertEquals(currentDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")), capturedPeriodDates.get(1));
    }

    @Test
    void testInvokeExternalApiCreatesCorrectExternalAPIResponse() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = hmmClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        
        ExternalAPIResponse firstResponse = responses.get(0);
        assertEquals("HDMU", firstResponse.getScac());
        assertEquals(mockResponse, firstResponse.getCarrierAPIResponse());
        assertEquals(1, firstResponse.getPortPairId());
        assertEquals("pastDate", firstResponse.getDateIndicator());
        assertEquals("USNYC", firstResponse.getOriginUnLoc());
        assertEquals("GBLON", firstResponse.getDestinationUnLoc());

        ExternalAPIResponse secondResponse = responses.get(1);
        assertEquals("HDMU", secondResponse.getScac());
        assertEquals(mockResponse, secondResponse.getCarrierAPIResponse());
        assertEquals(1, secondResponse.getPortPairId());
        assertEquals("currentDate", secondResponse.getDateIndicator());
    }

    @Test
    void testInvokeExternalApiWithRuntimeException() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Not found"));

        List<ExternalAPIResponse> responses = hmmClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithWebApplicationException() {
        PortPair portPair = createPortPair();

        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Service Unavailable", response));

        when(response.getStatus()).thenReturn(503);

        List<ExternalAPIResponse> responses = hmmClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("503"));
    }

    @Test
    void testInvokeExternalApiSetsWeekTermToFour() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";
        
        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenAnswer(invocation -> {
                    String payload = invocation.getArgument(3);
                    assertTrue(payload.contains("\"weekTerm\":\"4\""), "WeekTerm should be set to 4");
                    return Optional.of(mockResponse);
                });

        hmmClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
    }

    @Test
    void testInvokeExternalApiSetsWebSortAndWebPriority() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";
        
        when(apiClient.post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class)))
                .thenAnswer(invocation -> {
                    String payload = invocation.getArgument(3);
                    assertTrue(payload.contains("\"webSort\":\"D\""), "WebSort should be set to D");
                    assertTrue(payload.contains("\"webPriority\":\"A\""), "WebPriority should be set to A");
                    return Optional.of(mockResponse);
                });

        hmmClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).post(eq("http://test.api.com"), isNull(), isNull(), anyString(), any(GenericType.class));
    }

    private PortPair createPortPair() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setScac("HDMU");
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setRequestPayload("{\"polCode\":\"USNYC\",\"podCode\":\"GBLON\"}");
        return portPair;
    }
}
