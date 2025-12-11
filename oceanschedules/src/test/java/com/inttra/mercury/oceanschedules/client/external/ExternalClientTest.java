package com.inttra.mercury.oceanschedules.client.external;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.dynamodb.RealTimeCache;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ExternalClientTest {

    @Mock
    private Client client;

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    @Mock
    private ElasticSearchClient elasticSearchClient;

    @Mock
    private RealTimeCacheDao realTimeCacheDao;

    private TestExternalClient externalClient;

    @BeforeEach
    public void setUp() {
        lenient().when(externalServiceDefinition.getMethod()).thenReturn(HttpMethod.GET);
        lenient().when(externalServiceDefinition.getUri()).thenReturn("http://test.example.com/api");
        lenient().when(externalServiceDefinition.getRetry()).thenReturn(3);
        lenient().when(externalServiceDefinition.getCacheExpiryMinutes()).thenReturn(30);
        lenient().when(externalServiceDefinition.isUseCacheControlHeader()).thenReturn(false);
        lenient().when(externalServiceDefinition.getName()).thenReturn("TestCarrier");
        lenient().when(externalServiceDefinition.getHeaders()).thenReturn(new HashMap<>());
        lenient().when(externalServiceDefinition.getQueryParams()).thenReturn(new HashMap<>());

        externalClient = new TestExternalClient(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
    }

    @Test
    public void testGetExternalServiceDefinition() {
        ExternalServiceDefinition result = externalClient.getExternalServiceDefinition();
        assertNotNull(result);
        assertEquals(externalServiceDefinition, result);
    }

    @Test
    public void testCombineCarrierAndRequestedParams_WithValidParams() {
        MultivaluedMap<String, Object> requestedParams = new MultivaluedHashMap<>();
        requestedParams.add("param1", "value1");
        requestedParams.add("param2", "value2");

        MultivaluedMap<String, Object> result = externalClient.combineCarrierAndRequestedParams(requestedParams);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("value1", result.getFirst("param1"));
        assertEquals("value2", result.getFirst("param2"));
    }

    @Test
    public void testCombineCarrierAndRequestedParams_WithEmptyParams() {
        MultivaluedMap<String, Object> requestedParams = new MultivaluedHashMap<>();

        MultivaluedMap<String, Object> result = externalClient.combineCarrierAndRequestedParams(requestedParams);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testGetHeaders_WithValidHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer token");
        headers.put("Content-Type", "application/json");
        
        when(externalServiceDefinition.getHeaders()).thenReturn(headers);

        MultivaluedMap<String, Object> result = externalClient.getHeaders();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Bearer token", result.getFirst("Authorization"));
        assertEquals("application/json", result.getFirst("Content-Type"));
    }

    @Test
    public void testGetHeaders_WithNullHeaders() {
        when(externalServiceDefinition.getHeaders()).thenReturn(null);

        MultivaluedMap<String, Object> result = externalClient.getHeaders();

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testGetHeaders_WithEmptyHeaders() {
        when(externalServiceDefinition.getHeaders()).thenReturn(new HashMap<>());

        MultivaluedMap<String, Object> result = externalClient.getHeaders();

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testGetHeaders_WithNullValues() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Header1", null);
        
        when(externalServiceDefinition.getHeaders()).thenReturn(headers);

        MultivaluedMap<String, Object> result = externalClient.getHeaders();

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testGetHeaders_WithNullKeys() {
        Map<String, String> headers = new HashMap<>();
        headers.put(null, "value");
        
        when(externalServiceDefinition.getHeaders()).thenReturn(headers);

        MultivaluedMap<String, Object> result = externalClient.getHeaders();

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testGetSchedules_Success() {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        setupSuccessfulCarrierResponse();
        when(realTimeCacheDao.acquireLock(any(RealTimeCache.class))).thenReturn(true);

        // Act
        List<InttraSchedule> result = externalClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(realTimeCacheDao).addCache(any(RealTimeCache.class));
    }

    @Test
    public void testGetSchedules_CacheHit() throws JsonProcessingException {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        RealTimeCache cache = createCacheWithSchedules();
        when(realTimeCacheDao.findCacheByCacheKey(anyString())).thenReturn(cache);

        // Act
        List<InttraSchedule> result = externalClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(realTimeCacheDao, never()).addCache(any(RealTimeCache.class));
        verify(client, never()).target(anyString());
    }

    @Test
    public void testGetSchedules_CacheLocked_FallbackToElasticSearch() {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        RealTimeCache cache = new RealTimeCache();
        cache.setLocked(LOCKED);
        when(realTimeCacheDao.findCacheByCacheKey(anyString())).thenReturn(cache);
        when(elasticSearchClient.getSchedulesForExternalApiFailure(any())).thenReturn(createMockSchedules());

        // Act
        List<InttraSchedule> result = externalClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(elasticSearchClient).getSchedulesForExternalApiFailure(any());
    }

    @Test
    public void testGetSchedules_CacheReadWriteError_FallbackToElasticSearch() {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        RealTimeCache cache = new RealTimeCache();
        cache.setReadWriteError(true);
        when(realTimeCacheDao.findCacheByCacheKey(anyString())).thenReturn(cache);
        when(elasticSearchClient.getSchedulesForExternalApiFailure(any())).thenReturn(createMockSchedules());

        // Act
        List<InttraSchedule> result = externalClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(elasticSearchClient).getSchedulesForExternalApiFailure(any());
    }

    @Test
    public void testGetSchedules_LockAcquisitionFails_FallbackToElasticSearch() {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        when(realTimeCacheDao.findCacheByCacheKey(anyString())).thenReturn(null);
        when(realTimeCacheDao.acquireLock(any(RealTimeCache.class))).thenReturn(false);
        when(elasticSearchClient.getSchedulesForExternalApiFailure(any())).thenReturn(createMockSchedules());

        // Act
        List<InttraSchedule> result = externalClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(elasticSearchClient).getSchedulesForExternalApiFailure(any());
    }

    @Test
    public void testGetSchedules_MultiplePortPairs() {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        inputQueryParams.put(ENRICH_ORIGIN_UNLOC_SET, Sets.newHashSet("USNYC", "USLAX"));
        inputQueryParams.put(ENRICH_DESTINATION_UNLOC_SET, Sets.newHashSet("CNSHA", "CNNGB"));
        setupSuccessfulCarrierResponse();
        when(realTimeCacheDao.acquireLock(any(RealTimeCache.class))).thenReturn(true);

        // Act
        List<InttraSchedule> result = externalClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(4, result.size()); // 2 origins x 2 destinations = 4 requests
    }

    @Test
    public void testProcessResponse_OK() {
        // Arrange
        WebTarget webTarget = mock(WebTarget.class);
        Response response = mock(Response.class);
        when(response.getStatus()).thenReturn(200);
        TestResponse testResponse = new TestResponse();
        testResponse.setVesselName("Test Vessel");
        when(response.readEntity(any(GenericType.class))).thenReturn(testResponse);
        when(response.getHeaders()).thenReturn(new MultivaluedHashMap<>());
        when(response.getHeaderString(HttpHeaders.CACHE_CONTROL)).thenReturn(null);
        when(webTarget.getUri()).thenReturn(java.net.URI.create("http://test.example.com/api"));

        // Act
        Map<String, Object> carrierResponseHeaders = new HashMap<>();
        TestResponse result = externalClient.processResponse(
                webTarget,
                HttpMethod.GET,
                new GenericType<TestResponse>() {},
                System.currentTimeMillis(),
                carrierResponseHeaders,
                response
        );

        // Assert
        assertNotNull(result);
        assertEquals("Test Vessel", result.getVesselName());
    }

    @Test
    public void testProcessResponse_BadRequest() {
        // Arrange
        WebTarget webTarget = mock(WebTarget.class);
        Response response = mock(Response.class);
        when(response.getStatus()).thenReturn(400);
        when(response.readEntity(String.class)).thenReturn("Bad request");
        when(webTarget.getUri()).thenReturn(java.net.URI.create("http://test.example.com/api"));

        // Act
        Map<String, Object> carrierResponseHeaders = new HashMap<>();
        Object result = externalClient.processResponse(
                webTarget,
                HttpMethod.GET,
                new GenericType<ErrorResponse>() {},
                System.currentTimeMillis(),
                carrierResponseHeaders,
                response
        );

        // Assert
        assertNotNull(result);
        assertTrue(result instanceof ErrorResponse);
        ErrorResponse errorResponse = (ErrorResponse) result;
        assertEquals(400, errorResponse.getHttpStatus());
    }

    @Test
    public void testProcessResponse_NotFound() {
        // Arrange
        WebTarget webTarget = mock(WebTarget.class);
        Response response = mock(Response.class);
        when(response.getStatus()).thenReturn(404);
        when(response.readEntity(String.class)).thenReturn("Not found");
        when(webTarget.getUri()).thenReturn(java.net.URI.create("http://test.example.com/api"));

        // Act
        Map<String, Object> carrierResponseHeaders = new HashMap<>();
        Object result = externalClient.processResponse(
                webTarget,
                HttpMethod.GET,
                new GenericType<ErrorResponse>() {},
                System.currentTimeMillis(),
                carrierResponseHeaders,
                response
        );

        // Assert
        assertNotNull(result);
        assertTrue(result instanceof ErrorResponse);
        ErrorResponse errorResponse = (ErrorResponse) result;
        assertEquals(404, errorResponse.getHttpStatus());
    }

    @Test
    public void testProcessResponse_OtherStatus_ThrowsException() {
        // Arrange
        WebTarget webTarget = mock(WebTarget.class);
        Response response = mock(Response.class);
        Response.StatusType statusType = mock(Response.StatusType.class);
        when(response.getStatus()).thenReturn(500);
        lenient().when(response.getStatusInfo()).thenReturn(statusType);
        lenient().when(statusType.getStatusCode()).thenReturn(500);
        lenient().when(webTarget.getUri()).thenReturn(java.net.URI.create("http://test.example.com/api"));

        // Act & Assert
        Map<String, Object> carrierResponseHeaders = new HashMap<>();
        assertThrows(WebApplicationException.class, () ->
                externalClient.processResponse(
                        webTarget,
                        HttpMethod.GET,
                        new GenericType<TestResponse>() {},
                        System.currentTimeMillis(),
                        carrierResponseHeaders,
                        response
                )
        );
    }

    // Helper methods
    private Map<String, Object> createInputQueryParams() {
        Map<String, Object> params = new HashMap<>();
        params.put(SCACS, "MAEU");
        params.put(ENRICH_SCAC_CODE_SET, Sets.newHashSet("MAEU"));
        params.put(ENRICH_ORIGIN_UNLOC_SET, Sets.newHashSet("USNYC"));
        params.put(ENRICH_DESTINATION_UNLOC_SET, Sets.newHashSet("CNSHA"));
        params.put(SEARCH_DATE, "2025-01-01");
        params.put(SEARCH_DATE_TYPE, "ByDepartureDate");
        params.put(WEEKS_OUT, 4);
        return params;
    }

    private void setupSuccessfulCarrierResponse() {
        WebTarget webTarget = mock(WebTarget.class);
        Invocation.Builder builder = mock(Invocation.Builder.class);
        Response response = mock(Response.class);

        when(realTimeCacheDao.findCacheByCacheKey(anyString())).thenReturn(null);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.headers(any(MultivaluedMap.class))).thenReturn(builder);
        when(builder.accept(any(String[].class))).thenReturn(builder);
        when(builder.get(Response.class)).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(any(GenericType.class))).thenReturn(new TestResponse());
        when(response.getHeaders()).thenReturn(new MultivaluedHashMap<>());
        when(response.getHeaderString(HttpHeaders.CACHE_CONTROL)).thenReturn(null);
        when(webTarget.getUri()).thenReturn(java.net.URI.create("http://test.example.com/api"));
    }

    private RealTimeCache createCacheWithSchedules() throws JsonProcessingException {
        RealTimeCache cache = new RealTimeCache();
        cache.setHashKey("test-key");
        cache.setLocked(UNLOCKED);
        cache.setInttraSchedules("[{\"scac\":\"MAEU\",\"carrierName\":\"Maersk Line\",\"vesselName\":\"MAERSK ESSEX\",\"originUnloc\":\"USNYC\",\"destinationUnloc\":\"CNSHA\"}]");
        cache.setExpiresOn(new Date(System.currentTimeMillis() + 3600000));
        return cache;
    }

    private List<InttraSchedule> createMockSchedules() {
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac("MAEU");
        schedule.setCarrierName("Maersk Line");
        schedule.setVesselName("MAERSK ESSEX");
        schedule.setOriginUnloc("USNYC");
        schedule.setDestinationUnloc("CNSHA");
        schedule.setOriginDepartureDate(LocalDateTime.of(2025, 1, 15, 10, 0));
        schedule.setDestinationArrivalDate(LocalDateTime.of(2025, 2, 5, 14, 30));
        return Collections.singletonList(schedule);
    }

    /**
     * Concrete implementation of ExternalClient for testing
     */
    private static class TestExternalClient extends ExternalClient<TestResponse> {

        public TestExternalClient(ExternalServiceDefinition externalServiceDefinition,
                                  Client client,
                                  ElasticSearchClient elasticSearchClient,
                                  RealTimeCacheDao realTimeCacheDao) {
            super(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
        }

        @Override
        protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
            MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
            if (inputQueryParam.containsKey(SharedConstants.ORIGIN_PORT)) {
                params.add("origin", inputQueryParam.get(SharedConstants.ORIGIN_PORT));
            }
            if (inputQueryParam.containsKey(SharedConstants.DESTINATION_PORT)) {
                params.add("destination", inputQueryParam.get(SharedConstants.DESTINATION_PORT));
            }
            return params;
        }

        @Override
        protected List<InttraSchedule> mapCarrierResponseToSchedules(TestResponse carrierResponse) {
            List<InttraSchedule> schedules = new ArrayList<>();
            InttraSchedule schedule = new InttraSchedule();
            schedule.setScac("MSCU");
            if (carrierResponse != null) {
                schedule.setVesselName(carrierResponse.getVesselName());
            }
            schedules.add(schedule);
            return schedules;
        }

        @Override
        protected GenericType<TestResponse> getResponseType() {
            return new GenericType<TestResponse>() {};
        }
    }

    /**
     * Test response class
     */
    private static class TestResponse {
        private String vesselName;

        public String getVesselName() {
            return vesselName;
        }

        public void setVesselName(String vesselName) {
            this.vesselName = vesselName;
        }
    }
}
