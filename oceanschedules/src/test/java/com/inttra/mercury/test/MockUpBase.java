package com.inttra.mercury.test;

import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscovery;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ScacCode;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchCriteria;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;

/**
 * Base class for all classes implementing mock objects
 * 
 */
public class MockUpBase {
    
    private static final String INTTRA_OWNER = "inttra";
    private final OceanSchedulesConfig config;
    private final ServiceDiscoveryConfig inttraFallBackResource;
    private final ServiceLocator serviceLocator;
    private final List<CarrierData> carrierDataList;
    
    public MockUpBase() {
        config = new OceanSchedulesConfig();
        ServiceDiscovery serviceDiscovery = new ServiceDiscovery();
        List<ServiceDiscoveryConfig> carrierResources = new ArrayList<>();
        List<ServiceDiscoveryConfig> inttraResources = new ArrayList<>();
        
        ServiceDiscoveryConfig carrierResource = new ServiceDiscoveryConfig();
        carrierResource.setType("schedule");
        carrierResource.setOwner(ScacCode.SCAC1001.getCode().toLowerCase());
        carrierResources.add(carrierResource);
        
        ServiceDiscoveryConfig inttraScheduleResource = new ServiceDiscoveryConfig();
        inttraScheduleResource.setOwner("inttra");
        inttraResources.add(inttraScheduleResource);
        
        serviceDiscovery.setCarrierResources(carrierResources);
        serviceDiscovery.setInttraResources(inttraResources);
        
        config.setServiceDiscovery(serviceDiscovery);
        
        inttraFallBackResource = inttraScheduleResource;
        
        serviceLocator = new ServiceLocator(config);
        
        carrierDataList = new ArrayList<>();
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("myCarrierId");
        carrierDataList.add(carrierData);
    }

    public String getINTTRA_OWNER() {
        return INTTRA_OWNER;
    }

    public OceanSchedulesConfig getConfig() {
        return config;
    }

    public ServiceDiscoveryConfig getInttraFallBackResource() {
        return inttraFallBackResource;
    }
    
    public MultivaluedMap<String, String> populateRequiredQueryParams() {
        MultivaluedMap<String, String> mvmap = new MultivaluedHashMap();
        mvmap.add(ScheduleSearchCriteria.SCAC.getAttribute(), "scac1001");
        mvmap.add(ScheduleSearchCriteria.DATE.getAttribute(), "someDate");
        mvmap.add(ScheduleSearchCriteria.DATE_TYPE.getAttribute(), "someDateType");
        mvmap.add(ScheduleSearchCriteria.DURATION.getAttribute(), "5");
        mvmap.add(ScheduleSearchCriteria.ORIGIN_PORT.getAttribute(), "someOriginPort");
        mvmap.add(ScheduleSearchCriteria.DEST_PORT.getAttribute(), "someDestPort");
        return mvmap;
    }
    
    public Map<String, String> populateDummyQueryParams() {
        Map<String, String> map = new HashMap<>();
        map.put("aaa", "zzz");
        map.put("bbb", "yyy");
        map.put("ccc", "xxx");
        return map;
    }

    public ServiceLocator getServiceLocator() {
        return serviceLocator;
    }

    public List<CarrierData> getCarrierDataList() {
        return carrierDataList;
    }
    
}
