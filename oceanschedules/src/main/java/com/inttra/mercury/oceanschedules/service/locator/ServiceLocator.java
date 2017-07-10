package com.inttra.mercury.oceanschedules.service.locator;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * handles resolution of serviceDiscoveryConfig objects used by service classes
 *
 */
public class ServiceLocator {

    public static final String SCHEDULE = "schedule";
    private static final String GEOGRAPHY = "geography-by-code";
    private static final String CARRIER_DATA = "carrier-data";
    private static final String INTTRA_OAUTH = "inttra-oauth";
    private final List<ServiceDiscoveryConfig> inttraResources;
    private final List<ServiceDiscoveryConfig> allCarrierResources;
    private final Map<String, String> unlocCodeToPortGroupMapping;
    private final int maxScheduleQueryResultSize;

    @Inject
    public ServiceLocator(OceanSchedulesConfig config) {
        allCarrierResources = config.getServiceDiscovery().getCarrierResources();
        inttraResources = config.getServiceDiscovery().getInttraResources();
        unlocCodeToPortGroupMapping = config.getSurroundingPortMapping();
        maxScheduleQueryResultSize = config.getApiBehavior().getMaxScheduleQueryResultSize();
    }

    public ServiceDiscoveryConfig getGeographyResource() {
        return inttraResources.stream()
                .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> GEOGRAPHY.equals(serviceDiscoveryConfig.getType()))
                .map(this::buildNewServiceDiscoveryConfig).findFirst().orElse(null);
    }

    /**
     * extracts the inttra elastic-search schedule data resource configuration
     *
     * @return a ServiceDiscoveryConfig object containing the inttra
     * elastic-search schedule data configuration
     */
    public ServiceDiscoveryConfig getInttraScheduleResource() {
        return inttraResources.stream()
                .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> SCHEDULE.equals(serviceDiscoveryConfig.getType()))
                .map(this::buildNewServiceDiscoveryConfig).findFirst().orElse(null);
    }

    /**
     * extracts the inttra carrier data resource configuration
     *
     * @return a ServiceDiscoveryConfig object containing the inttra carrier
     * data configuration
     */
    public ServiceDiscoveryConfig getCarrierDataResource() {
        return inttraResources.stream()
                .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> CARRIER_DATA.equals(serviceDiscoveryConfig.getType()))
                .map(this::buildNewServiceDiscoveryConfig).findFirst().orElse(null);
    }
    
    /**
     * extracts the inttra oauth resource configuration
     *
     * @return a ServiceDiscoveryConfig object containing the inttra oauth
     * data configuration
     */
    public ServiceDiscoveryConfig getInttraOAuthResource() {
        return inttraResources.stream()
                .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> INTTRA_OAUTH.equals(serviceDiscoveryConfig.getType()))
                .map(this::buildNewServiceDiscoveryConfig).findFirst().orElse(null);
    }

    /**
     *
     * @return a map of ServiceDiscoveryConfig objects
     */
    public Map<String, ServiceDiscoveryConfig> buildSubscribedCarrierResourceMap() {
        Map<String, ServiceDiscoveryConfig> allCarrierResourcesMap = null;
        if (null != allCarrierResources) {
            allCarrierResourcesMap = allCarrierResources.stream()
                    .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> null != serviceDiscoveryConfig.getOwner())
                    .map(this::buildNewServiceDiscoveryConfig)
                    .collect(Collectors.toMap((ServiceDiscoveryConfig serviceDiscoveryConfig) -> serviceDiscoveryConfig.getOwner(),
                            (ServiceDiscoveryConfig serviceDiscoveryConfig) -> serviceDiscoveryConfig));
        }
        return allCarrierResourcesMap;
    }

    public ServiceDiscoveryConfig buildFallbackScheduleDataResource(List<CarrierData> carrierData, Map<String, String> queryParams) {
        ServiceDiscoveryConfig inttraFallbackResource = getInttraScheduleResource();
        if (null == inttraFallbackResource) {
            return null;
        } else {
            ServiceDiscoveryConfig unsubscribedFallbackResource = buildNewServiceDiscoveryConfig(inttraFallbackResource);
            Map<String, String> scacCodeMap = carrierData.stream()
                    .collect(Collectors.toMap((CarrierData cData) -> cData.getCarrierId(), (CarrierData cData) -> cData.getScacCode()));
            Set<String> carrierIds = scacCodeMap.keySet();
            unsubscribedFallbackResource.setPayload(ScheduleSearchHelper.buildInternalScheduleSearchPayload(carrierIds, queryParams, maxScheduleQueryResultSize));
            unsubscribedFallbackResource.setScacCodeMapping(scacCodeMap);
            return unsubscribedFallbackResource;
        }
    }

    public ServiceDiscoveryConfig buildFallbackScheduleDataResource(Set<String> carrierIds, Map<String, String> scacCodeMap, Map<String, String> queryParams) {
        ServiceDiscoveryConfig inttraFallbackResource = getInttraScheduleResource();
        if (null == inttraFallbackResource) {
            return null;
        } else {
            ServiceDiscoveryConfig unsubscribedFallbackResource = buildNewServiceDiscoveryConfig(inttraFallbackResource);
            unsubscribedFallbackResource.setPayload(ScheduleSearchHelper.buildInternalScheduleSearchPayload(carrierIds, queryParams, maxScheduleQueryResultSize));
            unsubscribedFallbackResource.setScacCodeMapping(scacCodeMap);
            return unsubscribedFallbackResource;
        }
    }

    private ServiceDiscoveryConfig buildNewServiceDiscoveryConfig(ServiceDiscoveryConfig fromServiceDiscoveryConfig) {
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setType(fromServiceDiscoveryConfig.getType());
        serviceDiscoveryConfig.setOwner(fromServiceDiscoveryConfig.getOwner());
        serviceDiscoveryConfig.setBaseUri(fromServiceDiscoveryConfig.getBaseUri());
        serviceDiscoveryConfig.setDomain(fromServiceDiscoveryConfig.getDomain());
        serviceDiscoveryConfig.setMethod(fromServiceDiscoveryConfig.getMethod());
        serviceDiscoveryConfig.setPath(fromServiceDiscoveryConfig.getPath());
        serviceDiscoveryConfig.setPort(fromServiceDiscoveryConfig.getPort());
        serviceDiscoveryConfig.setProtocol(fromServiceDiscoveryConfig.getProtocol());
        serviceDiscoveryConfig.setPayload(fromServiceDiscoveryConfig.getPayload());
        serviceDiscoveryConfig.setQueryParams(fromServiceDiscoveryConfig.getQueryParams());
        serviceDiscoveryConfig.setHeaders(fromServiceDiscoveryConfig.getHeaders());
        serviceDiscoveryConfig.setAuthorizationRequired(fromServiceDiscoveryConfig.isAuthorizationRequired());
        return serviceDiscoveryConfig;
    }

    public String getNearbyPorts(String unLocationCodePort) {
        if (FunctionUtils.mapContainsKey(unlocCodeToPortGroupMapping, unLocationCodePort)) {
            String portGroup = unlocCodeToPortGroupMapping.get(unLocationCodePort);
            return unlocCodeToPortGroupMapping.keySet().stream()
                    .filter((String key) -> portGroup.equals(unlocCodeToPortGroupMapping.get(key)))
                    .collect(Collectors.joining(","));
        } else {
            return unLocationCodePort;
        }
    }
}
