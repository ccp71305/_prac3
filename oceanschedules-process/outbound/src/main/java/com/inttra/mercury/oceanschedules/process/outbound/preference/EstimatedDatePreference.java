package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.util.function.Predicate;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_ESTIMATED_DATE;

public class EstimatedDatePreference implements ExportPreference<DeltaPortPairSchedule, ScheduleExportSummary>, Serializable {
    private static final String EXPORT_PREFERENCE_NAME = OSOB_ACCEPT_ESTIMATED_DATE.getName();
    private final Boolean acceptEstimatedDate;
    private final ScheduleExportRequest scheduleExportRequest;
    private final LogContext logContext;

    public EstimatedDatePreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        this.acceptEstimatedDate = scheduleExportRequest.getAcceptEstimatedDate();
    }

    @Override
    public final Predicate<DeltaPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<DeltaPortPairSchedule>) (DeltaPortPairSchedule schedulePortPair) -> checkEstimatedDate(schedulePortPair);
    }

    private boolean checkEstimatedDate(DeltaPortPairSchedule schedulePortPair) {
        if (acceptEstimatedDate == null || !acceptEstimatedDate) {
            return true;
        } else {
            if (!schedulePortPair.getLoadPortActualDepartureIndicator() && !schedulePortPair.getDestinationPortActualArrivalIndicator()) {
                return true;
            } else {
                reportFilteredSchedulePortPair(logContext, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
                return false;
            }
        }
    }
}
