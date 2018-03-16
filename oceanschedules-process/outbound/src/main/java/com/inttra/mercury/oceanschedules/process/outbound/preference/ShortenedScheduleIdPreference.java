package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
import java.util.function.Predicate;
import org.apache.commons.lang.StringUtils;

/**
 * This preference filters schedule port pairs based on whether or not they have shortened id values because some customer systems cannot handle large id values
 * The shortened schedule Id will be no larger than 17 characters and correspond to the normal scheduleId of 35 characters
 *
 */
public class ShortenedScheduleIdPreference implements ExportPreference<SchedulePortPair, ScheduleExportSummary> {

    private static final String EXPORT_PREFERENCE_NAME = ShortenedScheduleIdPreference.class.getSimpleName();
    private static final int SHORTENED_SCHEDULE_ID_LENGTH = 17;
    private final ScheduleExportSummary scheduleExportSummary;
    private final Boolean acceptOnlyShortenedScheduleIds;

    public ShortenedScheduleIdPreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportSummary = scheduleExportSummary;
        acceptOnlyShortenedScheduleIds = scheduleExportSummary.getAcceptOnlyShortenedScheduleIds();
    }

    @Override
    public final Predicate<SchedulePortPair> getExportPreferenceFilter() {
        return (SchedulePortPair schedulePortPair) -> checkHasShortenedScheduleId(schedulePortPair);
    }

    private boolean checkHasShortenedScheduleId(SchedulePortPair schedulePortPair) {
        String shortenedScheduleId = schedulePortPair.getShortenedId();
        if (acceptOnlyShortenedScheduleIds == null || !acceptOnlyShortenedScheduleIds) {
            return true;
        } else if (acceptOnlyShortenedScheduleIds && !StringUtils.isBlank(shortenedScheduleId) && shortenedScheduleId.length() <= SHORTENED_SCHEDULE_ID_LENGTH) {
            return true;
        } else {
            reportFilteredSchedulePortPair(scheduleExportSummary, EXPORT_PREFERENCE_NAME, schedulePortPair.getId());
            return false;
        }
    }

}
