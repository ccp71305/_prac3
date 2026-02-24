package com.inttra.mercury.oceanschedules.collector.client.external.hapaglloyd;

import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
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

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HapagLloydClientTest {

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    @Mock
    private APIClient apiClient;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private Response response;

    private HapagLyodClient hapagLloydClient;

    @BeforeEach
    void setUp() {
        // Setup external service definition with lenient stubbing
        lenient().when(externalServiceDefinition.getScacs()).thenReturn(Arrays.asList("HLCU"));
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.api.com");
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getMethod()).thenReturn("POST");
        lenient().when(externalServiceDefinition.getName()).thenReturn("hapaglloyd");
        lenient().when(externalServiceDefinition.getHeaders()).thenReturn(new java.util.HashMap<>());

        hapagLloydClient = new HapagLyodClient(externalServiceDefinition, apiClient, portPairDao);
        
        // Initialize TokenBucket with config to prevent NullPointerException
        com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig throttlingConfig = 
            com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();
        hapagLloydClient.initializeTokenBucket(throttlingConfig);
    }

    @Test
    void testGetScacCodes() {
        // Act
        List<String> scacCodes = hapagLloydClient.getScacCodes();

        // Assert
        assertNotNull(scacCodes);
        assertEquals(1, scacCodes.size());
        assertTrue(scacCodes.contains("HLCU"));
        verify(externalServiceDefinition).getScacs();
    }

    @Test
    void testInvokeExternalApiSuccess() {
        // Arrange
        PortPair portPair = createPortPair(1, "HLCU", "USNYC", "GBLON");
        String mockResponse = "{\"schedules\": [{\"voyage\": \"V001\"}]}";

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        // Act
        List<ExternalAPIResponse> responses = hapagLloydClient.invokeExternalApi(portPair);

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size()); // Two date type values
        
        // Verify both date types were processed
        assertEquals("pastDate", responses.get(0).getDateIndicator());
        assertEquals("currentDate", responses.get(1).getDateIndicator());
        
        // Verify API was called twice (once for each date type)
        verify(apiClient, times(2)).post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        
        // Verify port pair was updated with SUCCESS status
        ArgumentCaptor<String> statusCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> errorMessageCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> httpStatusCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(portPairDao).updatePortPair(eq(portPair), statusCaptor.capture(), errorMessageCaptor.capture(), httpStatusCaptor.capture());
        
        assertEquals("SUCCESS", statusCaptor.getValue());
        assertNull(errorMessageCaptor.getValue());
        assertEquals("200", httpStatusCaptor.getValue());
    }

    @Test
    void testInvokeExternalApiWithNullResponse() {
        // Arrange
        PortPair portPair = createPortPair(1, "HLCU", "USNYC", "GBLON");

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ExternalAPIResponse> responses = hapagLloydClient.invokeExternalApi(portPair);

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size()); // Two responses with null carrier responses
        
        // Verify responses have null carrier API response
        assertNull(responses.get(0).getCarrierAPIResponse());
        assertNull(responses.get(1).getCarrierAPIResponse());
        
        // Verify port pair was updated with SUCCESS status (no exceptions)
        ArgumentCaptor<String> statusCaptor = ArgumentCaptor.forClass(String.class);
        verify(portPairDao).updatePortPair(eq(portPair), statusCaptor.capture(), isNull(), eq("200"));
        assertEquals("SUCCESS", statusCaptor.getValue());
    }

    @Test
    void testInvokeExternalApiWithPartialFailure() {
        // Arrange
        PortPair portPair = createPortPair(1, "HLCU", "USNYC", "GBLON");
        String mockResponse = "{\"schedules\": [{\"voyage\": \"V001\"}]}";

        // First call succeeds, second call fails
        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse))
                .thenThrow(new WebApplicationException("API Error", 500));

        // Act
        List<ExternalAPIResponse> responses = hapagLloydClient.invokeExternalApi(portPair);

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size()); // Only one successful response
        
        // Verify port pair was updated with ERROR status
        ArgumentCaptor<String> statusCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> errorMessageCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> httpStatusCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(portPairDao).updatePortPair(eq(portPair), statusCaptor.capture(), errorMessageCaptor.capture(), httpStatusCaptor.capture());
        
        assertEquals("ERROR", statusCaptor.getValue());
        assertNotNull(errorMessageCaptor.getValue());
        assertTrue(errorMessageCaptor.getValue().contains("failed with error"));
        assertEquals("500", httpStatusCaptor.getValue());
    }

    @Test
    void testInvokeExternalApiWithExternalAPIException() {
        // Arrange
        PortPair portPair = createPortPair(1, "HLCU", "USNYC", "GBLON");
        
        when(response.getStatus()).thenReturn(503);
        WebApplicationException webAppException = new WebApplicationException("Service Unavailable", response);

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(webAppException);

        // Act
        List<ExternalAPIResponse> responses = hapagLloydClient.invokeExternalApi(portPair);

        // Assert
        assertNotNull(responses);
        assertEquals(0, responses.size());
        
        // Verify port pair was updated with ERROR status and correct HTTP status code
        ArgumentCaptor<String> statusCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> httpStatusCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(portPairDao).updatePortPair(eq(portPair), statusCaptor.capture(), anyString(), httpStatusCaptor.capture());
        
        assertEquals("ERROR", statusCaptor.getValue());
        assertEquals("503", httpStatusCaptor.getValue());
    }

    @Test
    void testInvokeExternalApiWithAllDateTypesFailing() {
        // Arrange
        PortPair portPair = createPortPair(1, "HLCU", "USNYC", "GBLON");

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Connection timeout"));

        // Act
        List<ExternalAPIResponse> responses = hapagLloydClient.invokeExternalApi(portPair);

        // Assert
        assertNotNull(responses);
        assertEquals(0, responses.size());
        
        // Verify API was called twice (once for each date type)
        verify(apiClient, times(2)).post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        
        // Verify port pair was updated with ERROR status
        ArgumentCaptor<String> statusCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> errorMessageCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(portPairDao).updatePortPair(eq(portPair), statusCaptor.capture(), errorMessageCaptor.capture(), eq("200"));
        
        assertEquals("ERROR", statusCaptor.getValue());
        assertNotNull(errorMessageCaptor.getValue());
        assertTrue(errorMessageCaptor.getValue().contains("failed with error"));
    }

    @Test
    void testInvokeExternalApiSetsDepartureDateCorrectly() {
        // Arrange
        PortPair portPair = createPortPair(1, "HLCU", "USNYC", "GBLON");
        String mockResponse = "{\"schedules\": []}";

        // Capture departure dates at the time of invocation
        List<String> capturedStartDates = new ArrayList<>();
        List<String> capturedEndDates = new ArrayList<>();
        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenAnswer(invocation -> {
                    MultivaluedMap<String, Object> params = invocation.getArgument(2);
                    capturedStartDates.add((String) params.getFirst("departureStartDate"));
                    capturedEndDates.add((String) params.getFirst("departureEndDate"));
                    return Optional.of(mockResponse);
                });

        // Act
        hapagLloydClient.invokeExternalApi(portPair);

        // Assert
        assertEquals(2, capturedStartDates.size());
        assertEquals(2, capturedEndDates.size());

        // Compute expected dates dynamically to avoid CI/CD failures
        LocalDate today = LocalDate.now(Clock.systemUTC());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String expectedToday = today.format(formatter);
        String expectedPast56 = today.minusDays(56).format(formatter);
        String expectedFuture56 = today.plusDays(56).format(formatter);

        // pastDate call: startDate = today - 56, endDate = today
        assertEquals(expectedPast56, capturedStartDates.get(0));
        assertEquals(expectedToday, capturedEndDates.get(0));

        // currentDate call: startDate = today, endDate = today + 56
        assertEquals(expectedToday, capturedStartDates.get(1));
        assertEquals(expectedFuture56, capturedEndDates.get(1));

        // pastDate endDate should equal currentDate startDate (both are today)
        assertEquals(capturedEndDates.get(0), capturedStartDates.get(1));
    }

    @Test
    void testInvokeExternalApiCreatesCorrectExternalAPIResponse() {
        // Arrange
        PortPair portPair = createPortPair(123, "HLCU", "USNYC", "GBLON");
        String mockResponse = "{\"schedules\": [{\"voyage\": \"V001\"}]}";

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        // Act
        List<ExternalAPIResponse> responses = hapagLloydClient.invokeExternalApi(portPair);

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        
        // Verify first response (pastDate)
        ExternalAPIResponse response1 = responses.get(0);
        assertEquals("HLCU", response1.getScac());
        assertEquals(mockResponse, response1.getCarrierAPIResponse());
        assertEquals(123, response1.getPortPairId());
        assertEquals("pastDate", response1.getDateIndicator());
        assertEquals("USNYC", response1.getOriginUnLoc());
        assertEquals("GBLON", response1.getDestinationUnLoc());
        
        // Verify second response (currentDate)
        ExternalAPIResponse response2 = responses.get(1);
        assertEquals("HLCU", response2.getScac());
        assertEquals(mockResponse, response2.getCarrierAPIResponse());
        assertEquals(123, response2.getPortPairId());
        assertEquals("currentDate", response2.getDateIndicator());
        assertEquals("USNYC", response2.getOriginUnLoc());
        assertEquals("GBLON", response2.getDestinationUnLoc());
    }

    @Test
    void testInvokeExternalApiWithRuntimeException() {
        // Arrange
        PortPair portPair = createPortPair(1, "HLCU", "USNYC", "GBLON");

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        // Act
        List<ExternalAPIResponse> responses = hapagLloydClient.invokeExternalApi(portPair);

        // Assert
        assertNotNull(responses);
        assertEquals(0, responses.size());
        
        // Verify port pair was updated with ERROR status
        ArgumentCaptor<String> statusCaptor = ArgumentCaptor.forClass(String.class);
        verify(portPairDao).updatePortPair(eq(portPair), statusCaptor.capture(), anyString(), eq("200"));
        assertEquals("ERROR", statusCaptor.getValue());
    }

    @Test
    void testInvokeExternalApiWithWebApplicationException() {
        // Arrange
        PortPair portPair = createPortPair(1, "HLCU", "USNYC", "GBLON");
        
        when(response.getStatus()).thenReturn(404);
        WebApplicationException webAppException = new WebApplicationException("Not found", response);

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(webAppException);

        // Act
        List<ExternalAPIResponse> responses = hapagLloydClient.invokeExternalApi(portPair);

        // Assert
        assertNotNull(responses);
        assertEquals(0, responses.size());
        
        // Verify port pair was updated with ERROR status and correct HTTP status
        ArgumentCaptor<String> httpStatusCaptor = ArgumentCaptor.forClass(String.class);
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), anyString(), httpStatusCaptor.capture());
        assertEquals("404", httpStatusCaptor.getValue());
    }

    private PortPair createPortPair(int id, String scac, String loadPort, String destPort) {
        PortPair portPair = new PortPair();
        portPair.setId(id);
        portPair.setScac(scac);
        portPair.setLoadPortUnCode(loadPort);
        portPair.setDestinationPortUnCode(destPort);
        portPair.setRequestPayload("{\"origin\":\"" + loadPort + "\",\"destination\":\"" + destPort + "\"}");
        return portPair;
    }
}
