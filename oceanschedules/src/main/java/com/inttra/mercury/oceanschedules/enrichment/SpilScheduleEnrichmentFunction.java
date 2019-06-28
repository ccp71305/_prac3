package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.enrichment.type.CutoffOffsetTerminalEnricher;
import com.inttra.mercury.oceanschedules.enrichment.type.GeographyEnricher;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;

/**
 * This class handles enrichment of SPIL schedule data
 */
@Slf4j
public class SpilScheduleEnrichmentFunction implements EnrichmentFunction {

    private final GeographyClient geographyClient;
    private final CutoffOffsetService cutoffOffsetService;

    public SpilScheduleEnrichmentFunction(GeographyClient geographyClient,
            CutoffOffsetService cutoffOffsetService) {
        this.geographyClient = geographyClient;
        this.cutoffOffsetService = cutoffOffsetService;
    }

    @Override
    public void accept(List<Schedule> scheduleData, ServiceDiscoveryConfig serviceDiscoveryConfig) {
        Set<String> unLocationCodes = EnrichmentHelper.extractScheduleUnLocCodes(scheduleData);
        Map<String, Geography> unLocationCodeMap = EnrichmentHelper.setAlternateUnloc(
                geographyClient.buildGeographyMap(unLocationCodes), serviceDiscoveryConfig.
                getHandledRequestParameters());
        GeographyEnricher.applyGeographyEnrichment(scheduleData, unLocationCodeMap);
        if (scheduleData != null) {
            for (Schedule schedule : scheduleData) {
                if (schedule.getBkCutoff() != null) {
                    schedule.setTerminalCutoff(schedule.getBkCutoff());
                }
            }
        }
        CutoffOffsetTerminalEnricher.applyCutOffOffsetTerminal(cutoffOffsetService, scheduleData);
    }
}
