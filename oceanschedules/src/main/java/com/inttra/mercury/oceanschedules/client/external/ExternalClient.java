package com.inttra.mercury.oceanschedules.client.external;

import com.amazonaws.util.IOUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.oceanschedules.client.ExternalCommonClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.hmm.HmmClient;
import com.inttra.mercury.oceanschedules.client.external.neptune.NeptuneClient;
import com.inttra.mercury.oceanschedules.client.external.swire.SwireClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.dynamodb.RealTimeCache;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.slf4j.MDC;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.CacheControl;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.client.external.neptune.NeptuneClient.NEPTUNE_SCAC;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_DESTINATION_UNLOC_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_ORIGIN_UNLOC_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.MDC_TAG_ID;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.getValueFromMap;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

/**
 * Provides access to external API
 * Assumed to be carrier integration, to get Ocean Schedules
 * T - carrier response type
 */
@Slf4j
public abstract class ExternalClient<T> extends ExternalCommonClient implements ExternalClientInterface {
    public static final String INPUT_SCACS = "scacs";
    public static final String CARRIER_SCAC = "carrierScac";
    public static final String CARRIER_CACHE_CONTROL = "CARRIER-CACHE-CONTROL";
    public static final String SKIP_CACHING = "skip-caching";
    private final ObjectMapper objectMapper = new ObjectMapper();
    protected final ExternalServiceDefinition externalServiceDefinition;
    protected final ElasticSearchClient elasticSearchClient;
    protected final MultivaluedMap<String, Object> defaultHeaders = new MultivaluedHashMap<>();
    protected final MultivaluedMap<String, Object> defaultQueryParams = new MultivaluedHashMap<>();
    protected RealTimeCacheDao realTimeCacheDao;


    public ExternalClient(ExternalServiceDefinition externalServiceDefinition,
                          Client client,
                          ElasticSearchClient elasticSearchClient,
                          RealTimeCacheDao realTimeCacheDao) {
        super(client);
        this.externalServiceDefinition = externalServiceDefinition;
        this.elasticSearchClient = elasticSearchClient;
        this.realTimeCacheDao =realTimeCacheDao;
        setDefaultQueryParams();
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        objectMapper.registerModule(javaTimeModule);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * Get external service defintion
     * @return ExternalServiceDefinition
     */
    public ExternalServiceDefinition getExternalServiceDefinition() {
        return externalServiceDefinition;
    }

    /**
     * Create INTTRA Schedules (port-pairs) from response type T from external API defined in ExternalServiceDefinition
     * - Create a list of requests, one request for each carrier, origin port and destination port
     * - Maps input query parameters to api specific request parameters
     * - Call external APi to get response
     * - If response is not null, map api response T to INTTRA Schedules
     * - If response is null, calls ElasticSearch API for results
     * @param inputQueryParams Resolved user requested search parameters, submitted to OS Search API
     * @return List of INTTRA Schedules (port-pairs)
     */
    @Override
    public List<InttraSchedule> getSchedules(Map<String, Object> inputQueryParams) {
        List<Map<String, Object>> requests = buildRequests(inputQueryParams);
        return processRequests(requests, getResponseType());
    }

    /**
     * User requested search may contain more than one carrier, origin port and destination port
     * The unique combinations of each of the three elements represents a single request to the carrier
     * This method creates the list of individual requests to be submitted to the external api
     * @param inputQueryParams User requested search criteria
     * @return List of requests to be submitted to the external api
     */
    private List<Map<String, Object>> buildRequests(Map<String, Object> inputQueryParams) {
        List<Map<String, Object>> requests = new ArrayList<>();
        String requestedScac = getValueFromMap(SCACS, inputQueryParams);
        Set<String> originPorts = getValueFromMap(ENRICH_ORIGIN_UNLOC_SET, inputQueryParams);
        Set<String> destPorts = getValueFromMap(ENRICH_DESTINATION_UNLOC_SET, inputQueryParams);
        for (String originPort : originPorts) {
            for (String destPort : destPorts) {
                Map<String, Object> copiedUserQueryParams = new HashMap<>(inputQueryParams);
                copiedUserQueryParams.put(SCACS, requestedScac);
                copiedUserQueryParams.put(ORIGIN_PORT, originPort);
                copiedUserQueryParams.put(DESTINATION_PORT, destPort);
                requests.add(copiedUserQueryParams);
            }
        }
        return requests;
    }

    /**
     * Make an External API call to get Carrier Schedules of type T for each request in the requests list
     * If call fails, default to Elastic Search
     * @param requests List of requests based on user input from OS Search API
     * @return List of INTTRA schedules, either provided by carrier or by ES (on failure)
     */
    private List<InttraSchedule> processRequests(List<Map<String, Object>> requests, GenericType<T> responseType) {
        final Map<String, String> contextMap = MDC.getCopyOfContextMap();
        final AtomicLong counter = new AtomicLong();
        final String mdcTagIdValue = MDC.get(MDC_TAG_ID);
        return requests.parallelStream().map(request -> {
            String cacheKey = buildCacheKey(request);
            MDC.setContextMap(contextMap);
            String id = mdcTagIdValue + " - " + counter.incrementAndGet();
            MDC.put(MDC_TAG_ID, id);
            RealTimeCache cache = null;
            try {
                cache = realTimeCacheDao.findCacheByCacheKey(cacheKey);
            } catch (Exception e) {
                log.error("Exception fetching cache", e);
            }
            if (cache != null && cache.getInttraSchedules() != null && StringUtils.isNotBlank(cache.getInttraSchedules())) {
                try {
                    log.info("Cache Hit for key  {} . Cache value {} ", cacheKey, cache.getInttraSchedules());
                    List<InttraSchedule> cachedSchedules = objectMapper.readValue(cache.getInttraSchedules(), new TypeReference<List<InttraSchedule>>() {
                    });
                    MDC.setContextMap(contextMap);
                    MDC.put(MDC_TAG_ID, mdcTagIdValue);
                    return cachedSchedules;
                } catch (JsonProcessingException e) {
                    log.error("ERROR in mapping Cache value to InttraSchedules for cache key {}. Value {} Exception {}", cacheKey, cache.getInttraSchedules(), e);
                }
            }
            List<InttraSchedule> schedules = null;
            if (cache != null && (SharedConstants.LOCKED.equals(cache.getLocked()) || cache.isReadWriteError())) {
                if (cache.isReadWriteError()){
                    log.info("Error reading cache for cacheKey {}", cacheKey);
                }else {
                    log.info("Request locked for params {}", cacheKey);
                }
                schedules = elasticSearchClient.getSchedulesForExternalApiFailure(request);
            } else {
                boolean lockAcquired = acquireLock(cacheKey);
                if (lockAcquired) {
                    Map<String, Object> carrierResponseHeaders = new HashMap<>();
                    T carrierResponse = getCarrierResponse(request, responseType, carrierResponseHeaders);
                    boolean errorResponse = false;
                    if (carrierResponse != null && !(errorResponse = ErrorResponse.class.isAssignableFrom(carrierResponse.getClass()))) {
                        try{
                        schedules = mapCarrierResponseToSchedules(carrierResponse);
                        } catch (Exception e){
                            log.error("Error mapping carrier response to schedules for request {}. Exception {}", request, e.getMessage());
                            schedules = elasticSearchClient.getSchedulesForExternalApiFailure(request);
                        }
                    } else if (errorResponse) {
                        schedules = new ArrayList<>();
                    } else {
                        schedules = elasticSearchClient.getSchedulesForExternalApiFailure(request);
                    }
                    cacheInttraSchedules(schedules, cacheKey, carrierResponseHeaders);
                } else {
                    schedules = elasticSearchClient.getSchedulesForExternalApiFailure(request);
                }
            }
            MDC.setContextMap(contextMap);
            MDC.put(MDC_TAG_ID, mdcTagIdValue);
            return schedules;
        }).flatMap(Collection::stream).collect(Collectors.toList());
    }
    private boolean acquireLock(String cacheKey) {
        try {
            long writeTime = System.currentTimeMillis();
            RealTimeCache cache = new RealTimeCache();
            cache.setWriteDateTime(new Date(writeTime));
            cache.setHashKey(cacheKey);
            cache.setLocked(SharedConstants.LOCKED);
            cache.setExpiresOn(new Date(writeTime + TimeUnit.SECONDS.toMillis(180)));
            return realTimeCacheDao.acquireLock(cache);
        }catch (Exception e) {
            log.error("Error acquiring an lock to the request with exception {}", e.getMessage());
            return false;
        }
    }

    private String buildCacheKey(Map<String, Object> request) {
        MultivaluedMap<String, Object> carrierQueryParams = mapInputQueryParamsToCarrierRequestQueryParams(request);
        MultivaluedMap<String, Object> mergedCarrierQueryParams = combineCarrierAndRequestedParams(carrierQueryParams);
        if(request.containsKey(INPUT_SCACS)){
            String scacs= String.valueOf(request.get(INPUT_SCACS));
            if(StringUtils.isNotEmpty(scacs)){
                mergedCarrierQueryParams.add(CARRIER_SCAC,scacs);
            }
        }
        Map<String, Object> sortedRequestParams = new TreeMap<>(mergedCarrierQueryParams);
        String cacheKey=sortedRequestParams.toString();
        return cacheKey;
    }

    private void cacheInttraSchedules(List<InttraSchedule> schedules, String cacheKey, Map<String, Object> carrierResponseHeaders) {
        if (carrierResponseHeaders.containsKey(SKIP_CACHING)) {
            removeLock(cacheKey);
            log.info("Skipping caching for key {} since skip-caching is set {}", cacheKey, carrierResponseHeaders);
        } else {
            log.info("Start Caching for key {}. CarrierAPI response headers {} ", cacheKey, carrierResponseHeaders);
            long writeTime = System.currentTimeMillis();
            long expiryTime = 0;
            if (externalServiceDefinition.isUseCacheControlHeader()) {
                boolean carrierExpiryFound = false;
                if (carrierResponseHeaders.containsKey(CARRIER_CACHE_CONTROL)) {
                    if (carrierResponseHeaders.get(CARRIER_CACHE_CONTROL) != null) {
                        String cacheControlHeader = carrierResponseHeaders.get(CARRIER_CACHE_CONTROL).toString();
                        CacheControl cacheControl = CacheControl.valueOf(cacheControlHeader);
                        long maxAgeInSeconds = cacheControl.getMaxAge();
                        expiryTime = writeTime + TimeUnit.SECONDS.toMillis(maxAgeInSeconds);
                        carrierExpiryFound = true;
                    }
                }
                if (!carrierExpiryFound) {
                    expiryTime = writeTime + TimeUnit.MINUTES.toMillis(externalServiceDefinition.getCacheExpiryMinutes());
                }
            } else {
                expiryTime = writeTime + TimeUnit.MINUTES.toMillis(externalServiceDefinition.getCacheExpiryMinutes());
            }
            RealTimeCache cache = new RealTimeCache();
            cache.setExpiresOn(new Date(expiryTime));
            cache.setWriteDateTime(new Date(writeTime));
            cache.setHashKey(cacheKey);
            cache.setLocked(SharedConstants.UNLOCKED);
            cache.setCarrierConfigName(externalServiceDefinition.getName());
            try {
                cache.setInttraSchedules(objectMapper.writeValueAsString(schedules));
            } catch (JsonProcessingException e) {
                log.error("Exception creating cache value for request params {}  Exception {} ", cacheKey, e);
            }

            realTimeCacheDao.addCache(cache);
        }
    }
    private void removeLock(String cacheKey) {
        try{
            RealTimeCache cache = new RealTimeCache();
            cache.setHashKey(cacheKey);
            cache.setExpiresOn(new Date(System.currentTimeMillis()));
            cache.setLocked(SharedConstants.UNLOCKED);
            realTimeCacheDao.addCache(cache);
        }catch (Exception e){
            log.error("Exception removing lock for key {} ", cacheKey);
        }
    }
    protected T getCarrierResponse(Map<String, Object> requestQueryParams, GenericType<T> responseType, Map<String, Object> carrierResponseHeaders) {
        MultivaluedMap<String, Object> carrierQueryParams = mapInputQueryParamsToCarrierRequestQueryParams(requestQueryParams);
        MultivaluedMap<String, Object> mergedCarrierQueryParams = combineCarrierAndRequestedParams(carrierQueryParams);
        try {
            if (HttpMethod.GET.equals(externalServiceDefinition.getMethod())) {
                return get(externalServiceDefinition.getUri(), mergedCarrierQueryParams, externalServiceDefinition.getRetry(), getHeaders(), responseType, carrierResponseHeaders);
            } else if (HttpMethod.POST.equals(externalServiceDefinition.getMethod())) {
                return post(externalServiceDefinition.getUri(), mergedCarrierQueryParams, externalServiceDefinition.getRetry(), getHeaders(), responseType, carrierResponseHeaders);

            }
        } catch (CommonClientException e) {
            String cause = (e.getCause() != null) ? e.getCause().getMessage() : "no cause";
            log.error("{}, cause: {}", e.getMessage(), cause);
        }
        return null;
    }

    protected MultivaluedMap<String, Object> combineCarrierAndRequestedParams(MultivaluedMap<String, Object> requestedQueryParams) {
        MultivaluedMap<String, Object> queryParams = new MultivaluedHashMap<>();
        mergeMultivaluedMap(defaultQueryParams, queryParams);
        mergeMultivaluedMap(requestedQueryParams, queryParams);
        return queryParams;
    }

    private void mergeMultivaluedMap(MultivaluedMap<String, Object> source, MultivaluedMap<String, Object> destination) {
        if (source != null && destination != null) {
            for (Map.Entry<String, List<Object>> entry : source.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue().size() > 0) {
                    destination.addAll(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    private void setDefaultQueryParams() {
        copyMapToMultivaluedMap(externalServiceDefinition.getQueryParams(), defaultQueryParams);
    }

    protected MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        copyMapToMultivaluedMap(externalServiceDefinition.getHeaders(), headers);
        return headers;
    }

    private void copyMapToMultivaluedMap(Map<String, ?> source, MultivaluedMap<String, Object> destination ) {
        if (source != null) {
            for (Map.Entry<String, ?> entry : source.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    destination.add(entry.getKey(), entry.getValue());
                }
            }
        }
    }
    @Override
    protected <T,P> T handleRequestAndResponse(final WebTarget webTarget,
                                             final String method,
                                             final int retries,
                                             final MultivaluedMap<String, Object> headers,
                                             MultivaluedMap<String, P> payload,
                                             final GenericType<T> responseType,
                                             final long startTime, Map<String, Object> carrierResponseHeaders) {
        Exception lastException = null;
        for (int i = 0; i < retries; i++) {
            Invocation.Builder request = prepareRequest(webTarget, headers);
            try {
                T response = null;
                Response carrierResponse = null;
                switch (method) {
                    case HttpMethod.GET:
                        carrierResponse = request.get(Response.class);
                        break;
                    case HttpMethod.POST:
                        Object carrierPayload = getCarrierPayload(payload);
                        carrierResponse = request.post(Entity.entity(carrierPayload, APPLICATION_JSON), Response.class);
                        break;
                }

                return processResponse(webTarget, method, responseType, startTime, carrierResponseHeaders, carrierResponse);


            } catch (Exception e) {
                long durationInMillis = System.currentTimeMillis() - startTime;
                log.error("{} request made to {} took {} ms, with error {}"
                        , method
                        , webTarget.getUri().toString()
                        , durationInMillis
                        , e.getMessage() + getResponsePayload(e));
                return null;
            }
        }
        throw new CommonClientException(String.format("Error calling %s after %s retries.", webTarget.getUri().toString(), retries), lastException);
    }

    protected  <T> T processResponse(WebTarget webTarget, String method, GenericType<T> responseType, long startTime, Map<String, Object> carrierResponseHeaders, Response carrierResponse) {
        T response;
        if (carrierResponse.getStatus() == HttpStatus.SC_OK || carrierResponse.getStatus() == HttpStatus.SC_PARTIAL_CONTENT) {
            response = (T) carrierResponse.readEntity(responseType);
        } else if (carrierResponse.getStatus() == HttpStatus.SC_BAD_REQUEST || carrierResponse.getStatus() == HttpStatus.SC_NOT_FOUND){
            String responseMessage= carrierResponse.readEntity(String.class);
            if(StringUtils.isNotBlank(responseMessage)){
                responseMessage = responseMessage.replace("\r\n","").replace("\n","");
            }
            log.error("{} request made to {} took {} ms, with status {} and  response of {}", method, webTarget.getUri().toString(), (System.currentTimeMillis() - startTime), carrierResponse.getStatus(), responseMessage);
            ErrorResponse emptyResponse = new ErrorResponse();
            emptyResponse.setHttpStatus(carrierResponse.getStatus());
            emptyResponse.setMessage(responseMessage);
            return (T) emptyResponse;
        }else {
            throw new WebApplicationException(carrierResponse);
        }
        MultivaluedMap<String, Object> responseHeaders = carrierResponse.getHeaders();
        carrierResponseHeaders.putAll(responseHeaders);
        carrierResponseHeaders.put(CARRIER_CACHE_CONTROL, carrierResponse.getHeaderString(HttpHeaders.CACHE_CONTROL));
        long durationInMillis = System.currentTimeMillis() - startTime;
        log.info("{} request made to {} took {} ms, with response of {}", method, webTarget.getUri().toString(), durationInMillis, response.toString().replace("\r\n","").replace("\n",""));
        return response;
    }

    private <P> Object getCarrierPayload(MultivaluedMap<String, P> payload) {
        if (payload.get(SwireClient.SWIRE_SCAC+SwireClient.PAYLOAD) != null) {
            return payload.getFirst(SwireClient.SWIRE_SCAC+SwireClient.PAYLOAD);
        } else if (payload.get(HmmClient.HMM_SCAC+HmmClient.PAYLOAD) != null) {
            return payload.getFirst(HmmClient.HMM_SCAC+HmmClient.PAYLOAD);
        } else if (payload.get(NEPTUNE_SCAC+ NeptuneClient.PAYLOAD) != null) {
            return payload.getFirst(NEPTUNE_SCAC+NeptuneClient.PAYLOAD);
        }
        // Other future POST Carrier requests with custom payload comes here.
        return payload;
    }


    protected String getResponsePayload(Exception webAppError) {
        String payloadMessage = "";
        if (webAppError instanceof WebApplicationException) {
            Response response = ((WebApplicationException) webAppError).getResponse();
            if (response != null && response.getEntity() != null) {
                if (response.getEntity() instanceof InputStream) {
                    try {
                        payloadMessage = " and response " + IOUtils.toString((InputStream) response.getEntity());
                    } catch (IOException e) {
                        log.warn("Could not read response.getEntity() as an InputStream: {}", response.getEntity());
                    }
                } else {
                    payloadMessage = " and response " + response.readEntity(String.class);
                }
            }
        }
        return payloadMessage;
    }

    /**
     * Map query parameters received by INTTRA's OS API into
     * Carrier specific request query parameters
     * @param inputQueryParam - Request parameters received by INTTRA's OS API
     * @return Request parameters to be sent to Carrier API
     */
    protected abstract MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam);

    /**
     * Maps carrier API response of type T to Schedule object
     * @param carrierResponse List of port-pair responses for a request
     * @return List of Schedule objects to be returned to user
     */
    protected abstract List<InttraSchedule> mapCarrierResponseToSchedules(T carrierResponse);

    /**
     * Get GenericType T specific to this carrier API response
     */
    protected abstract GenericType<T> getResponseType();
}
