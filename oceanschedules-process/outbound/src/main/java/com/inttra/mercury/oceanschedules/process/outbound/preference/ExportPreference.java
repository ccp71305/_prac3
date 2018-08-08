package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;

import java.io.Serializable;
import java.util.List;
import java.util.function.Predicate;

/**
 * Interface for creating export preference filters
 *
 * @param <T> are the objects being filtered
 * @param <U> is a schedule export log object
 */
@FunctionalInterface
public interface ExportPreference<T, U extends ScheduleExportSummary> extends Serializable {

    static final String PREFERENCE_NAME = ExportPreference.class.getSimpleName();
    static final String UNKNOWN_SCHEDULE_PORT_PAIR_ID = "unknown";

    public Predicate<T> getExportPreferenceFilter();

    default public void reportFilteredSchedulePortPair(List<String> messageLog, String preferenceName, String schedulePortPairId) {
        if (messageLog != null) {
            if (preferenceName == null) {
                preferenceName = PREFERENCE_NAME;
            }
            if (schedulePortPairId == null) {
                schedulePortPairId = UNKNOWN_SCHEDULE_PORT_PAIR_ID;
            }
            messageLog.add(preferenceName + " - ScheduleId " + schedulePortPairId + " filtered.");
        }
    }
}
