package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;

/**
 * This class handles enrichment of elastic search schedule data
 */
@Slf4j
public class ElasticSearchScheduleEnrichmentFunction implements EnrichmentFunction {

    private final GeographyClient geographyClient;
    private final CutoffOffsetService cutoffOffsetService;

    public ElasticSearchScheduleEnrichmentFunction(GeographyClient geographyClient,
            CutoffOffsetService cutoffOffsetService) {
        this.geographyClient = geographyClient;
        this.cutoffOffsetService = cutoffOffsetService;
    }

    @Override
    public void accept(List<Schedule> scheduleData, ServiceDiscoveryConfig serviceDiscoveryConfig) {
        Set<String> unLocationCodes = EnrichmentHelper.extractScheduleUnLocCodes(scheduleData);
        unLocationCodes.addAll(EnrichmentHelper.extractTransportLegUnLocCodes(scheduleData));
        Map<String, Geography> unLocationCodeMap = EnrichmentHelper.setAlternateUnloc(
                geographyClient.buildGeographyMap(unLocationCodes), serviceDiscoveryConfig.
                getHandledRequestParameters());
        applyGeographyEnrichment(scheduleData, unLocationCodeMap);
        applyCutOffOffsetTerminal(scheduleData);
    }

    private void applyGeographyEnrichment(List<Schedule> scheduleData,
            Map<String, Geography> unLocationCodeMap) {
        if (scheduleData != null && unLocationCodeMap != null) {
            for (Schedule schedule : scheduleData) {
                if (FunctionUtils.mapContainsKey(unLocationCodeMap, schedule.getOriginUnloc())) {
                    EnrichmentHelper.applyOriginEnrichment(schedule, unLocationCodeMap.get(schedule.
                            getOriginUnloc()));
                }
                if (FunctionUtils.mapContainsKey(unLocationCodeMap, schedule.getDestinationUnloc())) {
                    EnrichmentHelper.applyDestinationEnrichment(schedule, unLocationCodeMap.get(
                            schedule.getDestinationUnloc()));
                }
                List<TransportLeg> legs = schedule.getLegs();
                if (legs != null) {
                    for (TransportLeg leg : legs) {
                        if (FunctionUtils.mapContainsKey(unLocationCodeMap, leg.getDepartureUnloc())) {
                            EnrichmentHelper.applyDepartureEnrichment(leg, unLocationCodeMap.get(
                                    leg.getDepartureUnloc()));
                        }
                        if (FunctionUtils.mapContainsKey(unLocationCodeMap, leg.getArrivalUnloc())) {
                            EnrichmentHelper.applyArrivalEnrichment(leg, unLocationCodeMap.get(leg.
                                    getArrivalUnloc()));
                        }
                    }
                }
            }
        }
    }

    private void applyCutOffOffsetTerminal(List<Schedule> scheduleData) {
        if (scheduleData != null) {
            for (Schedule schedule : scheduleData) {
                if (schedule != null) {
                    try {
                        Optional<CutoffOffset> cutoffOffsetOptional = cutoffOffsetService.
                                getByScacAndLocation(schedule.getScac(), schedule.getOriginUnloc());
                        cutoffOffsetOptional.ifPresent((CutoffOffset cutoffOffset) ->
                                setEstimatedTerminalCutoffOffset(schedule, cutoffOffset));
                    } catch (PersistenceException pe) {
                        log.error("Database connectivity error", pe);
                        return;
                    }
                }
            }
        }
    }

    private void setEstimatedTerminalCutoffOffset(Schedule schedule, CutoffOffset cutOffOffset) {
        schedule.setEstimatedTerminalCutoff(schedule.getOriginDepartureDate().minusDays(
                cutOffOffset.getTerminalCutoff()));
    }
}
