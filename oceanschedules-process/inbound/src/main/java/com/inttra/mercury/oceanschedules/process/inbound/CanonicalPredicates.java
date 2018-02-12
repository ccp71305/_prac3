package com.inttra.mercury.oceanschedules.process.inbound;

import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class CanonicalPredicates {

    public static Predicate<CanonicalSchedule> buildCanonicalPredicates() {
        List<Predicate<CanonicalSchedule>> predicateList = new ArrayList<>();
        predicateList.add(isInterchangeDatePresent());
        predicateList.add(isActionTypePresent());
        predicateList.add(isScacCodePresent());
        predicateList.add(isConveyanceReferenceNumberPresent());
        predicateList.add(isVoyageNumberPresent());
        predicateList.add(isServiceNamePresent());
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
    }

    public static Predicate<Port> buildPortPredicates() {
        List<Predicate<Port>> predicateList = new ArrayList<>();
        predicateList.add(isPortTypePresent());
        predicateList.add(isUnLocCodePresent());
        predicateList.add(isDatePresent());
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
    }

    private static Predicate<CanonicalSchedule> isInterchangeDatePresent() {
        return p -> !p.getInterchangeTimestamp().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isActionTypePresent() {
        return p -> !p.getActionType().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isScacCodePresent() {
        return p -> !p.getScacCode().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isConveyanceReferenceNumberPresent() {
        return p -> !p.getConveyanceReferenceNumber().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isVoyageNumberPresent() {
        return p -> !p.getVoyageNumber().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isServiceNamePresent() {
        return p -> !p.getServiceName().isEmpty();
    }

    private static Predicate<Port> isPortTypePresent() {
        return p -> !p.getPortType().isEmpty();
    }

    private static Predicate<Port> isUnLocCodePresent() {
        return p -> !p.getUnLocCode().isEmpty();
    }

    private static Predicate<Port> isDatePresent() {
        return p -> testDate(p);
    }

    private static Boolean testDate(Port p) {
        if ((p.getPortType().equalsIgnoreCase("Place of Delivery")) || (p.getPortType().equalsIgnoreCase("Port of Discharge"))) {
            return !p.getActualArrivalTimestamp().isEmpty() || !p.getEstimatedArrivalTimestamp().isEmpty();
        }
        if ((p.getPortType().equalsIgnoreCase("Place of Receipt")) || (p.getPortType().equalsIgnoreCase("Port of Loading"))) {
            return !p.getActualDepartureTimestamp().isEmpty() || !p.getEstimatedDepartureTimestamp().isEmpty();
        }
        return false;
    }

    public static List<CanonicalSchedule> filterCanonicalSchedules(List<CanonicalSchedule> canonicalSchedules, Predicate<CanonicalSchedule> canonicalPredicate, Predicate<Port> portPredicate) {
        return canonicalSchedules.stream()
                .parallel()
                .filter(canonicalPredicate)
                .map(canonicalSchedule -> {
                    List<Port> ports = canonicalSchedule.getPorts();
                    ports = ports.stream().filter(portPredicate).collect(Collectors.toList());
                    canonicalSchedule.setPorts(ports);
                    return canonicalSchedule;
                })
                .collect(Collectors.toList());
    }
}
