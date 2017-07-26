package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ApiAggregationStrategy;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.enrichment.EnrichmentFunction;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.SpecialCharacter;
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

    @Inject
    public EnrichmentService(ApiAggregationStrategy apiAggregationStrategy) {
        enrichmentFunctionMap = apiAggregationStrategy.getEnrichmentFunctionMap();
    }

    public List<Schedule> enrichScheduleData(ServiceDiscoveryConfig serviceDiscoveryConfig, List<Schedule> scheduleData, Map<String, Object> requestQueryParams) {
        if (serviceDiscoveryConfig != null && scheduleData != null && !scheduleData.isEmpty()) {
            String apiOwner = serviceDiscoveryConfig.getOwner();
            String enrichmentFunctionMapKey = apiOwner + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE;
            if (FunctionUtils.mapContainsKey(enrichmentFunctionMap, enrichmentFunctionMapKey)) {
                EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(enrichmentFunctionMapKey);
                enrichmentFunction.accept(scheduleData, requestQueryParams);
            } else {
                log.error("enrichScheduleData() -> no function available to enrich schedule data for " + apiOwner);
            }
        }
        return scheduleData;
    }
}
