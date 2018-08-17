package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.InttraScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;

@Slf4j
public class CarrierService {

    // Constants for Elasticsearch Unique Carrier List Request
    private final static String FIELD = "field";
    private final static String CARRIER_ID = "CARRIER_ID";
    private final static String TERMS = "terms";
    private final static String UNIQUE_CARRRIER_ID = "unique_carrier_id";
    private final static String SIZE = "size";
    private final static String AGGS = "aggs";

    private final Map<String,Object> carrierListPayloadForES = new HashMap<>();
    private final ServiceLocator serviceLocator;
    private final NetworkParticipantClient networkParticipantClient;
    private final OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService;
    private final static String APISUBSCRIBED = "apiSubscribed";
    private final static String ELASTIC = "elastic";
    private final static String EDI = "EDI";
    private final static String API = "API";

    @Inject
    public CarrierService(ServiceLocator serviceLocator,
                          NetworkParticipantClient networkParticipantClient,
                          OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService) {
        this.serviceLocator = serviceLocator;
        this.networkParticipantClient = networkParticipantClient;
        this.oceanSchedulesRestExchangeService = oceanSchedulesRestExchangeService;
        setCarrierPayloadForES();
    }

    private void setCarrierPayloadForES() {
        Map<String, Object> field = new HashMap<>();
        field.put(FIELD, CARRIER_ID);
        Map<String, Object> terms = new HashMap<>();
        terms.put(TERMS, field);
        Map<String, Object> unique_carrier_id = new HashMap<>();
        unique_carrier_id.put(UNIQUE_CARRRIER_ID, terms);
        carrierListPayloadForES.put(SIZE,0);
        carrierListPayloadForES.put(AGGS, unique_carrier_id);
    }

    public List<CarrierData> getCarriers() {
        if (serviceLocator == null || networkParticipantClient == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);
        }

        //Map to hold list of api subscribed and elastic carriers
        Map<String, Set<String>> carrierMap = new HashMap<>();

        Set<String> apiSubscribedCarrierIds = new HashSet<>();
        // Get "api subscribed carrier" (carriers with external API)
        getApiSubscribedCarriers(apiSubscribedCarrierIds);
        carrierMap.put(APISUBSCRIBED, apiSubscribedCarrierIds);

        Set<String> elasticCarrierIds = new HashSet<>();
        // Get "elastic carrier" (Distinct list from elasticsearch)
        getElasticCarriers(elasticCarrierIds);
        carrierMap.put(ELASTIC, elasticCarrierIds);

        List<CarrierData> carrierDataList = networkParticipantClient.getAllCarrierData();
        if (carrierDataList == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }

        Set<String> carrierIds = new HashSet<>();
        carrierIds.addAll(apiSubscribedCarrierIds);
        carrierIds.addAll(elasticCarrierIds);

        carrierDataList = carrierDataList
                .stream()
                .filter((CarrierData carrier) -> carrierIds.contains(carrier.getCarrierId()))
                .map((CarrierData carrier) -> {
                    return setCarrierSourceType(carrier, carrierMap);
                })
                .collect(Collectors.toList());

        return carrierDataList;
    }

    private void getElasticCarriers(Set<String> carrierIds) {
        ServiceDiscoveryConfig elasticCarrierResource = serviceLocator.getInttraScheduleResource();
        elasticCarrierResource.setPayload(carrierListPayloadForES);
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

    private void getApiSubscribedCarriers(Set<String> carrierIds) {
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

    private CarrierData setCarrierSourceType(CarrierData carrierData, Map<String, Set<String>> carrierMap) {
        List<String> osDataSourceType = new ArrayList<>();
        if (carrierMap.get(APISUBSCRIBED).contains(carrierData.getCarrierId())) {
            osDataSourceType.add(API);
            carrierData.setOsDataSourceType(osDataSourceType);
        }
        if (carrierMap.get(ELASTIC).contains(carrierData.getCarrierId())) {
            osDataSourceType.add(EDI);
            carrierData.setOsDataSourceType(osDataSourceType);
        }
        return carrierData;
    }

}
