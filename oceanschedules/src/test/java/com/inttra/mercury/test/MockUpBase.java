package com.inttra.mercury.test;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscovery;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.util.ScacCode;
import java.util.ArrayList;
import java.util.List;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;

/**
 * Base class for all classes implementing mock objects
 * 
 */
public class MockUpBase {
    
    public final static String DEFAULT_SERVICE_DISCOVERY_TYPE = "schedule";
    private final OceanSchedulesConfig config;
    private ServiceDiscoveryConfig inttraFallBackResource;
    
    public MockUpBase() {
        config = new OceanSchedulesConfig();
        ServiceDiscovery serviceDiscovery = new ServiceDiscovery();
        List<ServiceDiscoveryConfig> carrierResources = new ArrayList<>();
        List<ServiceDiscoveryConfig> inttraResources = new ArrayList<>();
        
        ServiceDiscoveryConfig carrierResource = new ServiceDiscoveryConfig();
        carrierResource.setType("schedule");
        carrierResource.setOwner(ScacCode.SCAC1001.getCode().toLowerCase());
        carrierResources.add(carrierResource);
        
        ServiceDiscoveryConfig inttraResource = new ServiceDiscoveryConfig();
        inttraResource.setType("schedule");
        inttraResources.add(inttraResource);
        
        serviceDiscovery.setCarrierResources(carrierResources);
        serviceDiscovery.setInttraResources(inttraResources);
        
        config.setServiceDiscovery(serviceDiscovery);
        
        config.getServiceDiscovery().getInttraResources().stream()
                .filter((ServiceDiscoveryConfig resource) -> (DEFAULT_SERVICE_DISCOVERY_TYPE.equals(inttraResource.getType())))
                .forEachOrdered((resource) -> {
                    inttraFallBackResource = resource;
        });
    }

    public OceanSchedulesConfig getConfig() {
        return config;
    }

    public ServiceDiscoveryConfig getInttraFallBackResource() {
        return inttraFallBackResource;
    }
    
    public MultivaluedMap<String, String> populateFilterMap() {
        MultivaluedMap<String, String> mvmap = new MultivaluedHashMap();
        mvmap.add("aaa", "zzz");
        mvmap.add("bbb", "yyy");
        mvmap.add("ccc", "xxx");
        return mvmap;
    }
}
