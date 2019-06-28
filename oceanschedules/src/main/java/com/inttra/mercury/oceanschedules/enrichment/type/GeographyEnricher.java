package com.inttra.mercury.oceanschedules.enrichment.type;

import com.inttra.mercury.oceanschedules.enrichment.EnrichmentHelper;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;
import java.util.List;
import java.util.Map;

/**
 * This class holds common logic for enriching geography data for carrier schedules
 *
 */
public class GeographyEnricher {

    public static void applyGeographyEnrichment(List<Schedule> scheduleData,
            Map<String, Geography> unLocationCodeMap) {
        if (scheduleData != null && unLocationCodeMap != null) {
            scheduleData.forEach((Schedule schedule) -> {
                handleOriginDestinationEnrichment(unLocationCodeMap, schedule);
                List<TransportLeg> legs = schedule.getLegs();
                if (legs != null) {
                    legs.forEach((TransportLeg leg) -> {
                        handleDepartureArrivalEnrichment(unLocationCodeMap, leg);
                    });
                }
            });
        }
    }

    private static void handleOriginDestinationEnrichment(Map<String, Geography> unLocationCodeMap,
            Schedule schedule) {
        if (mapContainsKey(unLocationCodeMap, schedule.getOriginUnloc())) {
            EnrichmentHelper.applyOriginEnrichment(schedule, unLocationCodeMap.get(schedule.
                    getOriginUnloc()));
        }
        if (mapContainsKey(unLocationCodeMap, schedule.getDestinationUnloc())) {
            EnrichmentHelper.applyDestinationEnrichment(schedule, unLocationCodeMap.get(
                    schedule.getDestinationUnloc()));
        }
    }

    private static void handleDepartureArrivalEnrichment(Map<String, Geography> unLocationCodeMap,
            TransportLeg leg) {
        if (mapContainsKey(unLocationCodeMap, leg.getDepartureUnloc())) {
            EnrichmentHelper.applyDepartureEnrichment(leg, unLocationCodeMap.get(
                    leg.getDepartureUnloc()));
        }
        if (mapContainsKey(unLocationCodeMap, leg.getArrivalUnloc())) {
            EnrichmentHelper.applyArrivalEnrichment(leg, unLocationCodeMap.get(leg.
                    getArrivalUnloc()));
        }
    }
}
