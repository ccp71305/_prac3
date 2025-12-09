package com.inttra.mercury.oceanschedules.collector.client.external.evergreen;

import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import com.inttra.mercury.oceanschedules.process.common.model.external.evergreen.EvergreenAccessToken;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvergreenClientTest {

    @Mock
    private APIClient apiClient;

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private EvergreenAuthClient evergreenAuthClient;

    @Mock
    private Response response;

    private EvergreenClient evergreenClient;

    @BeforeEach
    void setUp() {
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.api.com");
        lenient().when(externalServiceDefinition.getHeaders()).thenReturn(new HashMap<>());
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getMethod()).thenReturn("GET");
        lenient().when(externalServiceDefinition.getName()).thenReturn("evergreen");
        lenient().when(externalServiceDefinition.getScacs()).thenReturn(List.of("EGLV"));

        EvergreenAccessToken token = new EvergreenAccessToken();
        token.setAccessToken("test-token-12345");
        lenient().when(evergreenAuthClient.getToken()).thenReturn(token);

        evergreenClient = new EvergreenClient(externalServiceDefinition, apiClient, portPairDao, evergreenAuthClient);

        // Initialize TokenBucket with config to prevent NullPointerException
        com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig throttlingConfig =
            com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();
        evergreenClient.initializeTokenBucket(throttlingConfig);
    }

    @Test
    void testGetScacCodes() {
        List<String> scacs = evergreenClient.getScacCodes();
        assertEquals(1, scacs.size());
        assertEquals("EGLV", scacs.get(0));
    }

    @Test
    void testInvokeExternalApiSuccess() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = evergreenClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithNullResponse() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<ExternalAPIResponse> responses = evergreenClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        assertNull(responses.get(0).getCarrierAPIResponse());
        assertNull(responses.get(1).getCarrierAPIResponse());
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithPartialFailure() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse))
                .thenThrow(new WebApplicationException("Connection timeout", response));

        when(response.getStatus()).thenReturn(503);

        List<ExternalAPIResponse> responses = evergreenClient.invokeExternalApi(portPair);

        assertEquals(1, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("503"));
    }

    @Test
    void testInvokeExternalApiWithExternalAPIException() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Unexpected error", response));

        when(response.getStatus()).thenReturn(500);

        List<ExternalAPIResponse> responses = evergreenClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("500"));
    }

    @Test
    void testInvokeExternalApiWithAllDateTypesFailing() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("API Error", response));

        when(response.getStatus()).thenReturn(400);

        List<ExternalAPIResponse> responses = evergreenClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("400"));
    }

    @Test
    void testInvokeExternalApiSetsDepartureDateCorrectly() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        LocalDate currentDate = LocalDate.now(Clock.systemUTC());
        LocalDate pastDate = currentDate.minusDays(56);
        LocalDate futureDate = currentDate.plusDays(56);

        // Capture the actual date values sent in the requests
        List<String> capturedStartDates = new ArrayList<>();
        List<String> capturedEndDates = new ArrayList<>();

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenAnswer(invocation -> {
                    MultivaluedMap<String, String> params = invocation.getArgument(2);
                    if (params.containsKey("departureStartDate")) {
                        capturedStartDates.add(params.getFirst("departureStartDate"));
                    }
                    if (params.containsKey("departureEndDate")) {
                        capturedEndDates.add(params.getFirst("departureEndDate"));
                    }
                    return Optional.of(mockResponse);
                });

        evergreenClient.invokeExternalApi(portPair);

        assertEquals(2, capturedStartDates.size());
        assertEquals(2, capturedEndDates.size());
        
        // First call: past range (56 days ago to today)
        assertEquals(pastDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")), capturedStartDates.get(0));
        assertEquals(currentDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")), capturedEndDates.get(0));
        
        // Second call: future range (today to 56 days from now)
        assertEquals(currentDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")), capturedStartDates.get(1));
        assertEquals(futureDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")), capturedEndDates.get(1));
    }

    @Test
    void testInvokeExternalApiCreatesCorrectExternalAPIResponse() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = evergreenClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());

        ExternalAPIResponse firstResponse = responses.get(0);
        assertEquals("EGLV", firstResponse.getScac());
        assertEquals(mockResponse, firstResponse.getCarrierAPIResponse());
        assertEquals(1, firstResponse.getPortPairId());
        assertEquals("pastRange", firstResponse.getDateIndicator());
        assertEquals("USNYC", firstResponse.getOriginUnLoc());
        assertEquals("GBLON", firstResponse.getDestinationUnLoc());

        ExternalAPIResponse secondResponse = responses.get(1);
        assertEquals("EGLV", secondResponse.getScac());
        assertEquals(mockResponse, secondResponse.getCarrierAPIResponse());
        assertEquals(1, secondResponse.getPortPairId());
        assertEquals("futureRange", secondResponse.getDateIndicator());
    }

    @Test
    void testInvokeExternalApiWithRuntimeException() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Not found"));

        List<ExternalAPIResponse> responses = evergreenClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithWebApplicationException() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Service Unavailable", response));

        when(response.getStatus()).thenReturn(503);

        List<ExternalAPIResponse> responses = evergreenClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("503"));
    }

    @Test
    void testGetHeadersIncludesAuthorizationToken() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenAnswer(invocation -> {
                    MultivaluedMap<String, Object> headers = invocation.getArgument(1);
                    assertTrue(headers.containsKey("Authorization"), "Authorization header should be present");
                    assertEquals("Bearer test-token-12345", headers.getFirst("Authorization"));
                    return Optional.of(mockResponse);
                });

        evergreenClient.invokeExternalApi(portPair);

        verify(evergreenAuthClient, atLeast(2)).getToken();
    }

    @Test
    void testInvokeExternalApiSetsDateRange56Days() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        List<Integer> dayDifferences = new ArrayList<>();

        when(apiClient.get(eq("http://test.api.com"), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenAnswer(invocation -> {
                    MultivaluedMap<String, String> params = invocation.getArgument(2);
                    String startDate = params.getFirst("departureStartDate");
                    String endDate = params.getFirst("departureEndDate");
                    
                    if (startDate != null && endDate != null) {
                        LocalDate start = LocalDate.parse(startDate);
                        LocalDate end = LocalDate.parse(endDate);
                        dayDifferences.add((int) java.time.temporal.ChronoUnit.DAYS.between(start, end));
                    }
                    return Optional.of(mockResponse);
                });

        evergreenClient.invokeExternalApi(portPair);

        assertEquals(2, dayDifferences.size());
        assertEquals(56, dayDifferences.get(0)); // Past range: 56 days
        assertEquals(56, dayDifferences.get(1)); // Future range: 56 days
    }

    private PortPair createPortPair() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setScac("EGLV");
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setRequestPayload("{\"placeOfReceipt\":\"USNYC\",\"placeOfDelivery\":\"GBLON\"}");
        return portPair;
    }
}
