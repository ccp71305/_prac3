package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * This preference filters schedule port pairs based on a single voyage number only are accepted by the trading partner
 *
 */
public class SingleVoyageNumberOnlyPreference implements
        ExportPreference<SchedulePortPair, ScheduleExportSummary> {

    private static final String EXPORT_PREFERENCE_NAME = SingleVoyageNumberOnlyPreference.class.getSimpleName();
    private static final String COMMA_PATTERN = Pattern.quote(",");
    private final ScheduleExportRequest scheduleExportRequest;
    private final List<String> messageLog;
    private final Boolean acceptSingleVoyageNumber;

    public SingleVoyageNumberOnlyPreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.messageLog = scheduleExportSummary.getMessageLog();
        this.acceptSingleVoyageNumber = scheduleExportRequest.getAcceptSingleVoyageNumber();
    }

    @Override
    public final Predicate<SchedulePortPair> getExportPreferenceFilter() {
        return (SchedulePortPair schedulePortPair) -> checkSingleVoyageNumber(schedulePortPair);
    }

    private boolean checkSingleVoyageNumber(SchedulePortPair schedulePortPair) {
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
        reportFilteredSchedulePortPair(messageLog, EXPORT_PREFERENCE_NAME, schedulePortPair.getId());
        return false;
    }

}
