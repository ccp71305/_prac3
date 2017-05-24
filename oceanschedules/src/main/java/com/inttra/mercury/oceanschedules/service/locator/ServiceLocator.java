package com.inttra.mercury.oceanschedules.service.locator;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * handles resolution of serviceDiscoveryConfig objects used by service classes
 *
 */
public class ServiceLocator {

    private static final String SCHEDULE = "schedule";
    private static final String CARRIER_DATA = "carrier-data";
    private final List<ServiceDiscoveryConfig> inttraResources;
    private final List<ServiceDiscoveryConfig> allCarrierResources;

    @Inject
    public ServiceLocator(OceanSchedulesConfig config) {
        allCarrierResources = config.getServiceDiscovery().getCarrierResources();
        inttraResources = config.getServiceDiscovery().getInttraResources();
    }

    public ServiceDiscoveryConfig getInttraScheduleResource() {
        return inttraResources.stream().filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> SCHEDULE.equals(serviceDiscoveryConfig.getType())).findFirst().orElse(null);
    }

    public ServiceDiscoveryConfig getCarrierDataResource() {
        return inttraResources.stream().filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> CARRIER_DATA.equals(serviceDiscoveryConfig.getType())).findFirst().orElse(null);
    }

    public Map<String, ServiceDiscoveryConfig> buildSubscribedCarrierResourceMap() {
        final Map<String, ServiceDiscoveryConfig> allCarrierResourcesMap = new HashMap<>();
        if (null != allCarrierResources) {
            allCarrierResources.stream().forEach((ServiceDiscoveryConfig serviceDiscoveryRTO) -> {
                if (null != serviceDiscoveryRTO.getOwner()) {
                    allCarrierResourcesMap.put(serviceDiscoveryRTO.getOwner().toLowerCase(), serviceDiscoveryRTO);
                }
            });
        }
        return allCarrierResourcesMap;
    }
}
