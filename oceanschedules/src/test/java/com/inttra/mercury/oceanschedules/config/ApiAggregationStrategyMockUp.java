package com.inttra.mercury.oceanschedules.config;

import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import static com.inttra.mercury.oceanschedules.util.ResourceOwner.ALIANCA;
import static com.inttra.mercury.oceanschedules.util.ResourceOwner.CCNI;
import static com.inttra.mercury.oceanschedules.util.ResourceOwner.HAMBURG_SUD;
import static com.inttra.mercury.oceanschedules.util.ResourceOwner.INTTRA;
import java.util.HashMap;
import java.util.Map;
import mockit.Mock;
import mockit.MockUp;

/**
 * This class handles initialization of MockUps for the ApiAggregationStrategyTest class
 *
 */
public class ApiAggregationStrategyMockUp {

    public static final String INTTRA_ID = "0";
    public static final String HAMBURG_SUD_ID = "3";
    public static final String ALIANCA_ID = "9";
    public static final String CCNI_ID = "276";

    public ServiceLocator initializeServiceLocatorAllCarriersMockUp() {
        return new MockUp<ServiceLocator>() {
            @Mock
            Map<String, ServiceDiscoveryConfig> buildSubscribedCarrierResourceMap() {
                return new HashMap<String, ServiceDiscoveryConfig>() {
                    {
                        put(INTTRA_ID, getServiceDiscoveryObject(INTTRA_ID, INTTRA));
                        put(HAMBURG_SUD_ID, getServiceDiscoveryObject(HAMBURG_SUD_ID, HAMBURG_SUD));
                        put(ALIANCA_ID, getServiceDiscoveryObject(ALIANCA_ID, ALIANCA));
                        put(CCNI_ID, getServiceDiscoveryObject(CCNI_ID, CCNI));
                    }
                };
            }
        }.getMockInstance();
    }

    private ServiceDiscoveryConfig getServiceDiscoveryObject(String id,
            ResourceOwner resourceOwner) {
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setId(id);
        serviceDiscoveryConfig.setOwner(resourceOwner.getOwner());
        return serviceDiscoveryConfig;
    }
}
