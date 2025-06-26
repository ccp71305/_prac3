package com.inttra.mercury.oceanschedules.collector.client.external.hapaglloyd;

import com.google.inject.Inject;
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
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
@Slf4j
public class HapagLyodClient  extends ExternalClient {
    public static final String SERVICE_CONFIG_NAME = "hapaglloyd";
    public static final List<String[]> HAPAG_DATE_TYPE_VALUES = List.of(new String[]{"56", "pastDate"}, new String[]{"0", "currentDate"});
    protected final GenericType<String> RESPONSE_TYPE = new GenericType<>() {
    };

    private final PortPairDao portPairDao;
    private final TokenBucket tokenBucket;
    public static final String SEARCHBYDEPARTUREDATE = "departureDateTime:gte";


    @Inject
    public HapagLyodClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition,
                     APIClient client,
                     PortPairDao portPairDao) {
        super(externalServiceDefinition, client);
        this.portPairDao = portPairDao;
        TokenBucket tokenBucket = new TokenBucket(externalServiceDefinition.getThrottlingConfig());
        this.tokenBucket = tokenBucket;

    }

    @Override
    protected ExternalAPIResponse processRequest(int retryCount, MultivaluedMap<String, Object> hapagRequestParameters, String scac, int portPairId, String dateTypeIndicator, String originUnloc, String destinationUnloc) {
        {
            try {

                if (retryCount <= externalServiceDefinition.getRetry()) {
                    tokenBucket.acquireLock();
                    log.info("Sending request to carrier uri {} with parameters {} ", externalServiceDefinition.getUri(), hapagRequestParameters);
                    String response = externalRequest.apply(
                                    externalServiceDefinition.getUri(),
                                    headers,
                                    hapagRequestParameters,
                                    null,
                                    RESPONSE_TYPE)
                            .orElse(null);


                    ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse(scac, response, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
                    return externalAPIResponse;

                } else {
                    log.error("Retry exhausted for PortPair {} ", hapagRequestParameters);
                    throw new ExternalAPIException("Retry exhausted for PortPair");

                }

            } catch (Exception e) {
                if (e.getMessage().contains("HTTP 429 Too Many Requests")) {
                    log.warn("HTTP 429 Too Many Requests Too many requests. Thread {} origin {}  destination {} ", Thread.currentThread().getName(), originUnloc, destinationUnloc);
                    return processRequest((retryCount + 1), hapagRequestParameters, scac, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
                } else {
                    int httpStatusCode = 200;
                    if (e instanceof WebApplicationException) {
                        WebApplicationException wae = (WebApplicationException) e;
                        httpStatusCode = wae.getResponse().getStatus();
                    }
                    log.error("Failed to retrieve get schedules from HapagLloyd OS API for request {} due to {} ", hapagRequestParameters, e.getMessage());
                    throw new ExternalAPIException("Exception in calling Carrier API. " + e.getMessage(), e, httpStatusCode);
                }

            }
        }
    }

    @Override
    public List<String> getScacCodes() {
        return externalServiceDefinition.getScacs();
    }

    @Override
    public List<ExternalAPIResponse> invokeExternalApi(PortPair portPair) {
        String requestPayload = portPair.getRequestPayload();
        List<ExternalAPIResponse> carrierAPIResponses = new ArrayList<>();
        Map<String, Object> hapagRequestParams = ObjectMapperUtil.fromJsonString(requestPayload, Map.class);
        MultivaluedMap<String, Object> hapagRequestMap = new MultivaluedHashMap<>(hapagRequestParams);
        String status = "SUCCESS";
        String errorMessage = "";
        String responseHttpStatusCode = "200";


        for (String[] dateTypeValue : HAPAG_DATE_TYPE_VALUES) {
            try {
                LocalDate utcDate =  LocalDate.now(Clock.systemUTC()).minusDays(Long.valueOf(dateTypeValue[0]));
                OffsetDateTime offsetDateTime = utcDate.atStartOfDay().atOffset(ZoneOffset.UTC);
                String departureSearchDate = offsetDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
                hapagRequestMap.putSingle(SEARCHBYDEPARTUREDATE, departureSearchDate);
                String carrierPayload = ObjectMapperUtil.toJsonString(hapagRequestMap);
                log.info("Carrier Payload {} ", carrierPayload);
                ExternalAPIResponse externalAPIResponse = processRequest(0, hapagRequestMap, portPair.getScac(), portPair.getId(), dateTypeValue[1], portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());
                if (externalAPIResponse != null) {
                    carrierAPIResponses.add(externalAPIResponse);
                }
                errorMessage = " Carrier call for Date " + hapagRequestMap.get(SEARCHBYDEPARTUREDATE) + " is SUCCESS.";
            } catch (Exception e) {
                status = "ERROR";
                errorMessage += " Carrier call for Date " + hapagRequestMap.get(SEARCHBYDEPARTUREDATE) + " failed with error " + e.getMessage() + ".";
                log.error("Port Pair processing failed for id {} , date {}, Exception {}", portPair.getId(), hapagRequestMap.get(SEARCHBYDEPARTUREDATE), e.getMessage());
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
