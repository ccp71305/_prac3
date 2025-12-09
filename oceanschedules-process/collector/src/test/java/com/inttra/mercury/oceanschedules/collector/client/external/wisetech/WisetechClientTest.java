package com.inttra.mercury.oceanschedules.collector.client.external.wisetech;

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
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WisetechClientTest {

    @Mock
    private APIClient apiClient;

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private Response response;

    private WisetechClient wisetechClient;

    @BeforeEach
    void setUp() {
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.wisetech.api.com");
        lenient().when(externalServiceDefinition.getHeaders()).thenReturn(new HashMap<>());
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getMethod()).thenReturn("GET");
        lenient().when(externalServiceDefinition.getName()).thenReturn("wisetech");
        lenient().when(externalServiceDefinition.getScacs()).thenReturn(List.of("TEST"));

        wisetechClient = new WisetechClient(externalServiceDefinition, apiClient, portPairDao);

        // Initialize TokenBucket with config to prevent NullPointerException
        com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig throttlingConfig =
                com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig.builder()
                        .tokenCount(10)
                        .timeUnit("SECONDS")
                        .interval(1)
                        .build();
        wisetechClient.initializeTokenBucket(throttlingConfig);
    }

    @Test
    void testGetScacCodes() {
        List<String> scacs = wisetechClient.getScacCodes();
        assertEquals(1, scacs.size());
        assertEquals("TEST", scacs.get(0));
    }

    @Test
    void testInvokeExternalApiSuccess() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithNullResponse() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithPartialFailure() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse))
                .thenThrow(new WebApplicationException("Not found", 404));

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        assertEquals(1, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("404"));
    }

    @Test
    void testInvokeExternalApiWithExternalAPIException() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new ExternalAPIException("API Error", new RuntimeException(), 500));

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Exception in calling Carrier API"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithAllDateTypesFailing() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Service Unavailable", 503));

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("503"));
    }

    @Test
    void testInvokeExternalApiSetsDateRangesCorrectly() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        wisetechClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), paramsCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        
        // First call - pastRange (56 days back to current)
        assertNotNull(capturedParams.get(0).getFirst("EtdFrom"));
        assertNotNull(capturedParams.get(0).getFirst("EtdTo"));
        assertEquals("TEST", capturedParams.get(0).getFirst("CarrierCode"));

        // Second call - futureRange (current to 56 days ahead)
        assertNotNull(capturedParams.get(1).getFirst("EtdFrom"));
        assertNotNull(capturedParams.get(1).getFirst("EtdTo"));
        assertEquals("TEST", capturedParams.get(1).getFirst("CarrierCode"));
    }

    @Test
    void testInvokeExternalApiCreatesCorrectExternalAPIResponse() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        
        ExternalAPIResponse firstResponse = responses.get(0);
        assertEquals("TEST", firstResponse.getScac());
        assertEquals(mockResponse, firstResponse.getCarrierAPIResponse());
        assertEquals(1, firstResponse.getPortPairId());
        assertEquals("pastRange", firstResponse.getDateIndicator());
        assertEquals("USNYC", firstResponse.getOriginUnLoc());
        assertEquals("GBLON", firstResponse.getDestinationUnLoc());

        ExternalAPIResponse secondResponse = responses.get(1);
        assertEquals("TEST", secondResponse.getScac());
        assertEquals(mockResponse, secondResponse.getCarrierAPIResponse());
        assertEquals(1, secondResponse.getPortPairId());
        assertEquals("futureRange", secondResponse.getDateIndicator());
        assertEquals("USNYC", secondResponse.getOriginUnLoc());
        assertEquals("GBLON", secondResponse.getDestinationUnLoc());
    }

    @Test
    void testInvokeExternalApiWithRuntimeException() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Connection timeout"));

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Connection timeout"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithWebApplicationException() {
        PortPair portPair = createPortPair();
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(401);

        WebApplicationException exception = new WebApplicationException("Unauthorized", mockResponse);
        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(exception);

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Unauthorized"), eq("401"));
    }

    @Test
    void testProcessRequestWith429RetryExhausted() {
        PortPair portPair = createPortPair();

        Response mockResponse = mock(Response.class);
        lenient().when(mockResponse.getStatus()).thenReturn(429);
        
        WebApplicationException tooManyRequestsException = new WebApplicationException("HTTP 429 Too Many Requests", mockResponse);
        
        lenient().when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(tooManyRequestsException);

        when(externalServiceDefinition.getRetry()).thenReturn(2);

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, atLeast(2)).get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
    }

    @Test
    void testInvokeExternalApiCalculatesPastRange56DaysBack() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        wisetechClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), paramsCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        String fromDate = (String) capturedParams.get(0).getFirst("EtdFrom");
        String toDate = (String) capturedParams.get(0).getFirst("EtdTo");
        
        assertNotNull(fromDate);
        assertNotNull(toDate);
        
        // Verify the format is correct (yyyy-MM-dd)
        assertTrue(fromDate.matches("\\d{4}-\\d{2}-\\d{2}"));
        assertTrue(toDate.matches("\\d{4}-\\d{2}-\\d{2}"));
        
        // Verify date range is correct - past range is 56 days back to current
        // Parse actual dates
        LocalDate actualFromDate = LocalDate.parse(fromDate);
        LocalDate actualToDate = LocalDate.parse(toDate);
        
        // Verify the date range is 56 days
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(actualFromDate, actualToDate);
        assertEquals(56, daysBetween, "Past range should be 56 days");
    }

    @Test
    void testInvokeExternalApiCalculatesFutureRange56DaysAhead() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        wisetechClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), paramsCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        String fromDate = (String) capturedParams.get(1).getFirst("EtdFrom");
        String toDate = (String) capturedParams.get(1).getFirst("EtdTo");
        
        assertNotNull(fromDate);
        assertNotNull(toDate);
        
        // Verify the format is correct (yyyy-MM-dd)
        assertTrue(fromDate.matches("\\d{4}-\\d{2}-\\d{2}"));
        assertTrue(toDate.matches("\\d{4}-\\d{2}-\\d{2}"));
        
        // Verify date range is correct - future range is current to 56 days ahead
        // Parse actual dates
        LocalDate actualFromDate = LocalDate.parse(fromDate);
        LocalDate actualToDate = LocalDate.parse(toDate);
        
        // Verify the date range is 56 days
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(actualFromDate, actualToDate);
        assertEquals(56, daysBetween, "Future range should be 56 days");
    }

    @Test
    void testInvokeExternalApiWithBothDateRanges() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        assertEquals("pastRange", responses.get(0).getDateIndicator());
        assertEquals("futureRange", responses.get(1).getDateIndicator());
    }

    @Test
    void testInvokeExternalApiSetsCarrierCodeCorrectly() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        wisetechClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), paramsCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        assertEquals("TEST", capturedParams.get(0).getFirst("CarrierCode"));
        assertEquals("TEST", capturedParams.get(1).getFirst("CarrierCode"));
    }

    @Test
    void testProcessRequestRetryOn429() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        Response mock429Response = mock(Response.class);
        lenient().when(mock429Response.getStatus()).thenReturn(429);
        
        WebApplicationException tooManyRequestsException = new WebApplicationException("HTTP 429 Too Many Requests", mock429Response);
        
        lenient().when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(tooManyRequestsException)
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = wisetechClient.invokeExternalApi(portPair);

        // Even though first call retries and succeeds, second date range also gets called
        verify(apiClient, atLeast(2)).get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
    }

    @Test
    void testInvokeExternalApiPreservesRequestPayloadParameters() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setScac("TEST");
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setRequestPayload("{\"collectionOriginUNLocationCode\":\"USNYC\",\"deliveryDestinationUNLocationCode\":\"GBLON\",\"customParam\":\"customValue\"}");
        
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.wisetech.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        wisetechClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.wisetech.api.com"), isNull(), paramsCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        
        // Verify custom parameters are preserved
        assertEquals("customValue", capturedParams.get(0).getFirst("customParam"));
        assertEquals("USNYC", capturedParams.get(0).getFirst("collectionOriginUNLocationCode"));
        assertEquals("GBLON", capturedParams.get(0).getFirst("deliveryDestinationUNLocationCode"));
    }

    // Helper method to create test PortPair
    private PortPair createPortPair() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setScac("TEST");
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setRequestPayload("{\"collectionOriginUNLocationCode\":\"USNYC\",\"deliveryDestinationUNLocationCode\":\"GBLON\"}");
        return portPair;
    }
}
