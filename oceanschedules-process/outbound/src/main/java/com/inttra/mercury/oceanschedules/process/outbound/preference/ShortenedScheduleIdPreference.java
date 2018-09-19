package com.inttra.mercury.oceanschedules.process.outbound.preference;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SHORTENED_SCHEDULE_ID;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.util.List;
import java.util.function.Predicate;

/**
 * This preference filters schedule port pairs based on whether or not they have shortened id values because some customer systems cannot handle large id values
 * The shortened schedule Id will be no larger than 17 characters and correspond to the normal scheduleId of 35 characters
 *
 */
public class ShortenedScheduleIdPreference implements ExportPreference<DeltaPortPairSchedule, ScheduleExportSummary>, Serializable {

    private static final String EXPORT_PREFERENCE_NAME = OSOB_ACCEPT_SHORTENED_SCHEDULE_ID.getName();
    private final ScheduleExportRequest scheduleExportRequest;
    private final LogContext logContext;
    private final Boolean acceptOnlyShortenedScheduleIds;

    public ShortenedScheduleIdPreference(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        acceptOnlyShortenedScheduleIds = scheduleExportRequest.getAcceptOnlyShortenedScheduleIds();
    }

    @Override
    public final Predicate<DeltaPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<DeltaPortPairSchedule>)(DeltaPortPairSchedule schedulePortPair) -> checkHasShortenedScheduleId(schedulePortPair);
    }

    private boolean checkHasShortenedScheduleId(DeltaPortPairSchedule schedulePortPair) {
        Long shortenedScheduleId = schedulePortPair.getShortenedScheduleId();
        if (acceptOnlyShortenedScheduleIds == null || !acceptOnlyShortenedScheduleIds) {
            return true;
        } else if (shortenedScheduleId != null) {
            schedulePortPair.setHashString(shortenedScheduleId.toString());
            return true;
        } else {
            reportFilteredSchedulePortPair(logContext, EXPORT_PREFERENCE_NAME, schedulePortPair.getHashString());
            return false;
        }
    }

}
