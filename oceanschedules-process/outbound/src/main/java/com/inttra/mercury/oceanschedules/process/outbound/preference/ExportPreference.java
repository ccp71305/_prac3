package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;

import java.io.Serializable;
import java.util.List;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Interface for creating export preference filters
 *
 * @param <T> are the objects being filtered
 * @param <U> is a schedule export log object
 */
@FunctionalInterface
public interface ExportPreference<T, U extends ScheduleExportSummary> extends Serializable {

    static final String PREFERENCE_NAME = ExportPreference.class.getSimpleName();
    static Logger LOGGER = Logger.getLogger(PREFERENCE_NAME);
    static final String UNKNOWN_SCHEDULE_PORT_PAIR_ID = "unknown";

    public Predicate<T> getExportPreferenceFilter();

    default public void reportFilteredSchedulePortPair(LogContext logContext, String preferenceName, String schedulePortPairId) {
        if (logContext != null) {
            if (preferenceName == null) {
                preferenceName = PREFERENCE_NAME;
            }
            if (schedulePortPairId == null) {
                schedulePortPairId = UNKNOWN_SCHEDULE_PORT_PAIR_ID;
            }
            LOGGER.log(Level.INFO, "{0} {1} - ScheduleId {2} filtered.", new Object[]{logContext, preferenceName, schedulePortPairId});
        }
    }
}
