package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * This class handles enrichment of elastic search schedule data
 *
 */
public class ElasticSearchScheduleEnrichmentFunction implements EnrichmentFunction {

    private final GeographyClient geographyClient;

    public ElasticSearchScheduleEnrichmentFunction(GeographyClient geographyClient) {
        this.geographyClient = geographyClient;
    }

    @Override
    public void accept(List<Schedule> scheduleData, Map<String, Object> requestQueryParams) {
        Set<String> unLocationCodes = EnrichmentHelper.extractScheduleUnLocCodes(scheduleData);
        Map<String, Geography> unLocationCodeMap = geographyClient.buildGeographyMap(unLocationCodes);
        applyGeographyEnrichment(scheduleData, unLocationCodeMap);
    }

    private void applyGeographyEnrichment(List<Schedule> scheduleData, Map<String, Geography> unLocationCodeMap) {
        if (scheduleData != null && unLocationCodeMap != null) {
            scheduleData.stream()
                    .forEach((Schedule schedule) -> {
                        if (FunctionUtils.mapContainsKey(unLocationCodeMap, schedule.getOriginUnloc())) {
                            EnrichmentHelper.applyOriginEnrichment(schedule, unLocationCodeMap.get(schedule.getOriginUnloc()));
                        }
                        if (FunctionUtils.mapContainsKey(unLocationCodeMap, schedule.getDestinationUnloc())) {
                            EnrichmentHelper.applyDestinationEnrichment(schedule, unLocationCodeMap.get(schedule.getDestinationUnloc()));
                        }
                    });
        }
    }
}
