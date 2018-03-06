package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import java.util.function.Predicate;

/**
 * Interface for creating export preference filters
 *
 * @param <T> are the objects being filtered
 * @param <U> is a schedule export log object
 */
@FunctionalInterface
public interface ExportPreference<T, U extends ScheduleExportSummary> {

    static final String PREFERENCE_NAME = ExportPreference.class.getSimpleName();
    static final String UNKNOWN_SCHEDULE_PORT_PAIR_ID = "unknown";

    public Predicate<T> getExportPreferenceFilter();

    default public void reportFilteredSchedulePortPair(U scheduleExportSummary, String preferenceName, String schedulePortPairId) {
        if (scheduleExportSummary != null) {
            if (preferenceName == null) {
                preferenceName = PREFERENCE_NAME;
            }
            if (schedulePortPairId == null) {
                schedulePortPairId = UNKNOWN_SCHEDULE_PORT_PAIR_ID;
            }
            scheduleExportSummary.addMessage(preferenceName + " - ScheduleId " + schedulePortPairId + " filtered.");
        }
    }
}
