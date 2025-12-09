package com.inttra.mercury.oceanschedules.collector.client.external.cma;

import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.exceptions.ExternalAPIException;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairReadOnlyDao;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CmaClientTest {

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    @Mock
    private APIClient apiClient;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private PortPairReadOnlyDao portPairReadOnlyDao;

    @Mock
    private Response response;

    private CmaClient cmaClient;

    @BeforeEach
    void setUp() {
        // Setup external service definition with lenient stubbing
        lenient().when(externalServiceDefinition.getScacs()).thenReturn(Arrays.asList("CMDU", "ANNU", "CHNL", "APLU"));
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.api.com");
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getMethod()).thenReturn("POST");
        lenient().when(externalServiceDefinition.getName()).thenReturn("cma");
        lenient().when(externalServiceDefinition.getHeaders()).thenReturn(new java.util.HashMap<>());

        cmaClient = new CmaClient(externalServiceDefinition, apiClient, portPairDao, portPairReadOnlyDao);
        
        // Initialize TokenBucket with config to prevent NullPointerException
        com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig throttlingConfig = 
            com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();
        cmaClient.initializeTokenBucket(throttlingConfig);
    }

    @Test
    void testGetScacCodes() {
        // Act
        List<String> scacCodes = cmaClient.getScacCodes();

        // Assert
        assertNotNull(scacCodes);
        assertEquals(4, scacCodes.size());
        assertTrue(scacCodes.contains("CMDU"));
        assertTrue(scacCodes.contains("ANNU"));
        assertTrue(scacCodes.contains("CHNL"));
        assertTrue(scacCodes.contains("APLU"));
        verify(externalServiceDefinition).getScacs();
    }

    @Test
    void testInvokeExternalApiSuccess() {
        // Arrange
        PortPair portPair = createPortPair(1, "CMDU", "USNYC", "GBLON");
        String mockResponse = "{\"schedules\": [{\"voyage\": \"V001\"}]}";

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        // Act
        List<ExternalAPIResponse> responses = cmaClient.invokeExternalApi(portPair);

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
        PortPair portPair = createPortPair(1, "CMDU", "USNYC", "GBLON");

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ExternalAPIResponse> responses = cmaClient.invokeExternalApi(portPair);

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
        PortPair portPair = createPortPair(1, "CMDU", "USNYC", "GBLON");
        String mockResponse = "{\"schedules\": [{\"voyage\": \"V001\"}]}";

        // First call succeeds, second call fails
        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse))
                .thenThrow(new WebApplicationException("API Error", 500));

        // Act
        List<ExternalAPIResponse> responses = cmaClient.invokeExternalApi(portPair);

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
        PortPair portPair = createPortPair(1, "CMDU", "USNYC", "GBLON");
        
        when(response.getStatus()).thenReturn(503);
        WebApplicationException webAppException = new WebApplicationException("Service Unavailable", response);

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(webAppException);

        // Act
        List<ExternalAPIResponse> responses = cmaClient.invokeExternalApi(portPair);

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
        PortPair portPair = createPortPair(1, "CMDU", "USNYC", "GBLON");

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Connection timeout"));

        // Act
        List<ExternalAPIResponse> responses = cmaClient.invokeExternalApi(portPair);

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
    void testInvokeExternalApiMapsScacToShippingCompany() {
        // Arrange
        String mockResponse = "{\"schedules\": []}";
        
        // Test each SCAC mapping
        String[][] scacMappings = {
            {"CMDU", "0001"},
            {"ANNU", "0002"},
            {"CHNL", "0011"},
            {"APLU", "0015"}
        };

        for (String[] mapping : scacMappings) {
            reset(apiClient, portPairDao);
            
            PortPair portPair = createPortPair(1, mapping[0], "USNYC", "GBLON");
            
            when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                    .thenReturn(Optional.of(mockResponse));

            // Act
            cmaClient.invokeExternalApi(portPair);

            // Assert - Verify the shippingCompany was set correctly
            ArgumentCaptor<MultivaluedMap> requestCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
            verify(apiClient, atLeastOnce()).post(anyString(), isNull(), requestCaptor.capture(), isNull(), any(GenericType.class));
            
            MultivaluedMap<String, Object> capturedRequest = requestCaptor.getValue();
            assertEquals(mapping[1], capturedRequest.getFirst("shippingCompany"));
        }
    }

    @Test
    void testInvokeExternalApiSetsSearchRangeTo35() {
        // Arrange
        PortPair portPair = createPortPair(1, "CMDU", "USNYC", "GBLON");
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.post(anyString(), any(MultivaluedMap.class), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        // Act
        cmaClient.invokeExternalApi(portPair);

        // Assert
        ArgumentCaptor<MultivaluedMap> requestCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        verify(apiClient, atLeastOnce()).post(anyString(), isNull(), requestCaptor.capture(), isNull(), any(GenericType.class));
        
        MultivaluedMap<String, Object> capturedRequest = requestCaptor.getValue();
        assertEquals("35", capturedRequest.getFirst("searchRange"));
    }

    @Test
    void testInvokeExternalApiSetsDepartureDateCorrectly() {
        // Arrange
        PortPair portPair = createPortPair(1, "CMDU", "USNYC", "GBLON");
        String mockResponse = "{\"schedules\": []}";

        // Capture departure dates at the time of invocation
        List<String> capturedDates = new ArrayList<>();
        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenAnswer(invocation -> {
                    MultivaluedMap<String, Object> params = invocation.getArgument(2);
                    capturedDates.add((String) params.getFirst("departureDate"));
                    return Optional.of(mockResponse);
                });

        // Act
        cmaClient.invokeExternalApi(portPair);

        // Assert
        assertEquals(2, capturedDates.size());
        assertNotNull(capturedDates.get(0));
        assertNotNull(capturedDates.get(1));
        
        // Verify the dates are different (pastDate vs currentDate)
        assertNotEquals(capturedDates.get(0), capturedDates.get(1));
    }

    @Test
    void testInvokeExternalApiCreatesCorrectExternalAPIResponse() {
        // Arrange
        PortPair portPair = createPortPair(123, "CMDU", "USNYC", "GBLON");
        String mockResponse = "{\"schedules\": [{\"voyage\": \"V001\"}]}";

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        // Act
        List<ExternalAPIResponse> responses = cmaClient.invokeExternalApi(portPair);

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        
        // Verify first response (pastDate)
        ExternalAPIResponse response1 = responses.get(0);
        assertEquals("CMDU", response1.getScac());
        assertEquals(mockResponse, response1.getCarrierAPIResponse());
        assertEquals(123, response1.getPortPairId());
        assertEquals("pastDate", response1.getDateIndicator());
        assertEquals("USNYC", response1.getOriginUnLoc());
        assertEquals("GBLON", response1.getDestinationUnLoc());
        
        // Verify second response (currentDate)
        ExternalAPIResponse response2 = responses.get(1);
        assertEquals("CMDU", response2.getScac());
        assertEquals(mockResponse, response2.getCarrierAPIResponse());
        assertEquals(123, response2.getPortPairId());
        assertEquals("currentDate", response2.getDateIndicator());
        assertEquals("USNYC", response2.getOriginUnLoc());
        assertEquals("GBLON", response2.getDestinationUnLoc());
    }

    @Test
    void testInvokeExternalApiWithRuntimeException() {
        // Arrange
        PortPair portPair = createPortPair(1, "CMDU", "USNYC", "GBLON");

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        // Act
        List<ExternalAPIResponse> responses = cmaClient.invokeExternalApi(portPair);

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
        PortPair portPair = createPortPair(1, "CMDU", "USNYC", "GBLON");
        
        when(response.getStatus()).thenReturn(404);
        WebApplicationException webAppException = new WebApplicationException("Not found", response);

        when(apiClient.post(anyString(), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(webAppException);

        // Act
        List<ExternalAPIResponse> responses = cmaClient.invokeExternalApi(portPair);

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
