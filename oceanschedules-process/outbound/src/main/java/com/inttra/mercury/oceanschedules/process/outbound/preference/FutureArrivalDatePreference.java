package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_ARRIVAL_DATE;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs based on whether or not future arrival dates are accepted by the trading partner
 */
public class FutureArrivalDatePreference implements ExportPreference<DeltaPortPairSchedule, ScheduleExportSummary>, Serializable {

    private static final String EXPORT_PREFERENCE_NAME = OSOB_FUTURE_ARRIVAL_DATE.getName();
    private final Boolean acceptFutureArrivalDate;
    private final ScheduleExportRequest scheduleExportRequest;
    private final LogContext logContext;
    private final LocalDateTime scheduleProcessingStartTime;

    public FutureArrivalDatePreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        this.acceptFutureArrivalDate = scheduleExportRequest.getAcceptFutureArrivalDate();
        this.scheduleProcessingStartTime = scheduleExportRequest.getScheduleProcessingStartTime();
    }

    @Override
    public final Predicate<DeltaPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<DeltaPortPairSchedule>) (DeltaPortPairSchedule schedulePortPair) -> checkFutureArrivalDate(schedulePortPair);
    }

    private boolean checkFutureArrivalDate(DeltaPortPairSchedule schedulePortPair) {
        if (acceptFutureArrivalDate == null || !acceptFutureArrivalDate) {
            return true;
        } else {
            LocalDateTime destinationPortArrivalDate = DataFormatter.parsePortPairDateString(schedulePortPair.getDestinationPortArrivalDate());
            if (scheduleProcessingStartTime != null && scheduleProcessingStartTime.isBefore(destinationPortArrivalDate)) {
                return true;
            } else {
                reportFilteredSchedulePortPair(logContext, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
                return false;
            }
        }
    }
}
