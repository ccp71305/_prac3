package com.inttra.mercury.oceanschedules.collector.client.external.sealead;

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
public class SealeadClient extends ExternalClient {

    public static final String PAST_RANGE = "pastRange";
    public static final String FUTURE_RANGE = "futureRange";
    public static final String SERVICE_CONFIG_NAME = "sealead";
    public static final List<String[]> SEALEAD_DATE_TYPE_VALUES = List.of(new String[]{"56", PAST_RANGE}, new String[]{"56", FUTURE_RANGE});
    public static final DateTimeFormatter SEALEAD_REQUEST_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String dateFormatter = "T00:00:00'";

    private final PortPairDao portPairDao;
    private final TokenBucket tokenBucket;

    public static final String SEALEAD_FILTER = "$filter";
    public static final String SEALEAD_FORMAT = "$format";
    private static final String SEALEAD_FORMAT_VALUE = "json";
    public static final String SEALEAD_EXPAND = "$expand";
    private static final String SEALEAD_EXPAND_VALUE = "ScheduleToLeg";
    public static final String SEALEAD_SAP_CLIENT = "sap-client";
    private static final String SEALEAD_SAP_CLIENT_VALUE = "500";

    protected final GenericType<String> RESPONSE_TYPE = new GenericType<>() {
    };

    @Inject
    public SealeadClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition,
                         APIClient client,
                         PortPairDao portPairDao) {
        super(externalServiceDefinition, client);
        this.portPairDao = portPairDao;
        TokenBucket tokenBucket = new TokenBucket(externalServiceDefinition.getThrottlingConfig());
        this.tokenBucket = tokenBucket;
    }

    @Override
    public List<String> getScacCodes() {
        return externalServiceDefinition.getScacs();
    }

    @Override
    public List<ExternalAPIResponse> invokeExternalApi(PortPair portPair) {
        String requestPayload = portPair.getRequestPayload();
        List<ExternalAPIResponse> carrierAPIResponses = new ArrayList<>();
        Map<String, Object> sealeadRequest = ObjectMapperUtil.fromJsonString(requestPayload, Map.class);
        MultivaluedMap<String, Object> seaLeadRequestMap = new MultivaluedHashMap<>(sealeadRequest);
        LocalDate currentDate = LocalDate.now(Clock.systemUTC());

        String status = "SUCCESS";
        String errorMessage = "";
        String responseHttpStatusCode = "200";

        for (String[] dateTypeValue : SEALEAD_DATE_TYPE_VALUES) {
            try {
                String Origindeparturedate = null;
                if (dateTypeValue[1].equals(PAST_RANGE)) {
                    Origindeparturedate = currentDate.minusDays(Long.parseLong(dateTypeValue[0])).format(SEALEAD_REQUEST_DATE_FORMAT);
                } else if (dateTypeValue[1].equals(FUTURE_RANGE)) {
                    Origindeparturedate = currentDate.format(SEALEAD_REQUEST_DATE_FORMAT);
                }

                StringBuilder filterValue = new StringBuilder(sealeadRequest.get(SEALEAD_FILTER).toString());
                filterValue.append(String.format(" and Origindeparturedate eq '%s"+dateFormatter, Origindeparturedate));
                seaLeadRequestMap.putSingle(SEALEAD_FILTER, filterValue);
                seaLeadRequestMap.putSingle(SEALEAD_EXPAND, SEALEAD_EXPAND_VALUE);
                seaLeadRequestMap.putSingle(SEALEAD_FORMAT, SEALEAD_FORMAT_VALUE);
                seaLeadRequestMap.putSingle(SEALEAD_SAP_CLIENT, SEALEAD_SAP_CLIENT_VALUE);
                String carrierPayload = ObjectMapperUtil.toJsonString(seaLeadRequestMap);
                log.info("Carrier Payload {} ", carrierPayload);
                ExternalAPIResponse externalAPIResponse = processRequest(0, seaLeadRequestMap, portPair.getScac(), portPair.getId(), dateTypeValue[1], portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());
                if (externalAPIResponse != null) {
                    carrierAPIResponses.add(externalAPIResponse);
                }
                errorMessage += " Carrier call for Date " + seaLeadRequestMap.get(SEALEAD_FILTER) + "-" + " is SUCCESS.";

            } catch (Exception e) {
                status = "ERROR";
                errorMessage += " Carrier call for Date " + seaLeadRequestMap.get(SEALEAD_FILTER) + " failed with error " + e.getMessage() + ".";
                log.error("Port Pair processing failed for id {} , date {}, Exception {}", portPair.getId(), seaLeadRequestMap.get("$filter"), e.getMessage());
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
    protected ExternalAPIResponse processRequest(int retryCount, MultivaluedMap<String, Object> sealeadRequestParameters, String scac, int portPairId, String dateTypeIndicator, String originUnloc, String destinationUnloc) {
        try {
            if (retryCount <= externalServiceDefinition.getRetry()) {
                tokenBucket.acquireLock();
                log.info("Sending request to carrier uri {} with parameters {} ", externalServiceDefinition.getUri(), sealeadRequestParameters);
                String response = externalRequest.apply(
                                externalServiceDefinition.getUri(),
                                headers,
                                sealeadRequestParameters,
                                null,
                                RESPONSE_TYPE)
                        .orElse(null);


                ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse(scac, response, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
                return externalAPIResponse;

            } else {
                log.error("Retry exhausted for PortPair {} ", sealeadRequestParameters);
                throw new ExternalAPIException("Retry exhausted for PortPair");

            }

        } catch (Exception e) {
            if (e.getMessage().contains("HTTP 429 Too Many Requests")) {
                log.warn("HTTP 429 Too Many Requests Too many requests. Thread {} origin, destination {} datetype {} ", Thread.currentThread().getName(), sealeadRequestParameters.get(SEALEAD_FILTER), sealeadRequestParameters.get("startDateType"));
                return processRequest((retryCount + 1), sealeadRequestParameters, scac, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
            } else {
                int httpStatusCode = 200;
                if (e instanceof WebApplicationException) {
                    WebApplicationException wae = (WebApplicationException) e;
                    httpStatusCode = wae.getResponse().getStatus();
                }
                log.error("Failed to retrieve get schedules from SEALEAD  API for request {} due to {} ", sealeadRequestParameters, e.getMessage());
                throw new ExternalAPIException("Exception in calling Carrier API. " + e.getMessage(), e, httpStatusCode);
            }

        }
    }
}
