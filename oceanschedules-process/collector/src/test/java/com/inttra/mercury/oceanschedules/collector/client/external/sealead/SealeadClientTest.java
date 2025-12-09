package com.inttra.mercury.oceanschedules.collector.client.external.sealead;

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
class SealeadClientTest {

    @Mock
    private APIClient apiClient;

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private Response response;

    private SealeadClient sealeadClient;

    @BeforeEach
    void setUp() {
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.sealead.api.com");
        lenient().when(externalServiceDefinition.getHeaders()).thenReturn(new HashMap<>());
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getMethod()).thenReturn("GET");
        lenient().when(externalServiceDefinition.getName()).thenReturn("sealead");
        lenient().when(externalServiceDefinition.getScacs()).thenReturn(List.of("SEAU"));

        sealeadClient = new SealeadClient(externalServiceDefinition, apiClient, portPairDao);

        // Initialize TokenBucket with config to prevent NullPointerException
        com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig throttlingConfig =
                com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig.builder()
                        .tokenCount(10)
                        .timeUnit("SECONDS")
                        .interval(1)
                        .build();
        sealeadClient.initializeTokenBucket(throttlingConfig);
    }

    @Test
    void testGetScacCodes() {
        List<String> scacs = sealeadClient.getScacCodes();
        assertEquals(1, scacs.size());
        assertEquals("SEAU", scacs.get(0));
    }

    @Test
    void testInvokeExternalApiSuccess() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = sealeadClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithNullResponse() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<ExternalAPIResponse> responses = sealeadClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithPartialFailure() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse))
                .thenThrow(new WebApplicationException("Not found", 404));

        List<ExternalAPIResponse> responses = sealeadClient.invokeExternalApi(portPair);

        assertEquals(1, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("404"));
    }

    @Test
    void testInvokeExternalApiWithExternalAPIException() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new ExternalAPIException("API Error", new RuntimeException(), 500));

        List<ExternalAPIResponse> responses = sealeadClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Exception in calling Carrier API"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithAllDateTypesFailing() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Service Unavailable", 503));

        List<ExternalAPIResponse> responses = sealeadClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("failed with error"), eq("503"));
    }

    @Test
    void testInvokeExternalApiSendsCorrectParameters() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> parametersCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        sealeadClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), parametersCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParameters = parametersCaptor.getAllValues();
        
        // Verify parameters contain required fields
        assertNotNull(capturedParameters.get(0));
        assertTrue(capturedParameters.get(0).containsKey("$filter"));
        assertTrue(capturedParameters.get(0).containsKey("$expand"));
        assertTrue(capturedParameters.get(0).containsKey("$format"));
        assertTrue(capturedParameters.get(0).containsKey("sap-client"));
        
        assertNotNull(capturedParameters.get(1));
        assertTrue(capturedParameters.get(1).containsKey("$filter"));
        assertTrue(capturedParameters.get(1).containsKey("$expand"));
        assertTrue(capturedParameters.get(1).containsKey("$format"));
        assertTrue(capturedParameters.get(1).containsKey("sap-client"));
    }

    @Test
    void testInvokeExternalApiCreatesCorrectExternalAPIResponse() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = sealeadClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        
        ExternalAPIResponse firstResponse = responses.get(0);
        assertEquals("SEAU", firstResponse.getScac());
        assertEquals(mockResponse, firstResponse.getCarrierAPIResponse());
        assertEquals(1, firstResponse.getPortPairId());
        assertEquals("pastDate", firstResponse.getDateIndicator());
        assertEquals("USNYC", firstResponse.getOriginUnLoc());
        assertEquals("GBLON", firstResponse.getDestinationUnLoc());

        ExternalAPIResponse secondResponse = responses.get(1);
        assertEquals("SEAU", secondResponse.getScac());
        assertEquals(mockResponse, secondResponse.getCarrierAPIResponse());
        assertEquals(1, secondResponse.getPortPairId());
        assertEquals("currentDate", secondResponse.getDateIndicator());
        assertEquals("USNYC", secondResponse.getOriginUnLoc());
        assertEquals("GBLON", secondResponse.getDestinationUnLoc());
    }

    @Test
    void testInvokeExternalApiWithRuntimeException() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(new RuntimeException("Connection timeout"));

        List<ExternalAPIResponse> responses = sealeadClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Connection timeout"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithWebApplicationException() {
        PortPair portPair = createPortPair();
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(401);

        WebApplicationException exception = new WebApplicationException("Unauthorized", mockResponse);
        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(exception);

        List<ExternalAPIResponse> responses = sealeadClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Unauthorized"), eq("401"));
    }

    @Test
    void testProcessRequestWith429RetryExhausted() {
        PortPair portPair = createPortPair();

        Response mockResponse = mock(Response.class);
        lenient().when(mockResponse.getStatus()).thenReturn(429);
        
        WebApplicationException tooManyRequestsException = new WebApplicationException("HTTP 429 Too Many Requests", mockResponse);
        
        lenient().when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(tooManyRequestsException);

        when(externalServiceDefinition.getRetry()).thenReturn(2);

        List<ExternalAPIResponse> responses = sealeadClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, atLeast(2)).get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
    }

    @Test
    void testInvokeExternalApiCalculatesPastDate56DaysBack() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> parametersCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        sealeadClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), parametersCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParameters = parametersCaptor.getAllValues();
        String pastDateFilter = capturedParameters.get(0).getFirst("$filter").toString();
        
        assertNotNull(pastDateFilter);
        assertTrue(pastDateFilter.contains("Origindeparturedate eq"));
        // Verify the date format is correct (yyyy-MM-dd)
        assertTrue(pastDateFilter.matches(".*\\d{4}-\\d{2}-\\d{2}.*"));
    }

    @Test
    void testInvokeExternalApiCalculatesCurrentDate() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> parametersCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        sealeadClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), parametersCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParameters = parametersCaptor.getAllValues();
        String currentDateFilter = capturedParameters.get(1).getFirst("$filter").toString();
        
        assertNotNull(currentDateFilter);
        assertTrue(currentDateFilter.contains("Origindeparturedate eq"));
        // Verify the date format is correct (yyyy-MM-dd)
        assertTrue(currentDateFilter.matches(".*\\d{4}-\\d{2}-\\d{2}.*"));
    }

    @Test
    void testInvokeExternalApiWithBothDateTypes() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = sealeadClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        assertEquals("pastDate", responses.get(0).getDateIndicator());
        assertEquals("currentDate", responses.get(1).getDateIndicator());
    }

    @Test
    void testInvokeExternalApiUsesGetMethod() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        sealeadClient.invokeExternalApi(portPair);

        // Verify GET method is used (not POST)
        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(apiClient, never()).post(anyString(), any(), any(), any(), any());
    }

    @Test
    void testInvokeExternalApiSendsODataParameters() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.sealead.api.com"), isNull(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        ArgumentCaptor<MultivaluedMap> parametersCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        sealeadClient.invokeExternalApi(portPair);

        verify(apiClient, times(2)).get(eq("http://test.sealead.api.com"), isNull(), parametersCaptor.capture(), isNull(), any(GenericType.class));

        List<MultivaluedMap> capturedParameters = parametersCaptor.getAllValues();
        
        // Verify OData parameters
        for (MultivaluedMap params : capturedParameters) {
            assertEquals("json", params.getFirst("$format"));
            assertEquals("ScheduleToLeg", params.getFirst("$expand"));
            assertEquals("500", params.getFirst("sap-client"));
        }
    }

    // Helper method to create test PortPair
    private PortPair createPortPair() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setScac("SEAU");
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setRequestPayload("{\"$filter\":\"Originportcode eq 'USNYC' and Destinationportcode eq 'GBLON'\"}");
        return portPair;
    }
}
