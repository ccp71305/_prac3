package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ApiAggregationStrategy;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.enrichment.EnrichmentFunction;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * handles enrichment of aggregated schedule data
 *
 */
@Slf4j
public class EnrichmentService {

    private final Map<String, EnrichmentFunction> enrichmentFunctionMap;
    private final EnrichmentFunction inttraScheduleEnrichmentFunction;

    @Inject
    public EnrichmentService(ApiAggregationStrategy apiAggregationStrategy) {
        enrichmentFunctionMap = apiAggregationStrategy.getEnrichmentFunctionMap();
        inttraScheduleEnrichmentFunction = apiAggregationStrategy.
                getInttraScheduleEnrichmentFunction();
    }

    public List<Schedule> enrichScheduleData(ServiceDiscoveryConfig serviceDiscoveryConfig,
            List<Schedule> scheduleData) {
        if (serviceDiscoveryConfig != null && scheduleData != null && !scheduleData.isEmpty()) {
            if (serviceDiscoveryConfig.getOwner().equals(ResourceOwner.INTTRA.getOwner())) {
                inttraScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
            } else {
                String carrierId = serviceDiscoveryConfig.getId();
                String enrichmentFunctionMapKey = ApiAggregationStrategy.
                        buildScheduleFunctionMapKey(carrierId);
                if (FunctionUtils.mapContainsKey(enrichmentFunctionMap, enrichmentFunctionMapKey)) {
                    EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(
                            enrichmentFunctionMapKey);
                    enrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
                } else {
                    log.error(
                            "enrichScheduleData() -> no function available to enrich schedule data for " +
                            carrierId);
                }
            }
        }
        return scheduleData;
    }
}
