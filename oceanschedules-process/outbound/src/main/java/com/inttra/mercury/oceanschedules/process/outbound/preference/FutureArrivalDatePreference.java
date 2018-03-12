package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
import java.time.LocalDateTime;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs based on whether or not future arrival dates are accepted by the trading partner
 *
 */
public class FutureArrivalDatePreference implements
        ExportPreference<SchedulePortPair, ScheduleExportSummary> {

    private static final String EXPORT_PREFERENCE_NAME = FutureArrivalDatePreference.class.getSimpleName();
    private final Boolean acceptFutureArrivalDate;
    private final ScheduleExportSummary scheduleExportSummary;
    private final LocalDateTime scheduleProcessingStartTime;

    public FutureArrivalDatePreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportSummary = scheduleExportSummary;
        this.acceptFutureArrivalDate = scheduleExportSummary.getAcceptFutureArrivalDate();
        this.scheduleProcessingStartTime = scheduleExportSummary.getScheduleProcessingStartTime();
    }

    @Override
    public final Predicate<SchedulePortPair> getExportPreferenceFilter() {
        return (SchedulePortPair schedulePortPair) -> checkFutureArrivalDate(schedulePortPair);
    }

    private boolean checkFutureArrivalDate(SchedulePortPair schedulePortPair) {
        if (acceptFutureArrivalDate == null || acceptFutureArrivalDate) {
            return true;
        } else if (scheduleProcessingStartTime != null && scheduleProcessingStartTime.isAfter(schedulePortPair.getArrivalDate())) {
            return true;
        } else {
            reportFilteredSchedulePortPair(scheduleExportSummary, EXPORT_PREFERENCE_NAME, schedulePortPair.getId());
            return false;
        }
    }
}
