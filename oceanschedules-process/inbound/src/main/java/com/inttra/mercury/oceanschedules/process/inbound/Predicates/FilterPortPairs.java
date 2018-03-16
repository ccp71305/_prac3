package com.inttra.mercury.oceanschedules.process.inbound.Predicates;

import com.inttra.mercury.oceanschedules.process.inbound.models.PortPairSchedule;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class FilterPortPairs {

    public static List<PortPairSchedule> filterPortPairSchedules(List<PortPairSchedule> portPairSchedules, Predicate<PortPairSchedule> portPairSchedulePredicate) {
        return portPairSchedules.stream()
                .parallel()
                .filter(portPairSchedulePredicate)
                .collect(Collectors.toList());
    }
}
