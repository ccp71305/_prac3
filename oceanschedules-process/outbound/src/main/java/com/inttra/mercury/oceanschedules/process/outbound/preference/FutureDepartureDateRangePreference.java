package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
import java.time.ZonedDateTime;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs based on the future departure date range provided by the trading partner
 *
 */
public class FutureDepartureDateRangePreference implements
        ExportPreference<SchedulePortPair, ScheduleExportSummary> {

    private static final String EXPORT_PREFERENCE_NAME = FutureDepartureDateRangePreference.class.getSimpleName();
    private final ScheduleExportSummary scheduleExportSummary;
    private final ZonedDateTime latestFutureDepartureDate;

    public FutureDepartureDateRangePreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportSummary = scheduleExportSummary;
        latestFutureDepartureDate = scheduleExportSummary.getScheduleProcessingStartTime()
                .plusWeeks(scheduleExportSummary.getFutureDepartureDateWeeksOut());
    }

    @Override
    public final Predicate<SchedulePortPair> getExportPreferenceFilter() {
        return (SchedulePortPair schedulePortPair) -> checkScheduleWithinValidDateRange(schedulePortPair);
    }

    private boolean checkScheduleWithinValidDateRange(SchedulePortPair schedulePortPair) {
        if (schedulePortPair.getDepartureDate().isBefore(latestFutureDepartureDate)) {
            return true;
        }
        reportFilteredSchedulePortPair(scheduleExportSummary, EXPORT_PREFERENCE_NAME, schedulePortPair.getId());
        return false;
    }

}
