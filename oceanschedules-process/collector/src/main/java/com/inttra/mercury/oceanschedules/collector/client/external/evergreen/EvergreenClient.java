package com.inttra.mercury.oceanschedules.collector.client.external.evergreen;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.collector.client.throttling.TokenBucket;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.exceptions.ExternalAPIException;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import com.inttra.mercury.oceanschedules.process.common.model.external.evergreen.EvergreenAccessToken;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Singleton
@Slf4j
public class EvergreenClient extends ExternalClient {

    private final PortPairDao portPairDao;
    private final TokenBucket tokenBucket;
    private final EvergreenAuthClient evergreenAuthClient;
    private static final String AUTHORIZATION = "Authorization";

    public static final String SERVICE_CONFIG_NAME = "evergreen";
    public static final String PAST_RANGE = "pastRange";
    public static final String FUTURE_RANGE = "futureRange";
    public static final List<String[]> EVERGREEN_DATE_TYPE_VALUES = List.of(new String[]{"56", PAST_RANGE}, new String[]{"56", FUTURE_RANGE});
    private static final DateTimeFormatter EVERGREEN_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final String DEPARTURESTARTDATE = "departureStartDate";
    public static final String DEPARTUREENDDATE = "departureEndDate";

    protected final GenericType<String> RESPONSE_TYPE = new GenericType<>() {
    };

    @Inject
    public EvergreenClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition, APIClient client, PortPairDao portPairDao, EvergreenAuthClient evergreenAuthClient) {
        super(externalServiceDefinition, client);
        this.portPairDao = portPairDao;
        TokenBucket tokenBucket = new TokenBucket(externalServiceDefinition.getThrottlingConfig());
        this.tokenBucket = tokenBucket;
        this.evergreenAuthClient = evergreenAuthClient;
    }

    protected MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        EvergreenAccessToken token = evergreenAuthClient.getToken();
        headers.add(AUTHORIZATION, "Bearer " + token.getAccessToken());
        return headers;
    }

    @Override
    public List<ExternalAPIResponse> invokeExternalApi(PortPair portPair) {
        String requestPayload = portPair.getRequestPayload();
        List<ExternalAPIResponse> carrierAPIResponses = new ArrayList<>();
        Map<String, Object> evergreenRequest = ObjectMapperUtil.fromJsonString(requestPayload, Map.class);
        MultivaluedMap<String, Object> evergreenRequestMap = new MultivaluedHashMap<>(evergreenRequest);
        String status = "SUCCESS";

        String errorMessage = "";
        String responseHttpStatusCode = "200";


        LocalDate currentDate = LocalDate.now(Clock.systemUTC());

        for (String[] dateTypeValue : EVERGREEN_DATE_TYPE_VALUES) {
            try {
                String departureStartDate =null;
                String departureEndDate =null;
                if(dateTypeValue[1].equals(PAST_RANGE)) {
                    departureStartDate = currentDate.minusDays(Long.parseLong(dateTypeValue[0])).format(EVERGREEN_REQUEST_DATE_FORMATTER);
                    departureEndDate = currentDate.format(EVERGREEN_REQUEST_DATE_FORMATTER);
                } else if(dateTypeValue[1].equals(FUTURE_RANGE)) {
                    departureStartDate = currentDate.format(EVERGREEN_REQUEST_DATE_FORMATTER);
                    departureEndDate = currentDate.plusDays(Long.parseLong(dateTypeValue[0])).format(EVERGREEN_REQUEST_DATE_FORMATTER);
                }
                evergreenRequestMap.putSingle(DEPARTURESTARTDATE,departureStartDate);
                evergreenRequestMap.putSingle(DEPARTUREENDDATE,departureEndDate);
                String carrierPayload = ObjectMapperUtil.toJsonString(evergreenRequestMap);
                log.info("Carrier Payload {} ", carrierPayload);
                ExternalAPIResponse externalAPIResponse = processRequest(0, evergreenRequestMap, portPair.getScac(), portPair.getId(), dateTypeValue[1], portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());
                if (externalAPIResponse != null) {
                    carrierAPIResponses.add(externalAPIResponse);
                }
                errorMessage += " Carrier call for Date " + evergreenRequestMap.get(DEPARTURESTARTDATE) + "-" + evergreenRequestMap.get(DEPARTUREENDDATE) + " is SUCCESS.";

            } catch (Exception e) {
                status = "ERROR";
                errorMessage += " Carrier call for Date "  + evergreenRequestMap.get(DEPARTURESTARTDATE) + "-" + evergreenRequestMap.get(DEPARTUREENDDATE) + " failed with error " + e.getMessage() + ".";
                log.error("Port Pair processing failed for id {} , date {}, Exception {}", portPair.getId(), evergreenRequestMap.get(DEPARTURESTARTDATE) + "-" + evergreenRequestMap.get(DEPARTUREENDDATE), e.getMessage());
                if (e instanceof ExternalAPIException) {
                    ExternalAPIException eae = (ExternalAPIException) e;
                    responseHttpStatusCode = String.valueOf(eae.getHttpStatusCode());
                }
            }
        }
        if ("SUCCESS".equals(status)) {
            errorMessage = null;
        }
        portPairDao.updatePortPair(portPair, status, errorMessage, responseHttpStatusCode);
        return carrierAPIResponses;
    }

    @Override
    protected ExternalAPIResponse processRequest(int retryCount, MultivaluedMap<String, Object> evergreenRequestParameters, String scac, int portPairId, String dateTypeIndicator, String originUnloc, String destinationUnloc) {
        try {

            if (retryCount <= externalServiceDefinition.getRetry()) {
                tokenBucket.acquireLock();
                log.info("Sending request to carrier uri {} with parameters {} ", externalServiceDefinition.getUri(), evergreenRequestParameters);
                String response = externalRequest.apply(
                                externalServiceDefinition.getUri(),
                                getHeaders(),
                                evergreenRequestParameters,
                                null,
                                RESPONSE_TYPE)
                        .orElse(null);


                ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse(scac, response, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
                return externalAPIResponse;

            } else {
                log.error("Retry exhausted for PortPair {} ", evergreenRequestParameters);
                throw new ExternalAPIException("Retry exhausted for PortPair");

            }

        } catch (Exception e) {
            if (e.getMessage().contains("HTTP 429 Too Many Requests")) {
                log.warn("HTTP 429 Too Many Requests Too many reqeusts. Thread {} origin {}  destination {} datetype {} ", Thread.currentThread().getName(), evergreenRequestParameters.get("placeOfReceipt"), evergreenRequestParameters.get("placeOfDelivery"), evergreenRequestParameters.get("startDateType"));
                return processRequest((retryCount + 1), evergreenRequestParameters, scac, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
            } else {
                int httpStatusCode = 200;
                if (e instanceof WebApplicationException) {
                    WebApplicationException wae = (WebApplicationException) e;
                    httpStatusCode = wae.getResponse().getStatus();
                }
                log.error("Failed to retrieve get schedules from Evergreen  API for request {} due to {} ", evergreenRequestParameters, e.getMessage());
                throw new ExternalAPIException("Exception in calling Carrier API. " + e.getMessage(), e, httpStatusCode);
            }

        }
    }

    @Override
    public List<String> getScacCodes() {
        return externalServiceDefinition.getScacs();
    }

}
