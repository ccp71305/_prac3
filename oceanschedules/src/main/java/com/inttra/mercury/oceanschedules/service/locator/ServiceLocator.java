package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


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
        Optional<ServiceDiscoveryConfig> inttraScheduleResource = inttraResources.stream().filter(e -> SCHEDULE.equals(e.getType())).findFirst();
        if(null != inttraScheduleResource) {
            return inttraScheduleResource.get();
        }
        return null;
    }
    
    public ServiceDiscoveryConfig getCarrierDataResource() {
        Optional<ServiceDiscoveryConfig> inttraCarrierDataResource = inttraResources.stream().filter(e -> CARRIER_DATA.equals(e.getType())).findFirst();
        if(null != inttraCarrierDataResource) {
            return inttraCarrierDataResource.get();
        }
        return null;
    }
    
    public Map<String, ServiceDiscoveryConfig> buildAllCarrierResourceMap() {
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
