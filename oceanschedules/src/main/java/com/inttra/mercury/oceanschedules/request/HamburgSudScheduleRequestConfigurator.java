package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import java.util.Map;

/**
 *
 *
 */
public class HamburgSudScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    @Override
    public void accept(ServiceDiscoveryConfig serviceDiscoveryConfig, Map requestQueryParameters) {
        serviceDiscoveryConfig.setQueryParams(requestQueryParameters);
    }

}
