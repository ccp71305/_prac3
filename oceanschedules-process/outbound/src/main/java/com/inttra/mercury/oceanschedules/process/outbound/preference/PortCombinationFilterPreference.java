package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
import java.util.Set;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs by requested load and destination ports
 *
 */
public class PortCombinationFilterPreference implements
        ExportPreference<SchedulePortPair, ScheduleExportSummary> {

    private static final String EXPORT_PREFERENCE_NAME = PortCombinationFilterPreference.class.getSimpleName();
    private final ScheduleExportSummary scheduleExportSummary;
    private final Set<PortCombination> portCombinations;

    public PortCombinationFilterPreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportSummary = scheduleExportSummary;
        this.portCombinations = scheduleExportSummary.getIncludePortCombinations();
    }

    @Override
    public final Predicate<SchedulePortPair> getExportPreferenceFilter() {
        return (SchedulePortPair schedulePortPair) -> checkScheduleHasRequestedPortPairs(schedulePortPair);
    }

    private boolean checkScheduleHasRequestedPortPairs(SchedulePortPair schedulePortPair) {
        if (portCombinations == null) {
            return true;
        }
        String loadPortUnCode = schedulePortPair.getLoadPortUnCode();
        String destinationPortUnCode = schedulePortPair.getDestinationPortUnCode();
        if (loadPortUnCode != null && destinationPortUnCode != null) {
            if (portCombinations.stream().anyMatch((portCombination) ->
                    loadPortUnCode.equalsIgnoreCase(portCombination.getLoadPortUnloc()) &&
                    destinationPortUnCode.equalsIgnoreCase(portCombination.getDestinationPortUnloc()))) {
                return true;
            }
        }
        reportFilteredSchedulePortPair(scheduleExportSummary, EXPORT_PREFERENCE_NAME, schedulePortPair.getId());
        return false;
    }

}
