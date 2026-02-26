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
    public static final String PAST_DATE = "pastDate";
    public static final String CURRENT_DATE = "currentDate";
    public static final List<String[]> HAPAG_DATE_TYPE_VALUES = List.of(new String[]{"56", PAST_DATE}, new String[]{"56", CURRENT_DATE});
    private static final DateTimeFormatter HAPAG_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final String DEPARTURE_START_DATE = "departureStartDate";
    public static final String DEPARTURE_END_DATE = "departureEndDate";
    protected final GenericType<String> RESPONSE_TYPE = new GenericType<>() {
    };

    private final PortPairDao portPairDao;


    @Inject
    public HapagLyodClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition,
                     APIClient client,
                     PortPairDao portPairDao) {
        super(externalServiceDefinition, client);
        this.portPairDao = portPairDao;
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
                    throw new WebApplicationException("Retry exhausted for PortPair",429);

                }

            } catch (Exception e) {
                if (e.getMessage().contains("HTTP 429 Too Many Requests")) {
                    log.warn("HTTP 429 Too Many Requests. Thread {} origin {}  destination {} ", Thread.currentThread().getName(), originUnloc, destinationUnloc);
                    return processRequest((retryCount + 1), hapagRequestParameters, scac, portPairId, dateTypeIndicator, originUnloc, destinationUnloc);
                } else {
                    int httpStatusCode = 200;
                    if (e instanceof WebApplicationException) {
                        WebApplicationException wae = (WebApplicationException) e;
                        httpStatusCode = wae.getResponse().getStatus();
                    }
                    String requestIdentifier = scac+"-"+originUnloc+"-"+destinationUnloc+"-"+dateTypeIndicator;
                    log.error("Failed to retrieve get schedules for requestIdentifier [{}] from Carrier API for request {} due to {}.",requestIdentifier, hapagRequestParameters, e.getMessage());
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


        LocalDate currentDate = LocalDate.now(Clock.systemUTC());

        for (String[] dateTypeValue : HAPAG_DATE_TYPE_VALUES) {
            try {
                String departureStartDate = null;
                String departureEndDate = null;
                if (dateTypeValue[1].equals(PAST_DATE)) {
                    departureStartDate = currentDate.minusDays(Long.parseLong(dateTypeValue[0])).format(HAPAG_REQUEST_DATE_FORMATTER);
                    departureEndDate = currentDate.format(HAPAG_REQUEST_DATE_FORMATTER);
                } else if (dateTypeValue[1].equals(CURRENT_DATE)) {
                    departureStartDate = currentDate.format(HAPAG_REQUEST_DATE_FORMATTER);
                    departureEndDate = currentDate.plusDays(Long.parseLong(dateTypeValue[0])).format(HAPAG_REQUEST_DATE_FORMATTER);
                }
                hapagRequestMap.putSingle(DEPARTURE_START_DATE, departureStartDate);
                hapagRequestMap.putSingle(DEPARTURE_END_DATE, departureEndDate);
                String carrierPayload = ObjectMapperUtil.toJsonString(hapagRequestMap);
                log.info("Carrier Payload {} ", carrierPayload);
                ExternalAPIResponse externalAPIResponse = processRequest(0, hapagRequestMap, portPair.getScac(), portPair.getId(), dateTypeValue[1], portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());
                if (externalAPIResponse != null) {
                    carrierAPIResponses.add(externalAPIResponse);
                }
                errorMessage += " Carrier call for Date " + hapagRequestMap.get(DEPARTURE_START_DATE) + "-" + hapagRequestMap.get(DEPARTURE_END_DATE) + " is SUCCESS.";
            } catch (Exception e) {
                status = "ERROR";
                errorMessage += " Carrier call for Date " + hapagRequestMap.get(DEPARTURE_START_DATE) + "-" + hapagRequestMap.get(DEPARTURE_END_DATE) + " failed with error " + e.getMessage() + ".";
                log.error("Port Pair processing failed for id {} , date {}, Exception {}", portPair.getId(), hapagRequestMap.get(DEPARTURE_START_DATE) + "-" + hapagRequestMap.get(DEPARTURE_END_DATE), e.getMessage());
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
