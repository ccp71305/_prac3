package com.inttra.mercury.oceanschedules.process.inbound.predicates;

import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * This class filters canonical schedules based on a set of predicates
 * as per the business rules in the IG for
 * ocenaschedules inbound EDi
 */
public class FilterSchedules {

    public static List<CanonicalSchedule> filterCanonicalSchedules(List<CanonicalSchedule> canonicalSchedules, Predicate<CanonicalSchedule> canonicalPredicate, Predicate<CanonicalPort> portPredicate) {
        return canonicalSchedules.stream()
                .parallel()
                .filter(canonicalPredicate)
                .map(canonicalSchedule -> {
                    List<CanonicalPort> ports = canonicalSchedule.getPorts();
                    ports = ports.stream().filter(portPredicate).collect(Collectors.toList());
                    canonicalSchedule.setPorts(ports);
                    return canonicalSchedule;
                })
                .collect(Collectors.toList());
    }
}
