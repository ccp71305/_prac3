package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.request.ApiRequestConfiguratorFunction;
import com.inttra.mercury.oceanschedules.request.ElasticSearchScheduleRequestConfigurator;
import com.inttra.mercury.oceanschedules.request.HamburgSudScheduleRequestConfigurator;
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

/**
 * hands building api objects required to aggregate carrier schedule data from
 * various sources
 *
 */
public class CarrierApiConfigurationService {

    private static final String UNDERSCORE = "_";
    private Map<String, ApiRequestConfiguratorFunction> configuratorFunctionMap;
    private final NetworkParticipantClient networkParticipantClient;
    private final ServiceLocator serviceLocator;
    
    @Inject
    public CarrierApiConfigurationService(NetworkParticipantClient networkParticipantClient, ServiceLocator servicelocator) {
        this.networkParticipantClient = networkParticipantClient;
        this.serviceLocator = servicelocator;
        initializeRequestBuilderMap();
    }
    
    private void initializeRequestBuilderMap() {
        configuratorFunctionMap = new HashMap<>();
        configuratorFunctionMap.put(ResourceOwner.INTTRA.getOwner() + UNDERSCORE + ServiceLocator.SCHEDULE, new ElasticSearchScheduleRequestConfigurator());
        configuratorFunctionMap.put(ResourceOwner.HAMBURG_SUD.getOwner() + UNDERSCORE + ServiceLocator.SCHEDULE, new HamburgSudScheduleRequestConfigurator());
    }
    
    /*
    * build apiService objects which are required to be called to collect requested results
     */
    public List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> resolvedQueryParams) {
        if (null == resolvedQueryParams) {
            throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
        }
        List<String> requestedScacCodes = ScheduleSearchHelper.resolveRequestedScacCodes(resolvedQueryParams.get(ScheduleSearchRequiredCriteria.SCACS.getAttribute()));
        if (null != requestedScacCodes && !requestedScacCodes.isEmpty()) {
            List<CarrierData> carrierData = networkParticipantClient.getCarrierDataByScacs(requestedScacCodes);
            List<ServiceDiscoveryConfig> apiServices = new ArrayList<>();
            addSubscribedCarrierApis(carrierData, resolvedQueryParams, apiServices);
            if (!carrierData.isEmpty()) {
                addUnsubscribedCarrierApis(carrierData, resolvedQueryParams, apiServices);
            }
            return apiServices;
        } else {
            return null;
        }
    }
    
    private void addUnsubscribedCarrierApis(List<CarrierData> carrierData, Map<String, String> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
        if (null != carrierData && !carrierData.isEmpty() && null != apiServices) {
            ServiceDiscoveryConfig fallbackScheduleDataResource = serviceLocator.buildFallbackScheduleDataResource(carrierData, resolvedQueryParams);
            apiServices.add(fallbackScheduleDataResource);
        }
    }

    private void addSubscribedCarrierApis(List<CarrierData> carrierData, Map<String, String> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
        if (null != carrierData && !carrierData.isEmpty() && null != apiServices) {
            List<ServiceDiscoveryConfig> services = extractCarrierSubscribedResources(carrierData, resolvedQueryParams);
            apiServices.addAll(services);
        }
    }
    
    private List<ServiceDiscoveryConfig> extractCarrierSubscribedResources(List<CarrierData> carrierData, Map<String, String> resolvedQueryParams) {
        Map<String, ServiceDiscoveryConfig> subscribedCarrierResourcesMap = serviceLocator.buildSubscribedCarrierResourceMap();
        List<ServiceDiscoveryConfig> extractedCarrierSubscribedResources = new ArrayList<>();
        Iterator carrierDataIterator = carrierData.iterator();
        while (carrierDataIterator.hasNext()) {
            CarrierData cData = (CarrierData) carrierDataIterator.next();
            if (FunctionUtils.mapContainsKey(subscribedCarrierResourcesMap, cData.getCarrierId())) {
                ServiceDiscoveryConfig subscribedCarrierResource = subscribedCarrierResourcesMap.get(cData.getCarrierId());
                configureDynamicRequestProperties(subscribedCarrierResource, resolvedQueryParams, cData);
                extractedCarrierSubscribedResources.add(subscribedCarrierResource);
                carrierDataIterator.remove();
            }
        }
        return extractedCarrierSubscribedResources;
    }

    private void configureDynamicRequestProperties(ServiceDiscoveryConfig subscribedCarrierResource, Map<String, String> resolvedQueryParams, CarrierData cData) {
        String configuratorFunctionMapKey = subscribedCarrierResource.getOwner() + UNDERSCORE + subscribedCarrierResource.getType();
        if(!FunctionUtils.mapContainsKey(configuratorFunctionMap, configuratorFunctionMapKey)) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.API_REQUEST_CONFIGURATOR_NOT_AVAILABLE);
        }
        ApiRequestConfiguratorFunction apiRequestConfiguratorFunction = configuratorFunctionMap.get(configuratorFunctionMapKey);
        apiRequestConfiguratorFunction.accept(subscribedCarrierResource, resolvedQueryParams);
        buildCarrierScacCodeToIdMapping(subscribedCarrierResource, cData.getCarrierId(), cData.getScacCode());
    }
    
    private void buildCarrierScacCodeToIdMapping(ServiceDiscoveryConfig serviceDiscoveryConfig, String carrierId, String scacCode) {
        Map<String, String> scacCodeMap = new HashMap<>();
        scacCodeMap.put(carrierId, scacCode);
        serviceDiscoveryConfig.setScacCodeMapping(scacCodeMap);
    }
}
