package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import java.util.Map;

/**
 * Consumes a Hamburg Sud ServiceDiscoveryConfig for schedule data and applies
 * the necessary mapping configuration from Inttra schedule request parameters
 * to Hamburg Sud api specific requirements
 *
 */
public class HamburgSudScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    @Override
    public void accept(ServiceDiscoveryConfig serviceDiscoveryConfig, Map requestQueryParameters) {
        //TODO map to hamburg sud api requirements
        serviceDiscoveryConfig.setQueryParams(requestQueryParameters);
    }

}
