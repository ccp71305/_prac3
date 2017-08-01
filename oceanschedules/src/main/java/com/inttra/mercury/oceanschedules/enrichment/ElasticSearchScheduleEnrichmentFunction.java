package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;

import java.io.IOException;
import java.util.*;

/**
 * This class handles enrichment of elastic search schedule data
 */
public class ElasticSearchScheduleEnrichmentFunction implements EnrichmentFunction {

    private final GeographyClient geographyClient;
    private final CutoffOffsetService cutoffOffsetService;

    public ElasticSearchScheduleEnrichmentFunction(GeographyClient geographyClient, CutoffOffsetService cutoffOffsetService) {
        this.geographyClient = geographyClient;
        this.cutoffOffsetService = cutoffOffsetService;
    }

    @Override
    public void accept(List<Schedule> scheduleData, Map<String, Object> requestQueryParams) {
        Set<String> unLocationCodes = EnrichmentHelper.extractScheduleUnLocCodes(scheduleData);
        Map<String, Geography> unLocationCodeMap = geographyClient.buildGeographyMap(unLocationCodes);
        applyGeographyEnrichment(scheduleData, unLocationCodeMap);
        applyCutOffOffsetTerminal(scheduleData);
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

    private void applyCutOffOffsetTerminal(List<Schedule> scheduleData) {
        if (scheduleData != null) {
            scheduleData.stream().filter(Objects::nonNull).parallel()
                    .forEach((Schedule schedule) -> {
                        try {
                            Optional<CutoffOffset> cutoffOffset = cutoffOffsetService.getByScacAndLocation(schedule.getScac(), schedule.getOriginUnloc());
                            if (cutoffOffset.isPresent()) {
                                setTerminalCutOffOffset(schedule, cutoffOffset.get());
                            }
                        } catch (IOException ie) {
                            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.TERMINAL_CUT_OFF_RETRIEVAL_FAILURE);
                        }
        });
        }
    }

    private void setTerminalCutOffOffset(Schedule scheduleData, CutoffOffset cutOffOffset) {
        scheduleData.setTerminalCutoff(scheduleData.getOriginDepartureDate().minusDays(cutOffOffset.getTerminalCutoff()));
    }
}