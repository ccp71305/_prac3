package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.util.Set;
import java.util.function.Predicate;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_PORT_TYPE;

public class PortTypePreference implements ExportPreference<DeltaPortPairSchedule, ScheduleExportSummary>, Serializable {
    private static final String EXPORT_PREFERENCE_NAME = OSOB_PORT_TYPE.getName();
    private final Set<String> includedPortTypes;
    private final LogContext logContext;

    public PortTypePreference(ScheduleExportSummary scheduleExportSummary) {
        ScheduleExportRequest  scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        this.includedPortTypes = scheduleExportRequest.getIncludedPortTypes();
    }

    @Override
    public Predicate<DeltaPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<DeltaPortPairSchedule>) this::checkPortType;
    }

    private boolean checkPortType(DeltaPortPairSchedule schedulePortPair) {
        if (includedPortTypes == null || includedPortTypes.isEmpty()) {
            return true;
        } else {
            if (includedPortTypes.contains(schedulePortPair.getLoadPortType()) ||  includedPortTypes.contains(schedulePortPair.getDestinationPortType()) ) {
                return true;
            } else {
                reportFilteredSchedulePortPair(logContext, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
                return false;
            }
        }
    }

}
