package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.util.Set;
import java.util.function.Predicate;

public class PortTypePreference implements ExportPreference<DeltaPortPairSchedule, ScheduleExportSummary>, Serializable {
    private static final String EXPORT_PREFERENCE_NAME = "Port Type Filter";
    private final Set<String> includedLoadPortTypes;
    private final Set<String> includedDestinationPortTypes;
    private final LogContext logContext;

    public PortTypePreference(ScheduleExportSummary scheduleExportSummary) {
        ScheduleExportRequest  scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        this.includedLoadPortTypes = scheduleExportRequest.getIncludedLoadPortTypes();
        this.includedDestinationPortTypes = scheduleExportRequest.getIncludedDestinationPortTypes();
    }

    @Override
    public Predicate<DeltaPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<DeltaPortPairSchedule>) this::checkPortType;
    }

    private boolean checkPortType(DeltaPortPairSchedule schedulePortPair) {
        // If load port type set is not empty, and load port type is not in set OR
        //    Destination port type set is not empty, and destination port is not in set, then EXCLUDE port pair
        // otherwise INCLUDE port pair
        if ( (includedLoadPortTypes != null && !includedLoadPortTypes.isEmpty() && !includedLoadPortTypes.contains(schedulePortPair.getLoadPortType())) ||
                (includedDestinationPortTypes != null && !includedDestinationPortTypes.isEmpty() && !includedDestinationPortTypes.contains(schedulePortPair.getDestinationPortType())) ) {
            reportFilteredSchedulePortPair(logContext, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
            return false;
        } else {
            return true;
        }
    }

}
