package com.inttra.mercury.oceanschedules.collector.client.external.wisetech;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.external.ExternalClient;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Singleton
@Slf4j
public class WisetechClient extends ExternalClient {
    public static final String SERVICE_CONFIG_NAME = "wisetech";
    public static final String CARRIER_CODE = "CarrierCode";

    public static final String PAST_RANGE = "pastRange";
    public static final String FUTURE_RANGE = "futureRange";
    public static final List<String[]> WISETECH_DATE_TYPE_VALUES = List.of(new String[]{"56", PAST_RANGE}, new String[]{"56", FUTURE_RANGE});
    public static final String WISETECH_REQUEST_FROM_DATE = "EtdFrom";
    public static final String WISETECH_REQUEST_TO_DATE = "EtdTo";
    protected final GenericType<String> RESPONSE_TYPE = new GenericType<>() {
    };

    private static final DateTimeFormatter WISETECH_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final PortPairDao portPairDao;

    @Inject
    public WisetechClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition,
                         APIClient client,
                         PortPairDao portPairDao) {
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
        Map<String, Object> wisetechRequest = ObjectMapperUtil.fromJsonString(requestPayload, Map.class);
        MultivaluedMap<String, Object> wisetechRequestMap = new MultivaluedHashMap<>(wisetechRequest);
        LocalDate currentDate = LocalDate.now(Clock.systemUTC());

        String status = "SUCCESS";
        String errorMessage = "";
        String responseHttpStatusCode = "200";

        for (String[] dateTypeValue : WISETECH_DATE_TYPE_VALUES) {
            try {
                String fromDate = null;
                String toDate = null;
                if (dateTypeValue[1].equals(PAST_RANGE)) {
                    fromDate = currentDate.minusDays(Long.parseLong(dateTypeValue[0])).format(WISETECH_REQUEST_DATE_FORMATTER);
                    toDate = currentDate.format(WISETECH_REQUEST_DATE_FORMATTER);
                } else if (dateTypeValue[1].equals(FUTURE_RANGE)) {
                    fromDate = currentDate.format(WISETECH_REQUEST_DATE_FORMATTER);
                    toDate = currentDate.plusDays(Long.parseLong(dateTypeValue[0])).format(WISETECH_REQUEST_DATE_FORMATTER);
                }
                wisetechRequestMap.putSingle(CARRIER_CODE, portPair.getScac());
                wisetechRequestMap.putSingle(WISETECH_REQUEST_FROM_DATE, fromDate);
                wisetechRequestMap.putSingle(WISETECH_REQUEST_TO_DATE, toDate);
                String carrierPayload = ObjectMapperUtil.toJsonString(wisetechRequestMap);
                log.info("Carrier Payload {} ", carrierPayload);
                ExternalAPIResponse externalAPIResponse = processRequest(0, wisetechRequestMap, portPair.getScac(), portPair.getId(), dateTypeValue[1], portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());
                if (externalAPIResponse != null) {
                    carrierAPIResponses.add(externalAPIResponse);
                }
                errorMessage += " Carrier call for Date " + wisetechRequestMap.get(WISETECH_REQUEST_FROM_DATE) + "-" + " is SUCCESS.";

            } catch (Exception e) {
                status = "ERROR";
                errorMessage += " Carrier call for Date " + wisetechRequestMap.get(WISETECH_REQUEST_FROM_DATE) + " failed with error " + e.getMessage() + ".";
                log.error("Port Pair processing failed for id {} , date {}, Exception {}", portPair.getId(), wisetechRequestMap.get(WISETECH_REQUEST_FROM_DATE), e.getMessage());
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
    protected ExternalAPIResponse processRequest(int retryCount, MultivaluedMap<String, Object> wisetechRequestParameters, String scac, int portPairId, String dateTypeIndicator, String originUnloc, String destinationUnloc) {
        try {
            if (retryCount <= externalServiceDefinition.getRetry()) {
                tokenBucket.acquireLock();
                log.info("Sending request to carrier uri {} with parameters {} ", externalServiceDefinition.getUri(), wisetechRequestParameters);
                String response = externalRequest.apply(
                                externalServiceDefinition.getUri(),
                                headers,
                                wisetechRequestParameters,
                                null,
                                RESPONSE_TYPE)
                        .orElse(null);


                ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse(scac, response, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
                return externalAPIResponse;

            } else {
                log.error("Retry exhausted for PortPair {} ", wisetechRequestParameters);
                throw new WebApplicationException("Retry exhausted for PortPair",429);

            }

        } catch (Exception e) {
            if (e.getMessage().contains("HTTP 429 Too Many Requests")) {
                log.warn("HTTP 429 Too Many Requests. Thread {} origin {}  destination {} datetype {} ", Thread.currentThread().getName(), wisetechRequestParameters.get("collectionOriginUNLocationCode"), wisetechRequestParameters.get("deliveryDestinationUNLocationCode"), wisetechRequestParameters.get("startDateType"));
                return processRequest((retryCount + 1), wisetechRequestParameters, scac, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
            } else {
                int httpStatusCode = 200;
                if (e instanceof WebApplicationException) {
                    WebApplicationException wae = (WebApplicationException) e;
                    httpStatusCode = wae.getResponse().getStatus();
                }
                String requestIdentifier = scac+"-"+originUnloc+"-"+destinationUnloc+"-"+dateTypeIndicator;
                log.error("Failed to retrieve get schedules for requestIdentifier [{}] from Carrier API for request {} due to {}.", requestIdentifier,wisetechRequestParameters, e.getMessage());
                throw new ExternalAPIException("Exception in calling Carrier API. " + e.getMessage(), e, httpStatusCode);
            }

        }
    }

    private MultivaluedMap<String, Object> getHeaders() {
        return new MultivaluedHashMap<>();
    }
}
