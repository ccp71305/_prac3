package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.AliasServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Predicate;

/**
 *
 *
 */
public class ExportPreferenceValidatorBuilder implements Serializable {

    private final ScheduleExportSummary scheduleExportSummary;
    private final List<Predicate<SparkPortPairSchedule>> preferences;

    public ExportPreferenceValidatorBuilder(ScheduleExportSummary scheduleExportSummary) {
        this.scheduleExportSummary = scheduleExportSummary;
        this.preferences = new ArrayList<>();
    }

    public List<Predicate<SparkPortPairSchedule>> buildPreferenceValidator() {
        addExportPreference(new FutureDepartureDatePreference(scheduleExportSummary));
        addExportPreference(new FutureArrivalDatePreference(scheduleExportSummary));
        addExportPreference(new FutureDepartureDateRangePreference(scheduleExportSummary));
        //addExportPreference(new PortCombinationFilterPreference(scheduleExportSummary));
        addExportPreference(new ShortenedScheduleIdPreference(scheduleExportSummary));
        addExportPreference(new SingleVoyageNumberOnlyPreference(scheduleExportSummary));
        return preferences;
    }

    private void addExportPreference(ExportPreference exportPreference) {
        preferences.add(exportPreference.getExportPreferenceFilter());
    }
}
