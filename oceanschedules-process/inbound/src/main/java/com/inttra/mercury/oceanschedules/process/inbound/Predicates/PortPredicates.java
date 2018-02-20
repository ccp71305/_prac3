package com.inttra.mercury.oceanschedules.process.inbound.Predicates;

import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.util.PortType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * This class builds all the predicates required on a
 * port object as per the IG for
 * oceanschedules inbound EDI
 */
public class PortPredicates {

    public static Predicate<Port> buildPortValidator() {
        List<Predicate<Port>> predicateList = new ArrayList<>();
        predicateList.add(isPortTypePresent());
        predicateList.add(isUnLocCodePresent());
        predicateList.add(isDatePresent());
        predicateList.add(isPortTypeValid());
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
    }

    private static Predicate<Port> isPortTypePresent() {
        return p -> !p.getPortType().isEmpty();
    }

    private static Predicate<Port> isPortTypeValid() {
        return p -> testPortValid(p);
    }

    private static Predicate<Port> isUnLocCodePresent() {
        return p -> !p.getUnLocCode().isEmpty();
    }

    private static Predicate<Port> isDatePresent() {
        return p -> testDate(p);
    }

    private static Boolean testDate(Port p) {
        if ((p.getPortType().equalsIgnoreCase(PortType.PLACE_OF_DELIVERY.getAttribute())) || (p.getPortType().equalsIgnoreCase(PortType.PORT_OF_DISCHARGE.getAttribute()))) {
            return !p.getArrivalDate().isEmpty();
        }
        if ((p.getPortType().equalsIgnoreCase(PortType.PLACE_OF_RECEIPT.getAttribute())) || (p.getPortType().equalsIgnoreCase(PortType.PORT_OF_LOADING.getAttribute()))) {
            return !p.getDepartureDate().isEmpty();
        }
        return false;
    }

    private static Boolean testPortValid(Port p) {
        return p.getPortType().equalsIgnoreCase(PortType.PLACE_OF_DELIVERY.getAttribute()) ||
                p.getPortType().equalsIgnoreCase(PortType.PORT_OF_LOADING.getAttribute()) ||
                p.getPortType().equalsIgnoreCase(PortType.PLACE_OF_RECEIPT.getAttribute()) ||
                p.getPortType().equalsIgnoreCase(PortType.PORT_OF_DISCHARGE.getAttribute());
    }
}
