package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.CarrierResponse;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.InttraScheduleDataResponse;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;

@Slf4j
public class CarrierService {

    private final ServiceLocator serviceLocator;
    private final NetworkParticipantClient networkParticipantClient;
    private final OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService;
    private final static String SUBSCRIBED = "subscribed";
    private final static String UNSUBSCRIBED = "unsubscribed";
    private final static String EDI = "EDI";
    private final static String API = "API";

    @Inject
    public CarrierService(ServiceLocator serviceLocator,
                          NetworkParticipantClient networkParticipantClient,
                          OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService) {
        this.serviceLocator = serviceLocator;
        this.networkParticipantClient = networkParticipantClient;
        this.oceanSchedulesRestExchangeService = oceanSchedulesRestExchangeService;
    }

    public List<CarrierResponse> getCarriers() {
        if (serviceLocator == null || networkParticipantClient == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);
        }

        //Map to hold list of subscribed and unsubscribed carriers
        Map<String, Set<String>> carrierMap = new HashMap<>();

        Set<String> subscribedCarrierIds = new HashSet<>();
        // Get "subscribed carrier" (carriers with external API)
        getSubscribedCarriers(subscribedCarrierIds);
        carrierMap.put(SUBSCRIBED, subscribedCarrierIds);

        Set<String> unsubscribedCarrierIds = new HashSet<>();
        // Get "elastic carrier" (Distinct list from elasticsearch)
        getElasticCarriers(unsubscribedCarrierIds);
        carrierMap.put(UNSUBSCRIBED, unsubscribedCarrierIds);

        List<CarrierData> carrierDataList = networkParticipantClient.getAllCarrierData();
        if (carrierDataList == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }

        Set<String> carrierIds = new HashSet<>();
        carrierIds.addAll(subscribedCarrierIds);
        carrierIds.addAll(unsubscribedCarrierIds);

        List<CarrierResponse> carrierResponseList = carrierDataList
                .stream()
                .filter((CarrierData carrier) -> carrierIds.contains(carrier.getCarrierId()))
                .map((CarrierData carrier) -> {
                    return setCarrierResponse(carrier, carrierMap);
                })
                .collect(Collectors.toList());

        return carrierResponseList;
    }

    private void getElasticCarriers(Set<String> carrierIds) {
        ServiceDiscoveryConfig elasticCarrierResource = serviceLocator.getElasticCarrierResource();
        List<Map> elasticResponse = oceanSchedulesRestExchangeService.exchange(elasticCarrierResource, Map.class);
        if (elasticResponse != null && !elasticResponse.isEmpty()) {
            Map elasticMap = elasticResponse.get(0);
            if (mapContainsKey(elasticMap, InttraScheduleDataResponse.AGGREGATIONS.getAttribute())) {
                HashMap aggregationsAttribute = (HashMap) elasticMap.get(InttraScheduleDataResponse.AGGREGATIONS.getAttribute());
                if (mapContainsKey(aggregationsAttribute, InttraScheduleDataResponse.UNIQUE_CARRIER_ID.getAttribute())) {
                    HashMap uniqueCarrierAttribute = (HashMap) aggregationsAttribute.get(InttraScheduleDataResponse.UNIQUE_CARRIER_ID.getAttribute());
                    if (mapContainsKey(uniqueCarrierAttribute, InttraScheduleDataResponse.BUCKETS.getAttribute())) {
                        List<Map<String, Object>> bucketAttribute = (List<Map<String, Object>>) uniqueCarrierAttribute.get(InttraScheduleDataResponse.BUCKETS.getAttribute());
                        for (Map<String, Object> document : bucketAttribute) {
                            if (mapContainsKey(document, InttraScheduleDataResponse.KEY.getAttribute())) {
                                carrierIds.add((String) document.get(InttraScheduleDataResponse.KEY.getAttribute()));
                            }
                        }
                    }
                }
            }
        }
    }

    private void getSubscribedCarriers(Set<String> carrierIds) {
        Map<String, ServiceDiscoveryConfig> subscribedCarriers = serviceLocator.
                buildSubscribedCarrierResourceMap();
        if (subscribedCarriers == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.API_REQUEST_CONFIGURATOR_NOT_AVAILABLE);
        }


        carrierIds.addAll(subscribedCarriers.keySet());
        if (carrierIds == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.API_REQUEST_CONFIGURATOR_NOT_AVAILABLE);
        }
    }

    private CarrierResponse setCarrierResponse(CarrierData carrierData, Map<String, Set<String>> carrierMap) {
        CarrierResponse carrierResponse = new CarrierResponse();
        List<String> carrierType = new ArrayList<>();
        carrierResponse.setId(carrierData.getId());
        carrierResponse.setGlobalId(carrierData.getGlobalId());
        carrierResponse.setCarrierName(carrierData.getCarrierName());
        carrierResponse.setInttraCompanyId(carrierData.getInttraCompanyId());
        carrierResponse.setCarrierId(carrierData.getCarrierId());
        carrierResponse.setScacCode(carrierData.getScacCode());
        if (carrierMap.get(SUBSCRIBED).contains(carrierData.getCarrierId())) {
            carrierType.add(API);
            carrierResponse.setCarrierType(carrierType);
        }
        if (carrierMap.get(UNSUBSCRIBED).contains(carrierData.getCarrierId())) {
            carrierType.add(EDI);
            carrierResponse.setCarrierType(carrierType);
        }
        return carrierResponse;
    }

}
