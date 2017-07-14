package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Functional interface for consuming a schedule ServiceDiscoveryConfig and
 * applying the necessary mapping configuration from Inttra schedule request
 * parameters to api specific requirements
 *
 */
@FunctionalInterface
public interface ApiRequestConfiguratorFunction extends BiFunction<ServiceDiscoveryConfig, Map<String, Object>, List<ServiceDiscoveryConfig>> {

    @Override
    public List<ServiceDiscoveryConfig> apply(ServiceDiscoveryConfig serviceDiscoveryConfig, Map<String, Object> resolvedQueryParams);

}
