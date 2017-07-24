package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.enrichment.ElasticSearchScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.EnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.HamburgSudScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.enrichment.TestCarrierScheduleEnrichmentFunction;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.SpecialCharacter;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;

/**
 * handles enrichment of aggregated schedule data
 *
 */
@Slf4j
public class EnrichmentService {

    private Map<String, EnrichmentFunction> enrichmentFunctionMap;

    @Inject
    public EnrichmentService(GeographyClient geographyClient) {
        initializeEnrichmentFunctionMap(geographyClient);
    }

    private void initializeEnrichmentFunctionMap(GeographyClient geographyClient) {
        enrichmentFunctionMap = new HashMap<>();
        enrichmentFunctionMap.put(ResourceOwner.INTTRA.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new ElasticSearchScheduleEnrichmentFunction(geographyClient));
        enrichmentFunctionMap.put(ResourceOwner.HAMBURG_SUD.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new HamburgSudScheduleEnrichmentFunction(geographyClient));
        enrichmentFunctionMap.put(ResourceOwner.ALIANCA.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new HamburgSudScheduleEnrichmentFunction(geographyClient));
        enrichmentFunctionMap.put(ResourceOwner.CCNI.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new HamburgSudScheduleEnrichmentFunction(geographyClient));
        enrichmentFunctionMap.put(ResourceOwner.TEST_CARRIER.getOwner() + SpecialCharacter.UNDERSCORE.getCharacter() + ServiceLocator.SCHEDULE, new TestCarrierScheduleEnrichmentFunction());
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
