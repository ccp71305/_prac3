package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * Functional interface for consuming a schedule ServiceDiscoveryConfig and
 * applying the necessary mapping configuration from Inttra schedule request
 * parameters to api specific requirements
 *
 */
@FunctionalInterface
public interface ApiRequestConfiguratorFunction extends BiFunction<ServiceDiscoveryConfig, Map<String, Object>, Set<ServiceDiscoveryConfig>> {

    @Override
    public Set<ServiceDiscoveryConfig> apply(ServiceDiscoveryConfig serviceDiscoveryConfig, Map<String, Object> resolvedQueryParams);

}
