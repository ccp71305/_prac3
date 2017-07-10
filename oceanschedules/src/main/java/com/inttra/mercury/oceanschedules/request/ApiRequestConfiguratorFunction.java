package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 *
 *
 */
@FunctionalInterface
public interface ApiRequestConfiguratorFunction extends BiConsumer<ServiceDiscoveryConfig, Map<String, String>> {

    @Override
    public void accept(ServiceDiscoveryConfig subscribedCarrierResource, Map resolvedQueryParams);

}
