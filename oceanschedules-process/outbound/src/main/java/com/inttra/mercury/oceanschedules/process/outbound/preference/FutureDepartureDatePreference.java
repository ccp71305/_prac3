package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DateHandler;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs based on whether or not future departure dates are accepted by the trading partner
 *
 */
public class FutureDepartureDatePreference implements
        ExportPreference<SparkPortPairSchedule, ScheduleExportSummary> {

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
    public Predicate<SparkPortPairSchedule> getExportPreferenceFilter() {
        return (SparkPortPairSchedule schedulePortPair) -> checkFutureDepartureDate(schedulePortPair);
    }

    private boolean checkFutureDepartureDate(SparkPortPairSchedule schedulePortPair) {
        if (acceptFutureDepartureDate == null || acceptFutureDepartureDate) {
            return true;
        }
        LocalDateTime loadPortDepartureDate = LocalDateTime.parse(schedulePortPair.getLoadPortDepartureDate(), DateHandler.
                getExportPreferenceDateTimeFormatter());
        if (scheduleProcessingStartTime != null && scheduleProcessingStartTime.isAfter(loadPortDepartureDate)) {
            return true;
        } else {
            reportFilteredSchedulePortPair(messageLog, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
            return false;
        }
    }

}
