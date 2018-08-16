package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * This preference filters schedule port pairs based on a single voyage number only are accepted by the trading partner
 *
 */
public class SingleVoyageNumberOnlyPreference implements ExportPreference<SparkPortPairSchedule, ScheduleExportSummary>, Serializable {

    private static final String EXPORT_PREFERENCE_NAME = OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY.getName();
    private static final String COMMA_PATTERN = Pattern.quote(",");
    private final ScheduleExportRequest scheduleExportRequest;
    private final LogContext logContext;
    private final Boolean acceptSingleVoyageNumber;

    public SingleVoyageNumberOnlyPreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        this.acceptSingleVoyageNumber = scheduleExportRequest.getAcceptSingleVoyageNumber();
    }

    @Override
    public final Predicate<SparkPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<SparkPortPairSchedule>)(SparkPortPairSchedule schedulePortPair) -> checkSingleVoyageNumber(schedulePortPair);
    }

    private boolean checkSingleVoyageNumber(SparkPortPairSchedule schedulePortPair) {
        String voyageNumber = schedulePortPair.getVoyageNumber();
        if (voyageNumber != null) {
            if (acceptSingleVoyageNumber == null) {
                return true;
            } else if (acceptSingleVoyageNumber) {
                String[] voyageNumbers = voyageNumber.split(COMMA_PATTERN);
                if (voyageNumbers.length == 1) {
                    return true;
                }
            }
        }
        reportFilteredSchedulePortPair(logContext, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
        return false;
    }

}
