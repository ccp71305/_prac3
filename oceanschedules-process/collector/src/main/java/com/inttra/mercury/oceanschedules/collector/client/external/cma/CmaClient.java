package com.inttra.mercury.oceanschedules.collector.client.external.cma;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.collector.client.throttling.TokenBucket;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig;
import com.inttra.mercury.oceanschedules.collector.exceptions.ExternalAPIException;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairReadOnlyDao;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
@Slf4j
public class CmaClient  extends ExternalClient {
    public static final String SERVICE_CONFIG_NAME = "cma";
    public static final String CMA_DEPARTURE_DATE = "departureDate";

    protected final GenericType<String> RESPONSE_TYPE = new GenericType<>() {
    };

    private static final ImmutableMap<String, String> scacToShippingCompany =
            ImmutableMap.of(
                    "CMDU", "0001",
                    "ANNU", "0002",
                    "CHNL", "0011",
                    "APLU", "0015");

    public static final List<String[]> CMA_DATE_TYPE_VALUES = List.of(new String[]{"35", "pastDate"}, new String[]{"0", "currentDate"});
    private static final DateTimeFormatter CMA_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final PortPairDao portPairDao;

    @Inject
    public CmaClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition,
                     APIClient client,
                     PortPairDao portPairDao, PortPairReadOnlyDao portPairReadOnlyDao) {
        super(externalServiceDefinition, client);
        this.portPairDao = portPairDao;


    }

    @Override
    public List<String> getScacCodes() {
        return externalServiceDefinition.getScacs();
    }

    @Override
    public List<ExternalAPIResponse> invokeExternalApi(PortPair portPair) {
        String requestPayload = portPair.getRequestPayload();
        List<ExternalAPIResponse> carrierAPIResponses = new ArrayList<>();
        Map<String, Object> cmaRequestParams = ObjectMapperUtil.fromJsonString(requestPayload, Map.class);
        MultivaluedMap<String, Object> cmaRequestMap = new MultivaluedHashMap<>(cmaRequestParams);
        String status = "SUCCESS";
        String errorMessage = "";
        String responseHttpStatusCode = "200";
        cmaRequestMap.putSingle("shippingCompany", scacToShippingCompany.get(portPair.getScac()));
        cmaRequestMap.putSingle("searchRange", "35");

        for (String[] dateTypeValue : CMA_DATE_TYPE_VALUES) {
            try {
                cmaRequestMap.putSingle(CMA_DEPARTURE_DATE, LocalDate.now(Clock.systemUTC()).minusDays(Long.valueOf(dateTypeValue[0])).format(CMA_REQUEST_DATE_FORMATTER));
                String carrierPayload = ObjectMapperUtil.toJsonString(cmaRequestMap);
                log.info("Carrier Payload {} ", carrierPayload);
                ExternalAPIResponse externalAPIResponse = processRequest(0, cmaRequestMap, portPair.getScac(), portPair.getId(), dateTypeValue[1], portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());
                if (externalAPIResponse != null) {
                    carrierAPIResponses.add(externalAPIResponse);
                }
                errorMessage = " Carrier call for Date " + cmaRequestMap.get(CMA_DEPARTURE_DATE) + " is SUCCESS.";
            } catch (Exception e) {
                status = "ERROR";
                errorMessage += " Carrier call for Date " + cmaRequestMap.get(CMA_DEPARTURE_DATE) + " failed with error " + e.getMessage() + ".";
                log.error("Port Pair processing failed for id {} , date {}, Exception {}", portPair.getId(), cmaRequestMap.get(CMA_DEPARTURE_DATE), e.getMessage());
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
    protected ExternalAPIResponse processRequest(int retryCount, MultivaluedMap<String, Object> cmaRequestParameters, String scac, int portPairId, String dateTypeIndicator, String originUnloc, String destinationUnloc) {
        {
            try {

                if (retryCount <= externalServiceDefinition.getRetry()) {
                    tokenBucket.acquireLock();
                    log.info("Sending request to carrier uri {} with parameters {} ", externalServiceDefinition.getUri(), cmaRequestParameters);
                    String response = externalRequest.apply(
                                    externalServiceDefinition.getUri(),
                                    headers,
                                    cmaRequestParameters,
                                    null,
                                    RESPONSE_TYPE)
                            .orElse(null);


                    ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse(scac, response, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
                    return externalAPIResponse;

                } else {
                    log.error("Retry exhausted for PortPair {} ", cmaRequestParameters);
                    throw new ExternalAPIException("Retry exhausted for PortPair");

                }

            } catch (Exception e) {
                if (e.getMessage().contains("HTTP 429 Too Many Requests")) {
                    log.warn("HTTP 429 Too Many Requests Too many requests. Thread {} origin {}  destination {} datetype {} ", Thread.currentThread().getName(), cmaRequestParameters.get("collectionOriginUNLocationCode"), cmaRequestParameters.get("deliveryDestinationUNLocationCode"), cmaRequestParameters.get("startDateType"));
                    return processRequest((retryCount + 1), cmaRequestParameters, scac, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
                } else {
                    int httpStatusCode = 200;
                    if (e instanceof WebApplicationException) {
                        WebApplicationException wae = (WebApplicationException) e;
                        httpStatusCode = wae.getResponse().getStatus();
                    }
                    log.error("Failed to retrieve get schedules from CMA OS API for request {} due to {} ", cmaRequestParameters, e.getMessage());
                    throw new ExternalAPIException("Exception in calling Carrier API. " + e.getMessage(), e, httpStatusCode);
                }

            }
        }
    }
}
