package com.inttra.mercury.oceanschedules.collector.client.external.zim;

import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.config.ZimAuthServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.exceptions.ExternalAPIException;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import com.inttra.mercury.oceanschedules.process.common.model.external.zim.ZimToken;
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
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZimClientTest {

    @Mock
    private APIClient apiClient;

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    @Mock
    private ZimAuthServiceDefinition zimAuthServiceDefinition;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private ZimAuthClient zimAuthClient;

    @Mock
    private Response response;

    private ZimClient zimClient;

    @BeforeEach
    void setUp() {
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.zim.api.com");
        lenient().when(externalServiceDefinition.getHeaders()).thenReturn(new HashMap<>());
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getMethod()).thenReturn("GET");
        lenient().when(externalServiceDefinition.getName()).thenReturn("zim");
        lenient().when(externalServiceDefinition.getScacs()).thenReturn(List.of("ZIM"));
        lenient().when(externalServiceDefinition.getZimAuthServiceDefinition()).thenReturn(zimAuthServiceDefinition);
        lenient().when(zimAuthServiceDefinition.getOcpApimSubscriptionKey()).thenReturn("test-subscription-key");

        ZimToken mockToken = new ZimToken();
        mockToken.setAccessToken("test-access-token");
        lenient().when(zimAuthClient.getToken()).thenReturn(mockToken);

        zimClient = new ZimClient(externalServiceDefinition, apiClient, portPairDao, zimAuthClient);

        // Initialize TokenBucket with config to prevent NullPointerException
        com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig throttlingConfig =
                com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig.builder()
                        .tokenCount(10)
                        .timeUnit("SECONDS")
                        .interval(1)
                        .build();
        zimClient.initializeTokenBucket(throttlingConfig);
    }

    private PortPair createPortPair() {
        PortPair portPair = new PortPair();
        portPair.setId(1);
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setScac("ZIM");
        portPair.setRequestPayload("{\"collectionOriginUNLocationCode\":[\"USNYC\"],\"deliveryDestinationUNLocationCode\":[\"GBLON\"],\"CarrierCode\":[\"ZIM\"]}");
        return portPair;
    }

    @Test
    void testGetScacCodes() {
        List<String> scacs = zimClient.getScacCodes();
        assertEquals(1, scacs.size());
        assertEquals("ZIM", scacs.get(0));
    }

    @Test
    void testInvokeExternalApiSuccess() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithNullResponse() {
        PortPair portPair = createPortPair();

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithPartialFailure() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        WebApplicationException connectionException = new WebApplicationException("Connection timeout", Response.Status.REQUEST_TIMEOUT);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(connectionException)
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(1, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Carrier call for Date"), eq("408"));
    }

    @Test
    void testInvokeExternalApiWithConnectionTimeout() {
        PortPair portPair = createPortPair();
        WebApplicationException connectionException = new WebApplicationException("Connection timeout", Response.Status.REQUEST_TIMEOUT);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(connectionException);

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, times(2)).get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Connection timeout"), eq("408"));
    }

    @Test
    void testInvokeExternalApiWith401Error() {
        PortPair portPair = createPortPair();
        WebApplicationException authException = new WebApplicationException("Unauthorized", Response.Status.UNAUTHORIZED);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(authException);

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Unauthorized"), eq("401"));
    }

    @Test
    void testInvokeExternalApiWith404Error() {
        PortPair portPair = createPortPair();
        WebApplicationException notFoundException = new WebApplicationException("Not found", Response.Status.NOT_FOUND);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(notFoundException);

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Not found"), eq("404"));
    }

    @Test
    void testProcessRequestRetryOn429() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        WebApplicationException tooManyRequestsException = new WebApplicationException("HTTP 429 Too Many Requests", Response.Status.TOO_MANY_REQUESTS);

        lenient().when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(tooManyRequestsException)
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        verify(apiClient, atLeast(2)).get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("SUCCESS"), isNull(), eq("200"));
    }

    @Test
    void testProcessRequestWith429RetryExhausted() {
        PortPair portPair = createPortPair();

        WebApplicationException tooManyRequestsException = new WebApplicationException("HTTP 429 Too Many Requests", Response.Status.TOO_MANY_REQUESTS);

        lenient().when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(tooManyRequestsException);

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(apiClient, atLeast(4)).get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class));
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Retry exhausted for PortPair"), eq("429"));
    }

    @Test
    void testInvokeExternalApiWith500Error() {
        PortPair portPair = createPortPair();
        WebApplicationException serverException = new WebApplicationException("Internal Server Error", Response.Status.INTERNAL_SERVER_ERROR);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(serverException);

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Internal Server Error"), eq("500"));
    }

    @Test
    void testInvokeExternalApiWith503Error() {
        PortPair portPair = createPortPair();
        WebApplicationException serviceUnavailableException = new WebApplicationException("Service Unavailable", Response.Status.SERVICE_UNAVAILABLE);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(serviceUnavailableException);

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Service Unavailable"), eq("503"));
    }

    @Test
    void testInvokeExternalApiWithExternalAPIException() {
        PortPair portPair = createPortPair();
        ExternalAPIException externalAPIException = new ExternalAPIException("API Error", new RuntimeException(), 200);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(externalAPIException);

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("API Error"), eq("200"));
    }

    @Test
    void testInvokeExternalApiWithGenericException() {
        PortPair portPair = createPortPair();
        RuntimeException genericException = new RuntimeException("Unexpected error");

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenThrow(genericException);

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(0, responses.size());
        verify(portPairDao).updatePortPair(eq(portPair), eq("ERROR"), contains("Unexpected error"), eq("200"));
    }

    @Test
    void testInvokeExternalApiCalculatesPastRange42DaysBack() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), paramsCaptor.capture(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        zimClient.invokeExternalApi(portPair);

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        assertTrue(capturedParams.size() >= 1);

        MultivaluedMap<String, Object> pastRangeParams = capturedParams.get(0);
        String fromDate = (String) pastRangeParams.getFirst("fromDate");
        String toDate = (String) pastRangeParams.getFirst("toDate");

        LocalDate from = LocalDate.parse(fromDate);
        LocalDate to = LocalDate.parse(toDate);

        long daysBetween = ChronoUnit.DAYS.between(from, to);
        assertEquals(42, daysBetween, "Past range should be 42 days");
    }

    @Test
    void testInvokeExternalApiCalculatesFutureRange42DaysAhead() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), paramsCaptor.capture(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        zimClient.invokeExternalApi(portPair);

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        assertEquals(2, capturedParams.size());

        MultivaluedMap<String, Object> futureRangeParams = capturedParams.get(1);
        String fromDate = (String) futureRangeParams.getFirst("fromDate");
        String toDate = (String) futureRangeParams.getFirst("toDate");

        LocalDate from = LocalDate.parse(fromDate);
        LocalDate to = LocalDate.parse(toDate);

        long daysBetween = ChronoUnit.DAYS.between(from, to);
        assertEquals(42, daysBetween, "Future range should be 42 days");
    }

    @Test
    void testInvokeExternalApiPreservesRequestPayloadParameters() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), paramsCaptor.capture(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        zimClient.invokeExternalApi(portPair);

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        assertTrue(capturedParams.size() >= 1);

        MultivaluedMap<String, Object> params = capturedParams.get(0);
        assertTrue(params.containsKey("collectionOriginUNLocationCode"));
        assertTrue(params.containsKey("deliveryDestinationUNLocationCode"));
        assertTrue(params.containsKey("CarrierCode"));
        assertNotNull(params.get("collectionOriginUNLocationCode"));
        assertNotNull(params.get("deliveryDestinationUNLocationCode"));
        assertNotNull(params.get("CarrierCode"));
    }

    @Test
    void testInvokeExternalApiAddsSortByParameter() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), paramsCaptor.capture(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        zimClient.invokeExternalApi(portPair);

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        assertTrue(capturedParams.size() >= 1);

        MultivaluedMap<String, Object> params = capturedParams.get(0);
        assertTrue(params.containsKey("sortByDepartureOrArrival"));
        assertEquals("Departure", params.getFirst("sortByDepartureOrArrival"));
    }

    @Test
    void testInvokeExternalApiCallsTwice() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        List<ExternalAPIResponse> responses = zimClient.invokeExternalApi(portPair);

        assertEquals(2, responses.size());
        assertEquals("ZIM", responses.get(0).getScac());
        assertEquals("ZIM", responses.get(1).getScac());
        assertEquals("pastRange", responses.get(0).getDateIndicator());
        assertEquals("futureRange", responses.get(1).getDateIndicator());
        assertEquals("USNYC", responses.get(0).getOriginUnLoc());
        assertEquals("GBLON", responses.get(0).getDestinationUnLoc());
    }

    @Test
    void testInvokeExternalApiSetsDateParameters() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        when(apiClient.get(eq("http://test.zim.api.com"), any(), paramsCaptor.capture(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        zimClient.invokeExternalApi(portPair);

        List<MultivaluedMap> capturedParams = paramsCaptor.getAllValues();
        assertEquals(2, capturedParams.size());

        for (MultivaluedMap<String, Object> params : capturedParams) {
            assertTrue(params.containsKey("fromDate"));
            assertTrue(params.containsKey("toDate"));
            assertNotNull(params.getFirst("fromDate"));
            assertNotNull(params.getFirst("toDate"));
        }
    }

    @Test
    void testGetHeadersIncludesAuthorizationAndSubscriptionKey() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        ArgumentCaptor<MultivaluedMap> headersCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);

        when(apiClient.get(eq("http://test.zim.api.com"), headersCaptor.capture(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        zimClient.invokeExternalApi(portPair);

        List<MultivaluedMap> capturedHeaders = headersCaptor.getAllValues();
        assertTrue(capturedHeaders.size() >= 1);

        MultivaluedMap<String, Object> headers = capturedHeaders.get(0);
        assertTrue(headers.containsKey("Ocp-Apim-Subscription-Key"));
        assertTrue(headers.containsKey("Authorization"));
        assertEquals("test-subscription-key", headers.getFirst("Ocp-Apim-Subscription-Key"));
        assertEquals("Bearer test-access-token", headers.getFirst("Authorization"));
    }

    @Test
    void testZimAuthClientGetTokenCalled() {
        PortPair portPair = createPortPair();
        String mockResponse = "{\"schedules\": []}";

        when(apiClient.get(eq("http://test.zim.api.com"), any(), any(MultivaluedMap.class), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(mockResponse));

        zimClient.invokeExternalApi(portPair);

        verify(zimAuthClient, atLeast(1)).getToken();
    }
}
