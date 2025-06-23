package com.inttra.mercury.oceanschedules.collector.client.external.zim;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.collector.client.external.msc.auth.model.MscToken;
import com.inttra.mercury.oceanschedules.collector.client.throttling.TokenBucket;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.exceptions.ExternalAPIException;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import com.inttra.mercury.oceanschedules.process.common.model.external.zim.ZimToken;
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
public class ZimClient extends ExternalClient {
    public static final String SERVICE_CONFIG_NAME = "zim";
    private static final String OCP_APIM_SUBSCRIPTION_KEY = "Ocp-Apim-Subscription-Key";
    private static final String AUTHORIZATION = "Authorization";

    private static final DateTimeFormatter ZIM_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final String PAST_RANGE = "pastRange";
    public static final String FUTURE_RANGE = "futureRange";
    public static final List<String[]> ZIM_DATE_TYPE_VALUES = List.of(new String[]{"42", PAST_RANGE}, new String[]{"42", FUTURE_RANGE});
    public static final String ZIM_REQUEST_FROM_DATE = "fromDate";
    public static final String ZIM_REQUEST_TO_DATE = "toDate";
    private final ZimAuthClient zimAuthClient;
    private final PortPairDao portPairDao;
    private final TokenBucket tokenBucket;
    protected final GenericType<String> RESPONSE_TYPE = new GenericType<>() {
    };

    @Inject
    public ZimClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition,
                     APIClient client,
                     PortPairDao portPairDao, ZimAuthClient mscAuthClient) {
        super(externalServiceDefinition, client);
        this.portPairDao = portPairDao;
        TokenBucket tokenBucket = new TokenBucket(externalServiceDefinition.getThrottlingConfig());
        this.tokenBucket = tokenBucket;
        this.zimAuthClient = mscAuthClient;

    }
    private MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        ZimToken token = zimAuthClient.getToken();
        headers.add(OCP_APIM_SUBSCRIPTION_KEY, externalServiceDefinition.getZimAuthServiceDefinition().getOcpApimSubscriptionKey());
        headers.add(AUTHORIZATION, "Bearer " + token.getAccessToken());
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
        MultivaluedMap<String, Object> zimRequestMap = new MultivaluedHashMap<>(mscRequest);
        zimRequestMap.putSingle("sortByDepartureOrArrival","Departure");
        String status = "SUCCESS";

        String errorMessage = "";
        String responseHttpStatusCode = "200";


        LocalDate currentDate = LocalDate.now(Clock.systemUTC());

        for (String[] dateTypeValue : ZIM_DATE_TYPE_VALUES) {
            try {
                String fromDate =null;
                String toDate =null;
                if(dateTypeValue[1].equals(PAST_RANGE)) {
                    fromDate = currentDate.minusDays(Long.parseLong(dateTypeValue[0])).format(ZIM_REQUEST_DATE_FORMATTER);
                    toDate = currentDate.format(ZIM_REQUEST_DATE_FORMATTER);
                } else if(dateTypeValue[1].equals(FUTURE_RANGE)) {
                    fromDate = currentDate.format(ZIM_REQUEST_DATE_FORMATTER);
                    toDate = currentDate.plusDays(Long.parseLong(dateTypeValue[0])).format(ZIM_REQUEST_DATE_FORMATTER);
                }
                zimRequestMap.putSingle(ZIM_REQUEST_FROM_DATE,fromDate);
                zimRequestMap.putSingle(ZIM_REQUEST_TO_DATE,toDate);
                String carrierPayload = ObjectMapperUtil.toJsonString(zimRequestMap);
                log.info("Carrier Payload {} ", carrierPayload);
                ExternalAPIResponse externalAPIResponse = processRequest(0, zimRequestMap, portPair.getScac(), portPair.getId(), dateTypeValue[1], portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());
                if (externalAPIResponse != null) {
                    carrierAPIResponses.add(externalAPIResponse);
                }
                errorMessage += " Carrier call for Date " + zimRequestMap.get(ZIM_REQUEST_FROM_DATE) + "-" + zimRequestMap.get(ZIM_REQUEST_TO_DATE) + " is SUCCESS.";

            } catch (Exception e) {
                status = "ERROR";
                errorMessage += " Carrier call for Date "  + zimRequestMap.get(ZIM_REQUEST_FROM_DATE) + "-" + zimRequestMap.get(ZIM_REQUEST_TO_DATE) + " failed with error " + e.getMessage() + ".";
                log.error("Port Pair processing failed for id {} , date {}, Exception {}", portPair.getId(), zimRequestMap.get(ZIM_REQUEST_FROM_DATE) + "-" + zimRequestMap.get(ZIM_REQUEST_TO_DATE), e.getMessage());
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
