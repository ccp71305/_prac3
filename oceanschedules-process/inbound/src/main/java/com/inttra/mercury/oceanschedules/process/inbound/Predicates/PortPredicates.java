package com.inttra.mercury.oceanschedules.process.inbound.Predicates;

import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.util.PortType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class PortPredicates {

    public static Predicate<Port> buildPortPredicates() {
        List<Predicate<Port>> predicateList = new ArrayList<>();
        predicateList.add(isPortTypePresent());
        predicateList.add(isUnLocCodePresent());
        predicateList.add(isDatePresent());
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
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
        if ((p.getPortType().equalsIgnoreCase(PortType.PLACE_OF_DELIVERY.toString())) || (p.getPortType().equalsIgnoreCase(PortType.PORT_OF_DISCHARGE.toString()))) {
            return !p.getActualArrivalTimestamp().isEmpty() || !p.getEstimatedArrivalTimestamp().isEmpty();
        }
        if ((p.getPortType().equalsIgnoreCase(PortType.PLACE_OF_RECEIPT.toString())) || (p.getPortType().equalsIgnoreCase(PortType.PORT_OF_LOADING.toString()))) {
            return !p.getActualDepartureTimestamp().isEmpty() || !p.getEstimatedDepartureTimestamp().isEmpty();
        }
        return false;
    }
}
