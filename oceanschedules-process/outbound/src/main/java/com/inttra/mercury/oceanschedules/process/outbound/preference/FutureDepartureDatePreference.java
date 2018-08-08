package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs based on whether or not future departure dates are accepted by the trading partner
 *
 */
public class FutureDepartureDatePreference implements ExportPreference<SparkPortPairSchedule, ScheduleExportSummary>, Serializable {

    private static final String EXPORT_PREFERENCE_NAME = OSOB_FUTURE_DEPARTURE_DATE.getName();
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
        return (Serializable & Predicate<SparkPortPairSchedule>)(SparkPortPairSchedule schedulePortPair) -> checkFutureDepartureDate(schedulePortPair);
    }

    private boolean checkFutureDepartureDate(SparkPortPairSchedule schedulePortPair) {
        if (acceptFutureDepartureDate == null || acceptFutureDepartureDate) {
            return true;
        }
        LocalDateTime loadPortDepartureDate = DataFormatter.parsePortPairDateString(schedulePortPair.getLoadPortDepartureDate());
        if (scheduleProcessingStartTime != null && scheduleProcessingStartTime.isAfter(loadPortDepartureDate)) {
            return true;
        } else {
            reportFilteredSchedulePortPair(messageLog, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
            return false;
        }
    }

}
