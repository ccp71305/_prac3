package com.inttra.mercury.oceanschedules.config;

import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import static com.inttra.mercury.oceanschedules.util.ResourceOwner.ALIANCA;
import static com.inttra.mercury.oceanschedules.util.ResourceOwner.CCNI;
import static com.inttra.mercury.oceanschedules.util.ResourceOwner.HAMBURG_SUD;
import static com.inttra.mercury.oceanschedules.util.ResourceOwner.INTTRA;
import static com.inttra.mercury.oceanschedules.util.ResourceOwner.WECC_LINES;
import java.util.HashMap;
import java.util.Map;
import mockit.Mock;
import mockit.MockUp;

/**
 * This class handles initialization of MockUps for the ApiAggregationStrategyTest class
 *
 */
public class ApiAggregationStrategyMockUp {

    public static final String INTTRA_OWNER = "inttra";
    public static final String HAMBURG_SUD_OWNER = "sudu";
    public static final String ALIANCA_OWNER = "anrm";
    public static final String CCNI_OWNER = "ccnr";
    public static final String WECC_LINES_OWNER = "wecc";
    public static final String SPIL_OWNER = "spil";

    public ServiceLocator initializeServiceLocatorAllCarriersMockUp() {
        return new MockUp<ServiceLocator>() {
            @Mock
            Map<String, ServiceDiscoveryConfig> buildSubscribedCarrierResourceMap() {
                return new HashMap<String, ServiceDiscoveryConfig>() {
                    {
                        put(INTTRA_OWNER, getServiceDiscoveryObject(INTTRA_OWNER, INTTRA));
                        put(HAMBURG_SUD_OWNER, getServiceDiscoveryObject(HAMBURG_SUD_OWNER,
                                HAMBURG_SUD));
                        put(ALIANCA_OWNER, getServiceDiscoveryObject(ALIANCA_OWNER, ALIANCA));
                        put(CCNI_OWNER, getServiceDiscoveryObject(CCNI_OWNER, CCNI));
                        put(WECC_LINES_OWNER, getServiceDiscoveryObject(WECC_LINES_OWNER,
                                WECC_LINES));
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
