package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 *
 *
 */
public class ExportPreferenceValidatorBuilder implements Serializable {

    private final ScheduleExportSummary scheduleExportSummary;
    private final List<Predicate<DeltaPortPairSchedule>> preferences;

    public ExportPreferenceValidatorBuilder(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportSummary = scheduleExportSummary;
        this.preferences = new ArrayList<>();
    }

    public List<Predicate<DeltaPortPairSchedule>> buildPreferenceValidator() {
        addExportPreference(new FutureDepartureDatePreference(scheduleExportSummary));
        addExportPreference(new FutureArrivalDatePreference(scheduleExportSummary));
        addExportPreference(new FutureDepartureDateRangePreference(scheduleExportSummary));
        addExportPreference(new PortCombinationFilterPreference(scheduleExportSummary));
        addExportPreference(new ShortenedScheduleIdPreference(scheduleExportSummary));
        addExportPreference(new SingleVoyageNumberOnlyPreference(scheduleExportSummary));
        addExportPreference(new EstimatedDatePreference(scheduleExportSummary));
        addExportPreference(new PortTypePreference(scheduleExportSummary));
        return preferences;
    }

    private void addExportPreference(ExportPreference exportPreference) {
        preferences.add(exportPreference.getExportPreferenceFilter());
    }
}
