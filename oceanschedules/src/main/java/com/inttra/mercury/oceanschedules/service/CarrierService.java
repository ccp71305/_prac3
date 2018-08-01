package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.InttraScheduleDataResponse;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;

@Slf4j
public class CarrierService {

    private final ServiceLocator serviceLocator;
    private final NetworkParticipantClient networkParticipantClient;
    private final OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService;

    @Inject
    public CarrierService(ServiceLocator serviceLocator,
                          NetworkParticipantClient networkParticipantClient,
                          OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService) {
        this.serviceLocator = serviceLocator;
        this.networkParticipantClient = networkParticipantClient;
        this.oceanSchedulesRestExchangeService = oceanSchedulesRestExchangeService;
    }

    public List<CarrierData> getCarriers() {
        if (serviceLocator == null || networkParticipantClient == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);
        }

        Set<String> carrierIds = new HashSet<>();
        // Get "subscribed carrier" (carriers with external API)
        getSubscribedCarriers(carrierIds);

        // Get "elastic carrier" (Distinct list from elasticsearch
        getElasticCarriers(carrierIds);

        List<CarrierData> carrierDataList = networkParticipantClient.getAllCarrierData();
        if (carrierDataList == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }

        carrierDataList = carrierDataList
                .stream()
                .filter((CarrierData carrier) -> carrierIds.contains(carrier.getCarrierId()))
                .collect(Collectors.toList());

        return carrierDataList;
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

}
