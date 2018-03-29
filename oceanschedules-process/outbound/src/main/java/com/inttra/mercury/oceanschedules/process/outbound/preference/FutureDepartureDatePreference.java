package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs based on whether or not future departure dates are accepted by the trading partner
 *
 */
public class FutureDepartureDatePreference implements
        ExportPreference<SchedulePortPair, ScheduleExportSummary> {

    private static final String EXPORT_PREFERENCE_NAME = FutureDepartureDatePreference.class.getSimpleName();
    private final Boolean acceptFutureDepartureDate;
    private final ScheduleExportRequest scheduleExportRequest;
    private final List<String> messageLog;
    private final LocalDateTime scheduleProcessingStartTime;

    public FutureDepartureDatePreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.messageLog = scheduleExportSummary.getMessageLog();
        this.acceptFutureDepartureDate = scheduleExportRequest.getAcceptFutureDepartureDate();
        this.scheduleProcessingStartTime = scheduleExportRequest.getScheduleProcessingStartTime();
    }

    @Override
    public Predicate<SchedulePortPair> getExportPreferenceFilter() {
        return (SchedulePortPair schedulePortPair) -> checkFutureDepartureDate(schedulePortPair);
    }

    private boolean checkFutureDepartureDate(SchedulePortPair schedulePortPair) {
        if (acceptFutureDepartureDate == null || acceptFutureDepartureDate) {
            return true;
        } else if (scheduleProcessingStartTime != null && scheduleProcessingStartTime.isAfter(schedulePortPair.getDepartureDate())) {
            return true;
        } else {
            reportFilteredSchedulePortPair(messageLog, EXPORT_PREFERENCE_NAME, schedulePortPair.getId());
            return false;
        }
    }

}
