package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.request.ApiRequestConfiguratorFunction;
import com.inttra.mercury.oceanschedules.request.ElasticSearchScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.HamburgSudScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.TestCarrierScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * hands building api objects required to aggregate carrier schedule data from
 * various sources
 *
 */
public class ScheduleApiBuilderService {

    private static final String UNDERSCORE = "_";
    private Map<String, ApiRequestConfiguratorFunction> configuratorFunctionMap;
    private final NetworkParticipantClient networkParticipantClient;
    private final ServiceLocator serviceLocator;

    @Inject
    public ScheduleApiBuilderService(NetworkParticipantClient networkParticipantClient, ServiceLocator servicelocator) {
        this.networkParticipantClient = networkParticipantClient;
        this.serviceLocator = servicelocator;
        initializeRequestBuilderMap();
    }

    private void initializeRequestBuilderMap() {
        configuratorFunctionMap = new HashMap<>();
        configuratorFunctionMap.put(ResourceOwner.INTTRA.getOwner() + UNDERSCORE + ServiceLocator.SCHEDULE, new ElasticSearchScheduleRequestConfigurator());
        configuratorFunctionMap.put(ResourceOwner.HAMBURG_SUD.getOwner() + UNDERSCORE + ServiceLocator.SCHEDULE, new HamburgSudScheduleRequestConfigurator());
        configuratorFunctionMap.put(ResourceOwner.ALIANCA.getOwner() + UNDERSCORE + ServiceLocator.SCHEDULE, new HamburgSudScheduleRequestConfigurator());
        configuratorFunctionMap.put(ResourceOwner.CCNI.getOwner() + UNDERSCORE + ServiceLocator.SCHEDULE, new HamburgSudScheduleRequestConfigurator());
        configuratorFunctionMap.put(ResourceOwner.TEST_CARRIER.getOwner() + UNDERSCORE + ServiceLocator.SCHEDULE, new TestCarrierScheduleRequestConfigurator());
    }

    /*
    * build apiService objects which are required to be called to collect requested results
     */
    public List<ServiceDiscoveryConfig> getApiServices(final Map<String, Object> resolvedQueryParams) {
        if (null == resolvedQueryParams) {
            throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
        }
        if (FunctionUtils.mapContainsKey(resolvedQueryParams, ScheduleSearchRequiredCriteria.SCACS.getAttribute())) {
            String scacString = resolvedQueryParams.get(ScheduleSearchRequiredCriteria.SCACS.getAttribute()).toString();
            List<String> requestedScacCodes = ScheduleSearchHelper.splitScacCodeStringToUppercase(scacString);
            if (null != requestedScacCodes && !requestedScacCodes.isEmpty()) {
                List<CarrierData> carrierData = networkParticipantClient.getCarrierDataByScacs(requestedScacCodes);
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

    public ServiceDiscoveryConfig buildUnsubscribedCarrierApi(Map<String, String> scacCodeMap, Map<String, Object> resolvedQueryParams) {
        ServiceDiscoveryConfig inttraFallbackResource = serviceLocator.getInttraScheduleResource();
        if (null == inttraFallbackResource) {
            return null;
        } else {
            inttraFallbackResource.setScacCodeMapping(scacCodeMap);
            configureStaticElasticSearchRequestProperties(resolvedQueryParams, inttraFallbackResource);
            return inttraFallbackResource;
        }
    }

    private void addUnsubscribedCarrierApis(List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
        if (null != carrierData && !carrierData.isEmpty() && null != apiServices) {
            ServiceDiscoveryConfig fallbackScheduleDataResource = serviceLocator.getInttraScheduleResource();
            Map<String, String> scacCodeMap = carrierData.stream()
                    .collect(Collectors.toMap((CarrierData cData) -> cData.getCarrierId(), (CarrierData cData) -> cData.getScacCode()));
            fallbackScheduleDataResource.setScacCodeMapping(scacCodeMap);
            apiServices.addAll(configureStaticElasticSearchRequestProperties(resolvedQueryParams, fallbackScheduleDataResource));
        }
    }

    private Set<ServiceDiscoveryConfig> configureStaticElasticSearchRequestProperties(Map<String, Object> resolvedQueryParams, ServiceDiscoveryConfig fallbackScheduleDataResource) {
        if (fallbackScheduleDataResource != null && fallbackScheduleDataResource.getScacCodeMapping() != null) {
            resolvedQueryParams.put(ElasticSearchScheduleRequestConfigurator.CARRIER_IDS_QUERY_PARAM, fallbackScheduleDataResource.getScacCodeMapping().keySet());
        }
        resolvedQueryParams.put(ElasticSearchScheduleRequestConfigurator.MAX_RESULTS_SIZE_QUERY_PARAM, serviceLocator.getMaxInttraScheduleQueryResultSize());
        return configureDynamicRequestProperties(fallbackScheduleDataResource, resolvedQueryParams);
    }

    private void addSubscribedCarrierApis(List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
        if (null != carrierData && !carrierData.isEmpty() && null != apiServices) {
            List<ServiceDiscoveryConfig> services = extractCarrierSubscribedResources(carrierData, resolvedQueryParams);
            apiServices.addAll(services);
        }
    }

    private List<ServiceDiscoveryConfig> extractCarrierSubscribedResources(List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams) {
        Map<String, ServiceDiscoveryConfig> subscribedCarrierResourcesMap = serviceLocator.buildSubscribedCarrierResourceMap();
        List<ServiceDiscoveryConfig> extractedCarrierSubscribedResources = new ArrayList<>();
        Iterator carrierDataIterator = carrierData.iterator();
        while (carrierDataIterator.hasNext()) {
            CarrierData cData = (CarrierData) carrierDataIterator.next();
            if (FunctionUtils.mapContainsKey(subscribedCarrierResourcesMap, cData.getCarrierId())) {
                ServiceDiscoveryConfig subscribedCarrierResource = subscribedCarrierResourcesMap.get(cData.getCarrierId());
                buildCarrierScacCodeToIdMapping(subscribedCarrierResource, cData.getCarrierId(), cData.getScacCode());
                extractedCarrierSubscribedResources.addAll(configureDynamicRequestProperties(subscribedCarrierResource, resolvedQueryParams));
                carrierDataIterator.remove();
            }
        }
        return extractedCarrierSubscribedResources;
    }

    private Set<ServiceDiscoveryConfig> configureDynamicRequestProperties(ServiceDiscoveryConfig subscribedCarrierResource, Map<String, Object> resolvedQueryParams) {
        ApiRequestConfiguratorFunction apiRequestConfiguratorFunction = extractApiConfiguratorFunction(subscribedCarrierResource);
        return apiRequestConfiguratorFunction.apply(subscribedCarrierResource, resolvedQueryParams);
    }

    private ApiRequestConfiguratorFunction extractApiConfiguratorFunction(ServiceDiscoveryConfig inttraCarrierResource) throws MercuryOSServiceException {
        String configuratorFunctionMapKey = inttraCarrierResource.getOwner() + UNDERSCORE + inttraCarrierResource.getType();
        if (!FunctionUtils.mapContainsKey(configuratorFunctionMap, configuratorFunctionMapKey)) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.API_REQUEST_CONFIGURATOR_NOT_AVAILABLE);
        }
        ApiRequestConfiguratorFunction apiRequestConfiguratorFunction = configuratorFunctionMap.get(configuratorFunctionMapKey);
        return apiRequestConfiguratorFunction;
    }

    private void buildCarrierScacCodeToIdMapping(ServiceDiscoveryConfig serviceDiscoveryConfig, String carrierId, String scacCode) {
        Map<String, String> scacCodeMap = new HashMap<>();
        scacCodeMap.put(carrierId, scacCode);
        serviceDiscoveryConfig.setScacCodeMapping(scacCodeMap);
    }
}
