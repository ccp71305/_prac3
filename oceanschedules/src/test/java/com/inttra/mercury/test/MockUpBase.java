package com.inttra.mercury.test;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.ServiceDiscovery;
import com.inttra.mercury.model.ServiceDiscoveryConfig;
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
    
    private final String DEFAULT_SERVICE_DISCOVERY_TYPE = "edi_schedule_data";
    private final ApplicationConfiguration config;
    private ServiceDiscoveryConfig inttraFallBackResource;
    
    public MockUpBase() {
        config = new ApplicationConfiguration();
        ServiceDiscovery serviceDiscovery = new ServiceDiscovery();
        List<ServiceDiscoveryConfig> carrierResources = new ArrayList<>();
        List<ServiceDiscoveryConfig> inttraResources = new ArrayList<>();
        
        ServiceDiscoveryConfig carrierResource = new ServiceDiscoveryConfig();
        carrierResource.setType("schedule");
        carrierResource.setScac(ScacCode.SCAC1001.getCode().toLowerCase());
        carrierResources.add(carrierResource);
        
        ServiceDiscoveryConfig inttraResource = new ServiceDiscoveryConfig();
        inttraResource.setType("edi_schedule_data");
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

    public String getDEFAULT_SERVICE_DISCOVERY_TYPE() {
        return DEFAULT_SERVICE_DISCOVERY_TYPE;
    }

    public ApplicationConfiguration getConfig() {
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
