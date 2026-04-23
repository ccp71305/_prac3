package com.inttra.mercury.oceanschedules.collector.client.external.marfret;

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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarfretClientTest {

    @Mock
    private APIClient apiClient;

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private Response response;

    private MarfretClient marfretClient;

    @BeforeEach
    void setUp() {
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("pin", "test-pin-123");
        
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.marfret.api.com");
        lenient().when(externalServiceDefinition.getHeaders()).thenReturn(new HashMap<>());
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getMethod()).thenReturn("GET");
        lenient().when(externalServiceDefinition.getName()).thenReturn("marfret");
        lenient().when(externalServiceDefinition.getScacs()).thenReturn(List.of("MFUS"));
        lenient().when(externalServiceDefinition.getQueryParams()).thenReturn(queryParams);

        marfretClient = new MarfretClient(externalServiceDefinition, apiClient, portPairDao);

        // Initialize TokenBucket with config to prevent NullPointerException
        com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig throttlingConfig =
                com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig.builder()
                        .tokenCount(10)
                        .timeUnit("SECONDS")
                        .interval(1)
                        .build();
        marfretClient.initializeTokenBucket(throttlingConfig);
    }

    @Test
    void testGetScacCodes() {
        List<String> scacs = marfretClient.getScacCodes();
        assertEquals(1, scacs.size());
        assertEquals("MFUS", scacs.get(0));
    }

    @Test
    void testInvokeExternalApiSuccess() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = marfretClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithNullResponse() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<ExternalAPIResponse> responses = marfretClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithPartialFailure() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse))
                .thenThrow(new WebApplicationException("Not found", 404));

        List<ExternalAPIResponse> responses = marfretClient.invokeExternalApi(portPair);

        assertEquals(1, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("404"));
    }

    @Test
    void testInvokeExternalApiWithExternalAPIException() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new ExternalAPIException("API Error", new RuntimeException(), 500));

        List<ExternalAPIResponse> responses = marfretClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Exception in calling Carrier API"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithAllDateTypesFailing() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Service Unavailable", 503));

        List<ExternalAPIResponse> responses = marfretClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("503"));
    }

    @Test
    void testInvokeExternalApiSetsDateTypesCorrectly() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        marfretClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), paramsCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        
        // First call - pastDate (36 days back)
        assertEquals("test-pin-123", capturedParams.get(0).getFirst("pin"));
        assertEquals("MFUS", capturedParams.get(0).getFirst("scac"));
        assertEquals("6", capturedParams.get(0).getFirst("weeksOut"));
        assertNotNull(capturedParams.get(0).getFirst("searchDate"));

        // Second call - currentDate (0 days back)
        assertEquals("test-pin-123", capturedParams.get(1).getFirst("pin"));
        assertEquals("MFUS", capturedParams.get(1).getFirst("scac"));
        assertEquals("6", capturedParams.get(1).getFirst("weeksOut"));
        assertNotNull(capturedParams.get(1).getFirst("searchDate"));
    }

    @Test
    void testInvokeExternalApiCreatesCorrectExternalAPIResponse() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = marfretClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        
        ExternalAPIResponse firstResponse = responses.get(0);
        assertEquals("MFUS", firstResponse.getScac());
        assertEquals(mockResponse, firstResponse.getCarrierAPIResponse());
        assertEquals(1, firstResponse.getPortPairId());
        assertEquals("pastDate", firstResponse.getDateIndicator());
        assertEquals("USNYC", firstResponse.getOriginUnLoc());
        assertEquals("GBLON", firstResponse.getDestinationUnLoc());

        ExternalAPIResponse secondResponse = responses.get(1);
        assertEquals("MFUS", secondResponse.getScac());
        assertEquals(mockResponse, secondResponse.getCarrierAPIResponse());
        assertEquals(1, secondResponse.getPortPairId());
        assertEquals("currentDate", secondResponse.getDateIndicator());
        assertEquals("USNYC", secondResponse.getOriginUnLoc());
        assertEquals("GBLON", secondResponse.getDestinationUnLoc());
    }

    @Test
    void testInvokeExternalApiWithRuntimeException() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Connection timeout"));

        List<ExternalAPIResponse> responses = marfretClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Connection timeout"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithWebApplicationException() {
        PortPair portPair = createPortPair();
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(401);

        WebApplicationException exception = new WebApplicationException("Unauthorized", mockResponse);
        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(exception);

        List<ExternalAPIResponse> responses = marfretClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Unauthorized"), eq("401"));
    }

    @Test
    void testInvokeExternalApiSetsWeeksOut6() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        marfretClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), paramsCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        assertEquals("6", capturedParams.get(0).getFirst("weeksOut"));
        assertEquals("6", capturedParams.get(1).getFirst("weeksOut"));
    }

    @Test
    void testProcessRequestWith429RetryExhausted() {
        PortPair portPair = createPortPair();

        Response mockResponse = mock(Response.class);
        lenient().when(mockResponse.getStatus()).thenReturn(429);
        
        WebApplicationException tooManyRequestsException = new WebApplicationException("HTTP 429 Too Many Requests", mockResponse);
        
        lenient().when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(tooManyRequestsException);

        when(externalServiceDefinition.getRetry()).thenReturn(2);

        List<ExternalAPIResponse> responses = marfretClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, atLeast(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
    }

    @Test
    void testInvokeExternalApiCalculatesPastDate36DaysBack() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";
        List<String> capturedDates = new ArrayList<>();

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenAnswer(invocation -> {
                    MultivaluedMap<String, Object> params = invocation.getArgument(2);
                    String searchDate = (String) params.getFirst("searchDate");
                    capturedDates.add(searchDate);
                    return Optional.of(mockResponse);
                });

        marfretClient.invokeExternalApi(portPair);

        LocalDate expectedPastDate = LocalDate.now().minusDays(36);
        String expectedDateString = expectedPastDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        // Verify that one of the API calls was made with the past date parameter
        assertTrue(capturedDates.contains(expectedDateString), 
            "Expected to find past date " + expectedDateString + " in API calls. Found: " + capturedDates);
    }

    @Test
    void testInvokeExternalApiCalculatesCurrentDate0DaysBack() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        marfretClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), paramsCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        String currentDate = (String) capturedParams.get(1).getFirst("searchDate");
        LocalDate expectedCurrentDate = LocalDate.now().minusDays(0);
        
        assertNotNull(currentDate);
        assertTrue(currentDate.contains(String.valueOf(expectedCurrentDate.getYear())));
    }

    @Test
    void testInvokeExternalApiSetsPinFromConfiguration() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        marfretClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), paramsCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        assertEquals("test-pin-123", capturedParams.get(0).getFirst("pin"));
        assertEquals("test-pin-123", capturedParams.get(1).getFirst("pin"));
    }

    @Test
    void testInvokeExternalApiSetsScacToMFUS() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        marfretClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), paramsCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        assertEquals("MFUS", capturedParams.get(0).getFirst("scac"));
        assertEquals("MFUS", capturedParams.get(1).getFirst("scac"));
    }

    @Test
    void testInvokeExternalApiQueryParamsAllCorrect() {
        PortPair portPair = createPortPair();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<Map<String, Object>> snapshots = new ArrayList<>();

        when(apiClient.get(eq("http://test.marfret.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenAnswer(invocation -> {
                    MultivaluedMap<String, Object> params = invocation.getArgument(2);
                    // Snapshot values at call-time since the map is mutated across iterations
                    Map<String, Object> snapshot = new HashMap<>();
                    snapshot.put("pin", params.getFirst("pin"));
                    snapshot.put("scac", params.getFirst("scac"));
                    snapshot.put("weeksOut", params.getFirst("weeksOut"));
                    snapshot.put("searchDate", params.getFirst("searchDate"));
                    snapshots.add(snapshot);
                    return Optional.of("{\"schedules\": []}");
                });

        marfretClient.invokeExternalApi(portPair);

        assertEquals(2, snapshots.size());

        // First call — pastDate (36 days back)
        assertEquals("test-pin-123", snapshots.get(0).get("pin"));
        assertEquals("MFUS", snapshots.get(0).get("scac"));
        assertEquals("6", snapshots.get(0).get("weeksOut"));
        assertEquals(today.minusDays(36).format(formatter), snapshots.get(0).get("searchDate"));

        // Second call — currentDate
        assertEquals("test-pin-123", snapshots.get(1).get("pin"));
        assertEquals("MFUS", snapshots.get(1).get("scac"));
        assertEquals("6", snapshots.get(1).get("weeksOut"));
        assertEquals(today.format(formatter), snapshots.get(1).get("searchDate"));
    }

    // Helper method to create test PortPair
    private PortPair createPortPair() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setScac("MFUS");
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setRequestPayload("{\"collectionOriginUNLocationCode\":\"USNYC\",\"deliveryDestinationUNLocationCode\":\"GBLON\"}");
        return portPair;
    }
}
