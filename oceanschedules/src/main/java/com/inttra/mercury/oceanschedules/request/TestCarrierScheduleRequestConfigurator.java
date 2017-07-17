package com.inttra.mercury.oceanschedules.request;

import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import java.util.Map;
import java.util.Set;

/**
 * Consumes a Test Carrier ServiceDiscoveryConfig for schedule data and applies
 * the necessary mapping configuration from Inttra schedule request parameters
 * to Test Carrier api specific requirements
 *
 */
public class TestCarrierScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    @Override
    public Set<ServiceDiscoveryConfig> apply(ServiceDiscoveryConfig serviceDiscoveryConfig, Map requestQueryParameters) {
        //test carrier used same query params
        serviceDiscoveryConfig.setQueryParams(requestQueryParameters);
        return Sets.newHashSet(serviceDiscoveryConfig);
    }

}
