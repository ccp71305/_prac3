package com.inttra.mercury.oceanschedules.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.FormatClient;
import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.IntegrationProfileClient;
import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.IntegrationProfileFormatClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.Format;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfile;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.InttraScheduleDataResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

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
    private static final String CARRIER_SEARCH_FIELD_LABEL = "field";
    private static final String CARRIER_SEARCH_FIELD_VALUE = "CARRIER_ID";
    private static final String CARRIER_SEARCH_TERMS_LABEL = "terms";
    private static final String CARRIER_SEARCH_NAME = "unique_carrier_id";
    private static final String CARRIER_SEARCH_RESULT_SIZE_LABEL = "size";
    private static final int CARRIER_SEARCH_RESULT_SIZE_VALUE = 0;
    private static final String CARRIER_SEARCH_QUERY_AGGREGATE_LABEL = "aggs";
    private static final String APISUBSCRIBED = "apiSubscribed";
    private static final String ELASTIC = "elastic";
    private static final String EDI = "EDI";
    private static final String API = "API";

    private final Map<String,Object> carrierListPayloadForES = new HashMap<>();
    private final ServiceLocator serviceLocator;
    private final NetworkParticipantClient networkParticipantClient;
    private final OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService;
    private final FormatClient formatClient;
    private final IntegrationProfileFormatClient integrationProfileFormatClient;
    private final IntegrationProfileClient integrationProfileClient;

    @Inject
    public CarrierService(ServiceLocator serviceLocator,
                          NetworkParticipantClient networkParticipantClient,
                          OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService,
                          FormatClient formatClient,
                          IntegrationProfileFormatClient integrationProfileFormatClient,
                          IntegrationProfileClient integrationProfileClient) {
        this.serviceLocator = serviceLocator;
        this.networkParticipantClient = networkParticipantClient;
        this.oceanSchedulesRestExchangeService = oceanSchedulesRestExchangeService;
        this.formatClient = formatClient;
        this.integrationProfileFormatClient = integrationProfileFormatClient;
        this.integrationProfileClient = integrationProfileClient;
        setCarrierPayloadForES();
    }

    private void setCarrierPayloadForES() {
        Map<String, Object> field = new HashMap<>();
        field.put(CARRIER_SEARCH_FIELD_LABEL, CARRIER_SEARCH_FIELD_VALUE);
        Map<String, Object> terms = new HashMap<>();
        terms.put(CARRIER_SEARCH_TERMS_LABEL, field);
        Map<String, Object> unique_carrier_id = new HashMap<>();
        unique_carrier_id.put(CARRIER_SEARCH_NAME, terms);
        carrierListPayloadForES.put(CARRIER_SEARCH_RESULT_SIZE_LABEL, CARRIER_SEARCH_RESULT_SIZE_VALUE);
        carrierListPayloadForES.put(CARRIER_SEARCH_QUERY_AGGREGATE_LABEL, unique_carrier_id);
    }

    /**
     * Get a list of Carriers who provide Ocean Schedules data via EDI or API
     * List is derived from data in ElasticSearch and API configuration in YAML file
     * @return List of CarrierData objects
     */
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

    /**
     * Get a list of Carrier Scac Codes which are configured to provide Ocean Schedules data via EDI
     * List is derived from network services configuration (Formats, Integration Profile Format, Integration Profile)
     * @return List of Strings representing Scac Codes
     */
    public List<String> getEdiConfiguredCarriers() {
        List<CarrierData> carrierDataList = networkParticipantClient.getAllCarrierData();
        if (carrierDataList == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }

        List<Integer> formatIds = getOceanSchedulesFormatIds();
        List<Integer> integrationProfileIds = getOceanSchedulesIntegrationProfileIds(formatIds);
        Set<Integer> networkParticipantIds = getOceanSchedulesNetworkParticipantIds(integrationProfileIds);

        return carrierDataList
                .stream()
                .filter((CarrierData carrier) ->
                        (!Strings.isNullOrEmpty(carrier.getScacCode()) &&
                        networkParticipantIds.contains(carrier.getId())))
                .map(CarrierData::getScacCode)
                .collect(Collectors.toList());
    }

    private List<Integer> getOceanSchedulesFormatIds() {
        List<Format> formats = formatClient.getInboundOceanScheduleFormats();
        return formats.stream().map(Format::getId).collect(Collectors.toList());
    }

    private List<Integer> getOceanSchedulesIntegrationProfileIds(List<Integer> formatIds) {
        List<IntegrationProfileFormat> integrationProfileFormats = integrationProfileFormatClient.getIntegrationProfileFormatsByFormatId(formatIds);
        return integrationProfileFormats.stream().map(IntegrationProfileFormat::getIntegrationProfileId).collect(Collectors.toList());
    }

    private Set<Integer> getOceanSchedulesNetworkParticipantIds(List<Integer> integrationProfileIds) {
        return integrationProfileClient.getIntegrationProfileFilteredByIntegrationProfileId(integrationProfileIds)
                .stream()
                .filter(integrationProfile -> (!Strings.isNullOrEmpty(integrationProfile.getNetworkParticipantId())
                        && StringUtils.isNumeric(integrationProfile.getNetworkParticipantId())))
                .map(integrationProfile -> Integer.parseInt(integrationProfile.getNetworkParticipantId()))
                .collect(Collectors.toSet());
    }
}
