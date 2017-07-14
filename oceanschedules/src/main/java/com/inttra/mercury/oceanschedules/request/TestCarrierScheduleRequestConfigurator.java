package com.inttra.mercury.oceanschedules.request;

import com.google.common.collect.Lists;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import java.util.List;
import java.util.Map;

/**
 * Consumes a Test Carrier ServiceDiscoveryConfig for schedule data and applies
 * the necessary mapping configuration from Inttra schedule request parameters
 * to Test Carrier api specific requirements
 *
 */
public class TestCarrierScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    @Override
    public List<ServiceDiscoveryConfig> apply(ServiceDiscoveryConfig serviceDiscoveryConfig, Map requestQueryParameters) {
        //test carrier used same query params
        serviceDiscoveryConfig.setQueryParams(requestQueryParameters);
        return Lists.newArrayList(serviceDiscoveryConfig);
    }

}
