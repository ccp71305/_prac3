package com.inttra.mercury.oceanschedules.collector.client.external.neptune;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.collector.client.throttling.TokenBucket;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.exceptions.ExternalAPIException;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.SharedUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import com.inttra.mercury.oceanschedules.process.common.model.external.neptune.NeptuneRequest;
import com.inttra.mercury.oceanschedules.process.common.model.external.neptune.NeptuneRequestValues;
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

@Slf4j
public class NeptuneClient extends ExternalClient {
    private final PortPairDao portPairDao;
    private final TokenBucket tokenBucket;
    public static final String SERVICE_CONFIG_NAME = "neptune";

    public static final List<String[]> NEPTUNE_DATE_TYPE_VALUES = List.of(new String[]{"56", SharedUtil.PAST_RANGE}, new String[]{"56", SharedUtil.FUTURE_RANGE});
    private static final DateTimeFormatter NEPTUNE_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    protected final GenericType<String> RESPONSE_TYPE = new GenericType<>() {
    };
    @Inject
    public NeptuneClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition,
                         APIClient client,
                         PortPairDao portPairDao) {
        super(externalServiceDefinition, client);
        this.portPairDao = portPairDao;
        TokenBucket tokenBucket = new TokenBucket(externalServiceDefinition.getThrottlingConfig());
        this.tokenBucket = tokenBucket;

    }

    @Override
    protected ExternalAPIResponse processRequest(int retryCount, MultivaluedMap<String, Object> carrierPayloadMap, String scac, int portPairId, String dateTypeIndicator, String originUnloc, String destinationUnloc) {

        try {
            String carrierPayload = (String) carrierPayloadMap.getFirst(SERVICE_CONFIG_NAME);
            if (retryCount <= externalServiceDefinition.getRetry()) {
                tokenBucket.acquireLock();
                log.info("Sending request to carrier uri {} with payload {} ", externalServiceDefinition.getUri(), carrierPayload);
                String response = externalRequest.apply(
                                externalServiceDefinition.getUri(),
                                headers,
                                null,
                                carrierPayload,
                                RESPONSE_TYPE)
                        .orElse(null);


                ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse(scac, response, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
                return externalAPIResponse;

            } else {
                log.error("Retry exhausted for PortPair {} ", carrierPayload);
                throw new ExternalAPIException("Retry exhausted for PortPair");

            }

        } catch (Exception e) {
            if (e.getMessage().contains("HTTP 429 Too Many Requests")) {
                log.warn("HTTP 429 Too Many Requests Too many reqeusts. Thread {} origin {}  destination {} ", Thread.currentThread().getName(), originUnloc, destinationUnloc);
                return processRequest((retryCount + 1), carrierPayloadMap, scac, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
            } else {
                int httpStatusCode = 200;
                if (e instanceof WebApplicationException) {
                    WebApplicationException wae = (WebApplicationException) e;
                    httpStatusCode = wae.getResponse().getStatus();
                }
                log.error("Failed to retrieve get schedules from MSC  API for request {} due to {} ", carrierPayloadMap.getFirst(SERVICE_CONFIG_NAME), e.getMessage());
                throw new ExternalAPIException("Exception in calling Carrier API. " + e.getMessage(), e, httpStatusCode);
            }

        }

    }

    @Override
    public List<String> getScacCodes() {
        return externalServiceDefinition.getScacs();
    }

    @Override
    public List<ExternalAPIResponse> invokeExternalApi(PortPair portPair) {
        {
            String requestPayload = portPair.getRequestPayload();
            List<ExternalAPIResponse> carrierAPIResponses = new ArrayList<>();
            NeptuneRequest neptuneRequest = ObjectMapperUtil.fromJsonString(requestPayload, NeptuneRequest.class);
            String status = "SUCCESS";
            String errorMessage = "";
            String responseHttpStatusCode = "200";
            LocalDate currentDate = LocalDate.now(Clock.systemUTC());

            for (String[] dateTypeValue : NEPTUNE_DATE_TYPE_VALUES) {
                try {
                    NeptuneRequestValues neptuneRequestValues = neptuneRequest.getValues();
                    String fromDate =null;
                    String toDate =null;
                    if(dateTypeValue[1].equals(SharedUtil.PAST_RANGE)) {
                        fromDate = currentDate.minusDays(Long.parseLong(dateTypeValue[0])).format(NEPTUNE_REQUEST_DATE_FORMATTER);
                        toDate = currentDate.format(NEPTUNE_REQUEST_DATE_FORMATTER);
                    } else if(dateTypeValue[1].equals(SharedUtil.FUTURE_RANGE)) {
                        fromDate = currentDate.format(NEPTUNE_REQUEST_DATE_FORMATTER);
                        toDate = currentDate.plusDays(Long.parseLong(dateTypeValue[0])).format(NEPTUNE_REQUEST_DATE_FORMATTER);
                    }
                    neptuneRequestValues.setFromdate(fromDate);
                    neptuneRequestValues.setTodate(toDate);
                    String carrierPayload = ObjectMapperUtil.toJsonString(neptuneRequest);
                    log.info("Carrier Payload {} ", carrierPayload);

                    MultivaluedMap<String, Object> carrierPayLoadMap= new MultivaluedHashMap<>();
                    carrierPayLoadMap.putSingle(SERVICE_CONFIG_NAME,carrierPayload);
                    ExternalAPIResponse externalAPIResponse = processRequest(0, carrierPayLoadMap, portPair.getScac(), portPair.getId(), dateTypeValue[1], portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());
                    if (externalAPIResponse != null) {
                        carrierAPIResponses.add(externalAPIResponse);
                    }
                    errorMessage += " Carrier call for Date " + neptuneRequestValues.getFromdate() + "-" + neptuneRequestValues.getTodate() + " is SUCCESS.";
                } catch (Exception e) {
                    status = "ERROR";
                    errorMessage += " Carrier call for Date "  + neptuneRequest.getValues().getFromdate() + "-" + neptuneRequest.getValues().getTodate() + " failed with error " + e.getMessage() + ".";
                    log.error("Port Pair processing failed for id {} , date {}, Exception {}", portPair.getId(), neptuneRequest.getValues().getFromdate() + "-" + neptuneRequest.getValues().getTodate(), e.getMessage());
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
    }
}
