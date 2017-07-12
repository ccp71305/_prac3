package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Functional interface for consuming a schedule ServiceDiscoveryConfig and
 * applying the necessary mapping configuration from Inttra schedule request
 * parameters to api specific requirements
 *
 */
@FunctionalInterface
public interface ApiRequestConfiguratorFunction extends BiConsumer<ServiceDiscoveryConfig, Map<String, Object>> {

    @Override
    public void accept(ServiceDiscoveryConfig serviceDiscoveryConfig, Map<String, Object> resolvedQueryParams);

}
