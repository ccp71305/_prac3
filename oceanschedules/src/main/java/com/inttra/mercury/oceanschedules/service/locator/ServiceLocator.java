package com.inttra.mercury.oceanschedules.service.locator;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.util.ResourceType;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * handles resolution of serviceDiscoveryConfig objects used by service classes
 *
 */
public class ServiceLocator {

    public static final String SCHEDULE = ResourceType.SCHEDULE.getType();
    private static final String GEOGRAPHY = ResourceType.GEOGRAPHY_BY_CODE.getType();
    private static final String CARRIER_DATA = ResourceType.CARRIER_DATA.getType();
    private static final String INTTRA_OAUTH = ResourceType.INTTRA_OAUTH.getType();
    private final List<ServiceDiscoveryConfig> inttraResources;
    private final List<ServiceDiscoveryConfig> allCarrierResources;
    private final List<ServiceDiscoveryConfig> elasticCarrierResources;
    private final Map<String, String> unlocCodeToPortGroupMapping;
    private final int maxInttraScheduleQueryResultSize;

    @Inject
    public ServiceLocator(OceanSchedulesConfig config) {
        allCarrierResources = config.getServiceDiscovery().getCarrierResources();
        inttraResources = config.getServiceDiscovery().getInttraResources();
        elasticCarrierResources = config.getServiceDiscovery().getElasticCarrierResources();
        unlocCodeToPortGroupMapping = config.getSurroundingPortMapping();
        maxInttraScheduleQueryResultSize = config.getApiBehavior().getMaxScheduleQueryResultSize();
    }

    public ServiceDiscoveryConfig getGeographyResource() {
        return inttraResources.stream()
                .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> GEOGRAPHY.equals(
                        serviceDiscoveryConfig.getType()))
                .map(this::buildNewServiceDiscoveryConfig).findFirst().orElse(null);
    }

    /**
     * extracts the inttra elastic-search schedule data resource configuration
     *
     * @return a ServiceDiscoveryConfig object containing the inttra elastic-search schedule data
     * configuration
     */
    public ServiceDiscoveryConfig getInttraScheduleResource() {
        return inttraResources.stream()
                .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> SCHEDULE.equals(
                        serviceDiscoveryConfig.getType()))
                .map(this::buildNewServiceDiscoveryConfig).findFirst().orElse(null);
    }

    public ServiceDiscoveryConfig getElasticCarrierResource() {
        return elasticCarrierResources.stream()
                .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> SCHEDULE.equals(
                        serviceDiscoveryConfig.getType()))
                .map(this::buildNewServiceDiscoveryConfig).findFirst().orElse(null);
    }

    /**
     * extracts the inttra carrier data resource configuration
     *
     * @return a ServiceDiscoveryConfig object containing the inttra carrier data configuration
     */
    public ServiceDiscoveryConfig getCarrierDataResource() {
        return inttraResources.stream()
                .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> CARRIER_DATA.equals(
                        serviceDiscoveryConfig.getType()))
                .map(this::buildNewServiceDiscoveryConfig).findFirst().orElse(null);
    }

    /**
     * extracts the inttra oauth resource configuration
     *
     * @return a ServiceDiscoveryConfig object containing the inttra oauth data configuration
     */
    public ServiceDiscoveryConfig getInttraOAuthResource() {
        return inttraResources.stream()
                .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) -> INTTRA_OAUTH.equals(
                        serviceDiscoveryConfig.getType()))
                .map(this::buildNewServiceDiscoveryConfig).findFirst().orElse(null);
    }

    /**
     * Returns a map of ServiceDiscoveryConfig objects with the carrierId as the key
     *
     * @return a map of ServiceDiscoveryConfig objects
     */
    public Map<String, ServiceDiscoveryConfig> buildSubscribedCarrierResourceMap() {
        Map<String, ServiceDiscoveryConfig> allCarrierResourcesMap = null;
        if (null != allCarrierResources) {
            allCarrierResourcesMap = allCarrierResources.stream()
                    .filter((ServiceDiscoveryConfig serviceDiscoveryConfig) ->
                            serviceDiscoveryConfig.getOwner() != null && serviceDiscoveryConfig.
                            getId() != null)
                    .map(this::buildNewServiceDiscoveryConfig)
                    .collect(Collectors.toMap((ServiceDiscoveryConfig serviceDiscoveryConfig) ->
                            serviceDiscoveryConfig.getId(),
                            (ServiceDiscoveryConfig serviceDiscoveryConfig) ->
                            serviceDiscoveryConfig));
        }
        return allCarrierResourcesMap;
    }

    private ServiceDiscoveryConfig buildNewServiceDiscoveryConfig(
            ServiceDiscoveryConfig fromServiceDiscoveryConfig) {
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setType(fromServiceDiscoveryConfig.getType());
        serviceDiscoveryConfig.setId(fromServiceDiscoveryConfig.getId());
        serviceDiscoveryConfig.setOwner(fromServiceDiscoveryConfig.getOwner());
        serviceDiscoveryConfig.setBaseUri(fromServiceDiscoveryConfig.getBaseUri());
        serviceDiscoveryConfig.setDomain(fromServiceDiscoveryConfig.getDomain());
        serviceDiscoveryConfig.setMethod(fromServiceDiscoveryConfig.getMethod());
        serviceDiscoveryConfig.setPath(fromServiceDiscoveryConfig.getPath());
        serviceDiscoveryConfig.setPort(fromServiceDiscoveryConfig.getPort());
        serviceDiscoveryConfig.setProtocol(fromServiceDiscoveryConfig.getProtocol());
        serviceDiscoveryConfig.setPayload(fromServiceDiscoveryConfig.getPayload());
        serviceDiscoveryConfig.setQueryParams(fromServiceDiscoveryConfig.getQueryParams());
        serviceDiscoveryConfig.setHeaders(fromServiceDiscoveryConfig.getHeaders());
        serviceDiscoveryConfig.setAuthorizationRequired(fromServiceDiscoveryConfig.
                isAuthorizationRequired());
        return serviceDiscoveryConfig;
    }

    public String getNearbyPorts(String unLocationCodePort) {
        if (mapContainsKey(unlocCodeToPortGroupMapping, unLocationCodePort)) {
            String portGroup = unlocCodeToPortGroupMapping.get(unLocationCodePort);
            return unlocCodeToPortGroupMapping.keySet().stream()
                    .filter((String key) -> portGroup.equals(unlocCodeToPortGroupMapping.get(key))).
                    collect(Collectors.joining(","));
        } else {
            return unLocationCodePort;
        }
    }

    public Set<String> getNearbyPortsAsSet(String unLocationCodePort) {
        Set<String> unlocs = new HashSet();
        if (mapContainsKey(unlocCodeToPortGroupMapping, unLocationCodePort)) {
            String portGroup = unlocCodeToPortGroupMapping.get(unLocationCodePort);
            for (String unloc : unlocCodeToPortGroupMapping.keySet()) {
                if (portGroup.equalsIgnoreCase(unlocCodeToPortGroupMapping.get(unloc))) {
                    unlocs.add(unloc);
                }
            }
        }
        return unlocs;
    }

    public int getMaxInttraScheduleQueryResultSize() {
        return maxInttraScheduleQueryResultSize;
    }

}
