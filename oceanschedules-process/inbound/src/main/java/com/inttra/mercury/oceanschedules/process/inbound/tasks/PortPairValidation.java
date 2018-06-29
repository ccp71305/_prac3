package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;

import java.util.List;
import java.util.function.Predicate;

import static com.inttra.mercury.oceanschedules.process.inbound.predicates.FilterPortPairs.filterPortPairSchedules;
import static com.inttra.mercury.oceanschedules.process.inbound.predicates.PortPairPredicates.buildPortPairScheduleValidator;

public class PortPairValidation {


    public static List<PortPairSchedule> validatePortPair(List<PortPairSchedule> portPairSchedules, InformationLogger informationLogger) {
        if (portPairSchedules != null) {
            Predicate<PortPairSchedule> portPairSchedulePredicate = buildPortPairScheduleValidator(informationLogger);
            portPairSchedules = filterPortPairSchedules(portPairSchedules, portPairSchedulePredicate);
            return portPairSchedules;
        }
        return null;
    }
}
