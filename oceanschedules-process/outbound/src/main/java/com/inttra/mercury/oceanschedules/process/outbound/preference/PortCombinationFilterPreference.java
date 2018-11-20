package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_PORT_COMBINATIONS;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs by requested load and destination ports
 */
@Slf4j
public class PortCombinationFilterPreference implements ExportPreference<SparkPortPairSchedule, ScheduleExportSummary>, Serializable {

    private static final String EXPORT_PREFERENCE_NAME = OSOB_ACCEPT_PORT_COMBINATIONS.getName();
    private final ScheduleExportRequest scheduleExportRequest;
    private final LogContext logContext;
    private final Set<PortCombination> portCombinations;

    public PortCombinationFilterPreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        this.portCombinations = scheduleExportRequest.getIncludePortCombinations();
    }

    @Override
    public final Predicate<SparkPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<SparkPortPairSchedule>) (SparkPortPairSchedule schedulePortPair) -> checkScheduleHasRequestedPortPairs(schedulePortPair);
    }

    private boolean checkScheduleHasRequestedPortPairs(SparkPortPairSchedule schedulePortPair) {
        if (portCombinations == null) {
            return true;
        }
        String scac = schedulePortPair.getScacCode();
        String loadPortUnCode = schedulePortPair.getLoadPortUnLocCode();
        String destinationPortUnCode = schedulePortPair.getDestinationPortUnLocCode();
        try {
            if (portCombinations.stream().anyMatch((portCombination) ->
                    scac.equalsIgnoreCase(portCombination.getScac()) &&
                            loadPortUnCode.equalsIgnoreCase(portCombination.getLoadPortUnloc()) &&
                            destinationPortUnCode.equalsIgnoreCase(portCombination.getDestinationPortUnloc()))) {
                return true;
            }
        } catch (Exception e) {
            log.error(String.format("Failed with exception %s for schedule %s", e.getMessage(), schedulePortPair.toString()));
            return false;
        }
        reportFilteredSchedulePortPair(logContext, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
        return false;
    }

}
