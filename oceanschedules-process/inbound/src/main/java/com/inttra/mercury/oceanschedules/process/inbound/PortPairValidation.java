package com.inttra.mercury.oceanschedules.process.inbound;

import com.inttra.mercury.oceanschedules.process.inbound.models.PortPairSchedule;

import java.util.List;
import java.util.function.Predicate;

import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.FilterPortPairs.filterPortPairSchedules;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.PortPairPredicates.buildPortPairScheduleValidator;

public class PortPairValidation {

    private final static Predicate<PortPairSchedule> portPairSchedulePredicate = buildPortPairScheduleValidator();

    public static List<PortPairSchedule> validatePortPair(List<PortPairSchedule> portPairSchedules) {
        if (portPairSchedules != null) {
            portPairSchedules = filterPortPairSchedules(portPairSchedules, portPairSchedulePredicate);
            return portPairSchedules;
        }
        return null;
    }
}
