package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ApiAggregationStrategy;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.enrichment.EnrichmentFunction;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;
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
                String owner = serviceDiscoveryConfig.getOwner();
                String enrichmentFunctionMapKey = ApiAggregationStrategy.
                        buildScheduleFunctionMapKey(owner);
                if (mapContainsKey(enrichmentFunctionMap, enrichmentFunctionMapKey)) {
                    EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(
                            enrichmentFunctionMapKey);
                    enrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
                } else {
                    log.error(
                            "enrichScheduleData() -> no function available to enrich schedule data for owner " +
                            owner);
                }
            }
        }
        return scheduleData;
    }
}
