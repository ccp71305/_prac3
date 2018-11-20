package com.inttra.mercury.oceanschedules.process.inbound.predicates;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * This class builds all the predicates required on a
 * port object as per the IG for
 * oceanschedules inbound EDI
 */
public class PortPredicates {

    private static final String PORT_TYPE_MISSING = "Port Type missing";
    private static final String INVALID_PORT_TYPE = "Invalid Port Type: %s";
    private static final String UN_LOC_CODE_MISSING = "Un Loc Code missing";
    private static final String LOCATION_ID_MISSING = "Location Id missing";
    private static final String ARRIVAL_OR_DEPARTURE_DATE_MISSING = "Arrival or Departure Date missing";

    public static Predicate<CanonicalPort> buildPortValidator(InformationLogger informationLogger) {
        List<Predicate<CanonicalPort>> predicateList = new ArrayList<>();
        predicateList.add(isPortTypePresent(informationLogger));
        predicateList.add(isUnLocCodePresent(informationLogger));
        predicateList.add(isLocationIdPresent(informationLogger));
        predicateList.add(isDatePresent(informationLogger));
        predicateList.add(isPortTypeValid(informationLogger));
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
    }

    private static Predicate<CanonicalPort> isPortTypePresent(InformationLogger informationLogger) {
        return p -> {
            if (!Strings.isNullOrEmpty(p.getPortType())) {
                return true;
            } else {
                informationLogger.addInfoLog(PORT_TYPE_MISSING);
                return false;
            }
        };
    }

    private static Predicate<CanonicalPort> isPortTypeValid(InformationLogger informationLogger) {
        return p -> {
            if (testPortValid(p)) {
                return true;
            } else {
                informationLogger.addInfoLog(String.format(INVALID_PORT_TYPE, p.getPortType()));
                return false;
            }
        };
    }

    private static Predicate<CanonicalPort> isUnLocCodePresent(InformationLogger informationLogger) {
        return p -> {
            if (!Strings.isNullOrEmpty(p.getUnLocCode())) {
                return true;
            } else {
                informationLogger.addInfoLog(UN_LOC_CODE_MISSING);
                return false;
            }
        };
    }

    private static Predicate<CanonicalPort> isLocationIdPresent(InformationLogger informationLogger) {
        return p -> {
            if (p.getLocationId() != null) {
                return true;
            } else {
                informationLogger.addInfoLog(LOCATION_ID_MISSING);
                return false;
            }
        };
    }

    private static Predicate<CanonicalPort> isDatePresent(InformationLogger informationLogger) {
        return p -> {
            if (testDate(p)) {
                return true;
            } else {
                informationLogger.addInfoLog(ARRIVAL_OR_DEPARTURE_DATE_MISSING);
                return false;
            }
        };
    }

    private static Boolean testDate(CanonicalPort p) {
        if (CanonicalPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(p.getPortType()) ||
                (CanonicalPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(p.getPortType()))) {
            return p.getArrivalDate() != null;
        }
        if (CanonicalPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(p.getPortType()) ||
                (CanonicalPortType.PORT_OF_LOAD.getAttribute().equalsIgnoreCase(p.getPortType()))) {
            return p.getDepartureDate() != null;
        }
        return false;
    }

    private static Boolean testPortValid(CanonicalPort p) {
        return CanonicalPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(p.getPortType()) ||
                CanonicalPortType.PORT_OF_LOAD.getAttribute().equalsIgnoreCase(p.getPortType()) ||
                CanonicalPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(p.getPortType()) ||
                CanonicalPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(p.getPortType());
    }
}
