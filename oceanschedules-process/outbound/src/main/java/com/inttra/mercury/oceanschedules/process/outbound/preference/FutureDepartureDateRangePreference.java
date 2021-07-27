package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs based on the future departure date range provided by the trading partner
 */
public class FutureDepartureDateRangePreference implements ExportPreference<DeltaPortPairSchedule, ScheduleExportSummary>, Serializable {

    private static final String EXPORT_PREFERENCE_NAME = OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT.getName();
    private final ScheduleExportRequest scheduleExportRequest;
    private final LogContext logContext;
    private final LocalDateTime latestFutureDepartureDate;

    public FutureDepartureDateRangePreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        latestFutureDepartureDate = scheduleExportRequest.getScheduleProcessingStartTime()
                .plusWeeks(scheduleExportRequest.getFutureDepartureDateWeeksOut());
    }

    @Override
    public final Predicate<DeltaPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<DeltaPortPairSchedule>) (DeltaPortPairSchedule schedulePortPair) -> checkScheduleWithinValidDateRange(schedulePortPair);
    }

    private boolean checkScheduleWithinValidDateRange(DeltaPortPairSchedule schedulePortPair) {
        LocalDateTime loadPortDepartureDate = DataFormatter.parsePortPairDateString(schedulePortPair.getLoadPortDepartureDate());
        if ((scheduleExportRequest.getFutureDepartureDateWeeksOut() == 0) || loadPortDepartureDate.isBefore(latestFutureDepartureDate)) {
            return true;
        }
        reportFilteredSchedulePortPair(logContext, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
        return false;
    }

}
