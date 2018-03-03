package com.inttra.mercury.oceanschedules.process.inbound.Predicates;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.util.EdifactPortType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * This class builds all the predicates required on a
 * port object as per the IG for
 * oceanschedules inbound EDI
 */
public class EdifactPortPredicates {

    public static Predicate<Port> buildPortValidator() {
        List<Predicate<Port>> predicateList = new ArrayList<>();
        predicateList.add(isPortTypePresent());
        predicateList.add(isUnLocCodePresent());
        predicateList.add(isLocationIdPresent());
        predicateList.add(isDatePresent());
        predicateList.add(isPortTypeValid());
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
    }

    private static Predicate<Port> isPortTypePresent() {
        return p -> !Strings.isNullOrEmpty(p.getPortType());
    }

    private static Predicate<Port> isPortTypeValid() {
        return p -> testPortValid(p);
    }

    private static Predicate<Port> isUnLocCodePresent() {
        return p -> !Strings.isNullOrEmpty(p.getUnLocCode());
    }

    private static Predicate<Port> isLocationIdPresent() {
        return p -> p.getLocationId() != null;
    }

    private static Predicate<Port> isDatePresent() {
        return p -> testDate(p);
    }

    private static Boolean testDate(Port p) {
        if ((EdifactPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(p.getPortType())) || (EdifactPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(p.getPortType()))) {
            return p.getArrivalDate() != null;
        }
        if ((EdifactPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(p.getPortType())) || (EdifactPortType.PORT_OF_LOADING.getAttribute().equalsIgnoreCase(p.getPortType()))) {
            return p.getDepartureDate() != null;
        }
        return false;
    }

    private static Boolean testPortValid(Port p) {
        return EdifactPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(p.getPortType()) ||
                EdifactPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(p.getPortType()) ||
                EdifactPortType.PORT_OF_LOADING.getAttribute().equalsIgnoreCase(p.getPortType()) ||
                EdifactPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(p.getPortType());
    }
}
