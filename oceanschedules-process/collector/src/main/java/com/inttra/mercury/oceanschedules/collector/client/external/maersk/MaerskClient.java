package com.inttra.mercury.oceanschedules.collector.client.external.maersk;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.collector.client.throttling.TokenBucket;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.external.maersk.MaerskScheduleRoot;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.exceptions.ExternalAPIException;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Singleton
@Slf4j
public class MaerskClient extends ExternalClient<MaerskScheduleRoot> {
    public static final String SERVICE_CONFIG_NAME = "maersk";

    public static final String MAERSK_SEARCH_DATE_TYPE = "startDateType";
    public static final String DATE_RANGE = "dateRange";
    public static final String MAERSK_SEARCH_FROM_DATE = "startDate";
    public static final List<String[]> MAERSK_DATE_TYPE_VALUES = List.of(new String[]{"D","56"}, new String[]{"D", "0"});
    public static final DateTimeFormatter MAERSK_REQUEST_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final String P_8_W = "P8W";

    protected final GenericType<MaerskScheduleRoot> RESPONSE_TYPE = new GenericType<>() {
    };
    private final PortPairDao portPairDao;
    private final TokenBucket tokenBucket;

    @Inject
    public MaerskClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition,
                        APIClient client,
                        PortPairDao portPairDao) {
        super(externalServiceDefinition, client);
        this.portPairDao=portPairDao;
        TokenBucket tokenBucket=new TokenBucket(externalServiceDefinition.getThrottlingConfig());
        this.tokenBucket=tokenBucket;

    }

    @Override
    public List<String> getScacCodes() {
        return externalServiceDefinition.getScacs();
    }

    @Override
    public List<ExternalAPIResponse> invokeExternalApi(PortPair portPair) {
        String requestPayload = portPair.getRequestPayload();
        List<ExternalAPIResponse> carrierAPIResponses= new ArrayList<>();
        Map<String, Object> maerskRequest = ObjectMapperUtil.fromJsonString(requestPayload, Map.class);
        MultivaluedMap<String, Object> maerskRequestMap = new MultivaluedHashMap<>(maerskRequest);
        String status="SUCCESS";
        String errorMessage=null;
       try {
            for (String[] dateTypeValue : MAERSK_DATE_TYPE_VALUES) {
                {
                    maerskRequestMap.putSingle(MAERSK_SEARCH_DATE_TYPE, dateTypeValue[0]);
                    maerskRequestMap.putSingle(MAERSK_SEARCH_FROM_DATE, LocalDate.now(Clock.systemUTC()).minusDays(Long.valueOf(dateTypeValue[1])).format(MAERSK_REQUEST_DATE_FORMAT));
                    maerskRequestMap.putSingle(DATE_RANGE, P_8_W);
                    String carrierPayload= ObjectMapperUtil.toJsonString(maerskRequestMap);
                    log.info("Carrier Payload {} ",carrierPayload);
                    ExternalAPIResponse externalAPIResponse = processRequest(0, maerskRequestMap,portPair.getScac());
                    if (externalAPIResponse != null) {
                        carrierAPIResponses.add(externalAPIResponse);
                    }
                }

            }
        }catch (Exception e){
            log.error("Port Pair processing failed. id {} ,Exception {}",portPair.getId(),e.getMessage());
            status="ERROR";
            errorMessage= e.getMessage();

        }finally {
           portPairDao.updatePortPair(portPair,status,errorMessage);
        }

        return carrierAPIResponses;
    }

    @Override
    protected ExternalAPIResponse processRequest(int retryCount, MultivaluedMap<String, Object> maerskRequestParameters, String scac) {
        try {

            if(retryCount<=externalServiceDefinition.getRetry()){
                tokenBucket.acquireLock();
                log.info("Sending request to carrier");
                MaerskScheduleRoot response = externalRequest.apply(
                                externalServiceDefinition.getUri(),
                                headers,
                                maerskRequestParameters,
                                RESPONSE_TYPE)
                        .orElse(null);

                if (response == null || response.getOceanProducts() == null || response.getOceanProducts().isEmpty()) {
                    log.warn("No results returned for request {}", maerskRequestParameters);
                    return null;
                }
                ExternalAPIResponse externalAPIResponse= new ExternalAPIResponse(scac);
                externalAPIResponse.setCarrierAPIResponse(response);
                return externalAPIResponse;

            }else{
                log.error("Retry exhausted for PortPair {} ",maerskRequestParameters);
                throw new ExternalAPIException("Retry exhausted for PortPair");

            }

        } catch (Exception e) {
             if(e.getMessage().contains("HTTP 429 Too Many Requests")){
                    log.warn("HTTP 429 Too Many Requests Too many reqeusts. Thread {} origin {}  destination {} datetype {} ",Thread.currentThread().getName(),maerskRequestParameters.get("collectionOriginUNLocationCode"),maerskRequestParameters.get("deliveryDestinationUNLocationCode"),maerskRequestParameters.get("startDateType"));
                    return processRequest((retryCount+1),maerskRequestParameters, scac);
             }else{
                 log.error("Failed to retrieve get schedules from Maersk OS API for request {} due to {} ", maerskRequestParameters, e.getMessage());
                 throw new ExternalAPIException("Exception in calling Carrier API. "+e.getMessage(),e);
             }

        }
    }






}
