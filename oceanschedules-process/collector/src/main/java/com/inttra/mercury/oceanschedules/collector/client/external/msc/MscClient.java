package com.inttra.mercury.oceanschedules.collector.client.external.msc;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.collector.client.external.msc.auth.MscAuthClient;
import com.inttra.mercury.oceanschedules.collector.client.external.msc.auth.model.MscToken;
import com.inttra.mercury.oceanschedules.collector.client.throttling.TokenBucket;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.exceptions.ExternalAPIException;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Singleton
@Slf4j
public class MscClient extends ExternalClient {
    public static final String SERVICE_CONFIG_NAME = "msc";
    private static final DateTimeFormatter MSC_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");


    public static final String PAST_RANGE = "pastRange";
    public static final String FUTURE_RANGE = "futureRange";
    public static final List<String[]> MSC_DATE_TYPE_VALUES = List.of(new String[]{"49", PAST_RANGE}, new String[]{"49", FUTURE_RANGE});
    public static final String MSC_REQUEST_FROM_DATE = "fromDate";
    public static final String MSC_REQUEST_TO_DATE = "toDate";

    private final MscAuthClient mscAuthClient;
    private final PortPairDao portPairDao;
    private final TokenBucket tokenBucket;
    protected final GenericType<String> RESPONSE_TYPE = new GenericType<>() {
    };

    @Inject
    public MscClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition,
                     APIClient client,
                     PortPairDao portPairDao, MscAuthClient mscAuthClient) {
        super(externalServiceDefinition, client);
        this.portPairDao = portPairDao;
        TokenBucket tokenBucket = new TokenBucket(externalServiceDefinition.getThrottlingConfig());
        this.tokenBucket = tokenBucket;
        this.mscAuthClient = mscAuthClient;

    }
    private MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MscToken token = mscAuthClient.getToken();
        headers.add("Authorization", "Bearer " + token.getAccess_token());
        return headers;
    }

    @Override
    public List<String> getScacCodes() {
        return externalServiceDefinition.getScacs();
    }

    @Override
    public List<ExternalAPIResponse> invokeExternalApi(PortPair portPair) {
        String requestPayload = portPair.getRequestPayload();
        List<ExternalAPIResponse> carrierAPIResponses = new ArrayList<>();
        Map<String, Object> mscRequest = ObjectMapperUtil.fromJsonString(requestPayload, Map.class);
        MultivaluedMap<String, Object> mscRequestMap = new MultivaluedHashMap<>(mscRequest);
        String status = "SUCCESS";

        String errorMessage = "";
        String responseHttpStatusCode = "200";


        LocalDate currentDate = LocalDate.now(Clock.systemUTC());

        for (String[] dateTypeValue : MSC_DATE_TYPE_VALUES) {
            try {
                String fromDate =null;
                String toDate =null;
                if(dateTypeValue[1].equals(PAST_RANGE)) {
                    fromDate = currentDate.minusDays(Long.parseLong(dateTypeValue[0])).format(MSC_REQUEST_DATE_FORMATTER);
                    toDate = currentDate.format(MSC_REQUEST_DATE_FORMATTER);
                } else if(dateTypeValue[1].equals(FUTURE_RANGE)) {
                    fromDate = currentDate.format(MSC_REQUEST_DATE_FORMATTER);
                    toDate = currentDate.plusDays(Long.parseLong(dateTypeValue[0])).format(MSC_REQUEST_DATE_FORMATTER);
                }
                mscRequestMap.putSingle(MSC_REQUEST_FROM_DATE,fromDate);
                mscRequestMap.putSingle(MSC_REQUEST_TO_DATE,toDate);
                String carrierPayload = ObjectMapperUtil.toJsonString(mscRequestMap);
                log.info("Carrier Payload {} ", carrierPayload);
                ExternalAPIResponse externalAPIResponse = processRequest(0, mscRequestMap, portPair.getScac(), portPair.getId(), dateTypeValue[1], portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());
                if (externalAPIResponse != null) {
                    carrierAPIResponses.add(externalAPIResponse);
                }
                errorMessage += " Carrier call for Date " + mscRequestMap.get(MSC_REQUEST_FROM_DATE) + "-" + mscRequestMap.get(MSC_REQUEST_TO_DATE) + " is SUCCESS.";

            } catch (Exception e) {
                status = "ERROR";
                errorMessage += " Carrier call for Date "  + mscRequestMap.get(MSC_REQUEST_FROM_DATE) + "-" + mscRequestMap.get(MSC_REQUEST_TO_DATE) + " failed with error " + e.getMessage() + ".";
                log.error("Port Pair processing failed for id {} , date {}, Exception {}", portPair.getId(), mscRequestMap.get(MSC_REQUEST_FROM_DATE) + "-" + mscRequestMap.get(MSC_REQUEST_TO_DATE), e.getMessage());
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
    protected ExternalAPIResponse processRequest(int retryCount, MultivaluedMap<String, Object> mscRequestParameters, String scac, int portPairId, String dateTypeIndicator, String orginUnloc, String destinationUnloc) {
        try {

            if (retryCount <= externalServiceDefinition.getRetry()) {
                tokenBucket.acquireLock();
                log.info("Sending request to carrier uri {} with parameters {} ", externalServiceDefinition.getUri(), mscRequestParameters);
                String response = externalRequest.apply(
                                externalServiceDefinition.getUri(),
                                getHeaders(),
                                mscRequestParameters,
                                null,
                                RESPONSE_TYPE)
                        .orElse(null);


                ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse(scac, response, portPairId, dateTypeIndicator, orginUnloc, destinationUnloc);
                return externalAPIResponse;

            } else {
                log.error("Retry exhausted for PortPair {} ", mscRequestParameters);
                throw new ExternalAPIException("Retry exhausted for PortPair");

            }

        } catch (Exception e) {
            if (e.getMessage().contains("HTTP 429 Too Many Requests")) {
                log.warn("HTTP 429 Too Many Requests Too many reqeusts. Thread {} origin {}  destination {} datetype {} ", Thread.currentThread().getName(), mscRequestParameters.get("collectionOriginUNLocationCode"), mscRequestParameters.get("deliveryDestinationUNLocationCode"), mscRequestParameters.get("startDateType"));
                return processRequest((retryCount + 1), mscRequestParameters, scac, portPairId, dateTypeIndicator, orginUnloc, destinationUnloc);
            } else {
                int httpStatusCode = 200;
                if (e instanceof WebApplicationException) {
                    WebApplicationException wae = (WebApplicationException) e;
                    httpStatusCode = wae.getResponse().getStatus();
                }
                log.error("Failed to retrieve get schedules from MSC  API for request {} due to {} ", mscRequestParameters, e.getMessage());
                throw new ExternalAPIException("Exception in calling Carrier API. " + e.getMessage(), e, httpStatusCode);
            }

        }
    }


}
