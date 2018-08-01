package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ApiAggregationStrategy;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.request.ApiRequestConfiguratorFunction;
import com.inttra.mercury.oceanschedules.request.ElasticSearchScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.CarrierResponse;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;

import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;

/**
 * hands building api objects required to aggregate carrier schedule data from
 * various sources
 */
@Slf4j
public class CarrierApiBuilderService {

    private final Map<String, ApiRequestConfiguratorFunction> configuratorFunctionMap;
    private final CarrierService carrierService;
    private final ServiceLocator serviceLocator;
    private final ApiRequestConfiguratorFunction inttraRequestConfiguratorFunction;

    @Inject
    public CarrierApiBuilderService(CarrierService carrierService,
                                    ServiceLocator servicelocator, ApiAggregationStrategy apiAggregationStrategy) {
        this.carrierService = carrierService;
        this.serviceLocator = servicelocator;
        configuratorFunctionMap = apiAggregationStrategy.getApiConfigurationFunctionMap();
        inttraRequestConfiguratorFunction = apiAggregationStrategy.
                getInttraScheduleRequestConfiguratorFunction();
    }

    /*
     * build apiService objects which are required to be called to collect requested results
     */
    public List<ServiceDiscoveryConfig> getApiServices(final Map<String, Object> resolvedQueryParams) {
        if (null == resolvedQueryParams) {
            throw new MercuryOSRequestException(
                    MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
        }
        if (mapContainsKey(resolvedQueryParams, ScheduleSearchRequiredCriteria.SCACS.
                getAttribute())) {
            String scacString = resolvedQueryParams.get(ScheduleSearchRequiredCriteria.SCACS.
                    getAttribute()).toString();
            List<String> requestedScacCodes = ScheduleSearchHelper.splitScacCodeStringToUppercase(
                    scacString);
            if (null != requestedScacCodes && !requestedScacCodes.isEmpty()) {
                List<CarrierResponse> carrierResponse = carrierService.getCarriers();
                List<CarrierData> carrierData = carrierResponse
                        .stream()
                        .map((CarrierResponse response) -> {
                            return setCarrierData(response);
                        })
                        .collect(Collectors.toList());
                carrierData = carrierData.stream().filter((CarrierData data) -> requestedScacCodes.contains(
                        data.getScacCode())).collect(Collectors.toList());
                List<ServiceDiscoveryConfig> apiServices = new ArrayList<>();
                addSubscribedCarrierApis(carrierData, resolvedQueryParams, apiServices);
                if (!carrierData.isEmpty()) {
                    addUnsubscribedCarrierApis(carrierData, resolvedQueryParams, apiServices);
                }
                return apiServices;
            }
        }
        return null;
    }

    public ServiceDiscoveryConfig buildUnsubscribedCarrierApi(
            Map<String, CarrierData> carrierDataMap, Map<String, Object> resolvedQueryParams) {
        ServiceDiscoveryConfig inttraFallbackResource = serviceLocator.getInttraScheduleResource();
        if (null == inttraFallbackResource) {
            return null;
        } else {
            inttraFallbackResource.setCarrierDataMapping(carrierDataMap);
            configureStaticElasticSearchRequestProperties(resolvedQueryParams,
                    inttraFallbackResource);
            return inttraFallbackResource;
        }
    }

    private void addUnsubscribedCarrierApis(List<CarrierData> carrierData,
                                            Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
        if (carrierData != null && !carrierData.isEmpty() && apiServices != null) {
            ServiceDiscoveryConfig fallbackScheduleDataResource = serviceLocator.
                    getInttraScheduleResource();
            Map<String, CarrierData> carrierDataMap = new HashMap<>();
            for (CarrierData singleCarrierData : carrierData) {
                if (singleCarrierData.getCarrierId() != null) {
                    carrierDataMap.put(singleCarrierData.getCarrierId(), singleCarrierData);
                }
            }
            fallbackScheduleDataResource.setCarrierDataMapping(carrierDataMap);
            apiServices.addAll(configureStaticElasticSearchRequestProperties(resolvedQueryParams,
                    fallbackScheduleDataResource));
        }
    }

    private Set<ServiceDiscoveryConfig> configureStaticElasticSearchRequestProperties(
            Map<String, Object> resolvedQueryParams,
            ServiceDiscoveryConfig fallbackScheduleDataResource) {
        if (fallbackScheduleDataResource != null && fallbackScheduleDataResource.
                getCarrierDataMapping() != null) {
            resolvedQueryParams.
                    put(ElasticSearchScheduleRequestConfigurator.CARRIER_IDS_QUERY_PARAM,
                            fallbackScheduleDataResource.getCarrierDataMapping().keySet());
        }
        resolvedQueryParams.put(
                ElasticSearchScheduleRequestConfigurator.MAX_RESULTS_SIZE_QUERY_PARAM,
                serviceLocator.getMaxInttraScheduleQueryResultSize());
        return configureInttraRequestProperties(fallbackScheduleDataResource, resolvedQueryParams);
    }

    private void addSubscribedCarrierApis(List<CarrierData> carrierData,
                                          Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
        if (null != carrierData && !carrierData.isEmpty() && null != apiServices) {
            List<ServiceDiscoveryConfig> services = extractCarrierSubscribedResources(carrierData,
                    resolvedQueryParams);
            apiServices.addAll(services);
        }
    }

    private List<ServiceDiscoveryConfig> extractCarrierSubscribedResources(
            List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams) {
        Map<String, ServiceDiscoveryConfig> subscribedCarrierResourcesMap = serviceLocator.
                buildSubscribedCarrierResourceMap();
        List<ServiceDiscoveryConfig> extractedCarrierSubscribedResources = new ArrayList<>();
        Iterator carrierDataIterator = carrierData.iterator();
        while (carrierDataIterator.hasNext()) {
            CarrierData cData = (CarrierData) carrierDataIterator.next();
            if (mapContainsKey(subscribedCarrierResourcesMap, cData.getCarrierId())) {
                ServiceDiscoveryConfig subscribedCarrierResource = subscribedCarrierResourcesMap.
                        get(cData.getCarrierId());
                buildCarrierDataToIdMapping(subscribedCarrierResource, cData.getCarrierId(), cData);
                extractedCarrierSubscribedResources.addAll(configureSubscribedRequestProperties(
                        subscribedCarrierResource, resolvedQueryParams));
                carrierDataIterator.remove();
            }
        }
        return extractedCarrierSubscribedResources;
    }

    private Set<ServiceDiscoveryConfig> configureSubscribedRequestProperties(
            ServiceDiscoveryConfig subscribedCarrierResource,
            Map<String, Object> resolvedQueryParams) {
        ApiRequestConfiguratorFunction apiRequestConfiguratorFunction =
                extractApiConfiguratorFunction(subscribedCarrierResource);
        return apiRequestConfiguratorFunction.apply(subscribedCarrierResource, resolvedQueryParams);
    }

    private Set<ServiceDiscoveryConfig> configureInttraRequestProperties(
            ServiceDiscoveryConfig inttraScheduleResource,
            Map<String, Object> resolvedQueryParams) {
        return inttraRequestConfiguratorFunction.apply(inttraScheduleResource, resolvedQueryParams);
    }

    private ApiRequestConfiguratorFunction extractApiConfiguratorFunction(
            ServiceDiscoveryConfig subscribedCarrierResource) {
        String configuratorFunctionMapKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                subscribedCarrierResource.getOwner());
        if (!mapContainsKey(configuratorFunctionMap, configuratorFunctionMapKey)) {
            log.error("No external carrier mapping found for subscribed carrier = " +
                    subscribedCarrierResource.getOwner());
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.API_REQUEST_CONFIGURATOR_NOT_AVAILABLE);
        }
        ApiRequestConfiguratorFunction apiRequestConfiguratorFunction = configuratorFunctionMap.get(
                configuratorFunctionMapKey);
        return apiRequestConfiguratorFunction;
    }

    private void buildCarrierDataToIdMapping(ServiceDiscoveryConfig serviceDiscoveryConfig,
                                             String carrierId, CarrierData carrierData) {
        Map<String, CarrierData> carrierDataMap = new HashMap<>();
        carrierDataMap.put(carrierId, carrierData);
        serviceDiscoveryConfig.setCarrierDataMapping(carrierDataMap);
    }

    private CarrierData setCarrierData(CarrierResponse carrierResponse) {
        CarrierData carrier = new CarrierData();
        carrier.setId(carrierResponse.getId());
        carrier.setGlobalId(carrierResponse.getGlobalId());
        carrier.setCarrierName(carrierResponse.getCarrierName());
        carrier.setInttraCompanyId(carrierResponse.getInttraCompanyId());
        carrier.setCarrierId(carrierResponse.getCarrierId());
        carrier.setScacCode(carrierResponse.getScacCode());
        return carrier;
    }
}
