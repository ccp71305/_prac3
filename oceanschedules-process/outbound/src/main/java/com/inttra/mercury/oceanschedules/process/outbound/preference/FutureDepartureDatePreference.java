package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs based on whether or not future departure dates are accepted by the trading partner
 */
public class FutureDepartureDatePreference implements ExportPreference<DeltaPortPairSchedule, ScheduleExportSummary>, Serializable {

    private static final String EXPORT_PREFERENCE_NAME = OSOB_FUTURE_DEPARTURE_DATE.getName();
    private final Boolean acceptFutureDepartureDate;
    private final ScheduleExportRequest scheduleExportRequest;
    private final LogContext logContext;
    private final LocalDateTime scheduleProcessingStartTime;

    public FutureDepartureDatePreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        this.acceptFutureDepartureDate = scheduleExportRequest.getAcceptFutureDepartureDate();
        this.scheduleProcessingStartTime = scheduleExportRequest.getScheduleProcessingStartTime();
    }

    @Override
    public Predicate<DeltaPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<DeltaPortPairSchedule>) (DeltaPortPairSchedule schedulePortPair) -> checkFutureDepartureDate(schedulePortPair);
    }

    private boolean checkFutureDepartureDate(DeltaPortPairSchedule schedulePortPair) {
        if (acceptFutureDepartureDate == null || !acceptFutureDepartureDate) {
            return true;
        } else {
            LocalDateTime loadPortDepartureDate = DataFormatter.parsePortPairDateString(schedulePortPair.getLoadPortDepartureDate());
            if (scheduleProcessingStartTime != null && scheduleProcessingStartTime.isBefore(loadPortDepartureDate)) {
                return true;
            } else {
                reportFilteredSchedulePortPair(logContext, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
                return false;
            }
        }
    }

}
