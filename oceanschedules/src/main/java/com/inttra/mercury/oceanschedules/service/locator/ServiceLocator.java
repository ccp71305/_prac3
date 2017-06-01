package com.inttra.mercury.oceanschedules.service.locator;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * handles resolution of serviceDiscoveryConfig objects used by service classes
 *
 */
public class ServiceLocator {

    private static final String SCHEDULE = "schedule";
    private static final String GEOGRAPHY = "geography-by-code";
    private static final String CARRIER_DATA = "carrier-data";
    private final List<ServiceDiscoveryConfig> inttraResources;
    private final List<ServiceDiscoveryConfig> allCarrierResources;

    @Inject
    public ServiceLocator(OceanSchedulesConfig config) {
        allCarrierResources = config.getServiceDiscovery().getCarrierResources();
        inttraResources = config.getServiceDiscovery().getInttraResources();
    }

    public ServiceDiscoveryConfig getGeographyResource() {
        return inttraResources.stream().filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> GEOGRAPHY.equals(serviceDiscoveryConfig.getType())).findFirst().orElse(null);
    }

    public ServiceDiscoveryConfig getInttraScheduleResource() {
        return inttraResources.stream().filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> SCHEDULE.equals(serviceDiscoveryConfig.getType())).findFirst().orElse(null);
    }

    public ServiceDiscoveryConfig getCarrierDataResource() {
        return inttraResources.stream().filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> CARRIER_DATA.equals(serviceDiscoveryConfig.getType())).findFirst().orElse(null);
    }

    public Map<String, ServiceDiscoveryConfig> buildSubscribedCarrierResourceMap() {
        Map<String, ServiceDiscoveryConfig> allCarrierResourcesMap = null;
        if (null != allCarrierResources) {
            allCarrierResourcesMap = allCarrierResources.stream()
                    .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> null != serviceDiscoveryConfig.getOwner())
                    .collect(Collectors.toMap((ServiceDiscoveryConfig serviceDiscoveryConfig) -> serviceDiscoveryConfig.getOwner(),
                            (ServiceDiscoveryConfig serviceDiscoveryConfig) -> serviceDiscoveryConfig));
        }
        return allCarrierResourcesMap;
    }

    public ServiceDiscoveryConfig buildFallbackScheduleDataResource(Set<String> carrierIds, Map<String, String> queryParams) {
        ServiceDiscoveryConfig inttraFallbackResource = getInttraScheduleResource();
        if (null == inttraFallbackResource) {
            return null;
        } else {
            ServiceDiscoveryConfig unsubscribedFallbackResource = new ServiceDiscoveryConfig();
            unsubscribedFallbackResource.setType(inttraFallbackResource.getType());
            unsubscribedFallbackResource.setOwner(inttraFallbackResource.getOwner());
            unsubscribedFallbackResource.setBaseUri(inttraFallbackResource.getBaseUri());
            unsubscribedFallbackResource.setDomain(inttraFallbackResource.getDomain());
            unsubscribedFallbackResource.setMethod(inttraFallbackResource.getMethod());
            unsubscribedFallbackResource.setPath(inttraFallbackResource.getPath());
            unsubscribedFallbackResource.setPort(inttraFallbackResource.getPort());
            unsubscribedFallbackResource.setProtocol(inttraFallbackResource.getProtocol());
            unsubscribedFallbackResource.setPayload(ScheduleSearchHelper.buildInternalScheduleSearchPayload(carrierIds, queryParams));
            return unsubscribedFallbackResource;
        }
    }
}
