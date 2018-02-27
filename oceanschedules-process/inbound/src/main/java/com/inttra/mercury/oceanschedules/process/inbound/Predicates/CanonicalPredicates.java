package com.inttra.mercury.oceanschedules.process.inbound.Predicates;

import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.util.EdifactPortType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * This class builds all the predicates required on a
 * canonical schedule object as per the IG for
 * oceanschedules inbound EDI
 */
public class CanonicalPredicates {

    public static Predicate<CanonicalSchedule> buildCanonicalScheduleValidator() {
        List<Predicate<CanonicalSchedule>> predicateList = new ArrayList<>();
        predicateList.add(isInterchangeDatePresent());
        predicateList.add(isActionTypePresent());
        predicateList.add(isScacCodePresent());
        predicateList.add(isConveyanceReferenceNumberPresent());
        predicateList.add(isVoyageNumberPresent());
        predicateList.add(isServiceNamePresent());
        predicateList.add(isOriginDeparturePortPresent());
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
    }

    private static Predicate<CanonicalSchedule> isInterchangeDatePresent() {
        return p -> p.getInterchangeTimestamp() != null;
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
        return p -> !p.getVoyageNumber().isEmpty() || !p.getAlternateVoyageNumber().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isServiceNamePresent() {
        return p -> !p.getServiceName().isEmpty();
    }

    private static Predicate<CanonicalSchedule> isOriginDeparturePortPresent() {
        return p -> isOriginDeparturePort(p);
    }

    private static Boolean isOriginDeparturePort(CanonicalSchedule canonicalSchedule) {
        List<Port> ports = canonicalSchedule.getPorts();
        boolean departurePortFlag = false;
        boolean arrivalPortFlag = false;
        for (Port port : ports) {
            if ((EdifactPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(port.getPortType())) || (EdifactPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(port.getPortType()))) {
                arrivalPortFlag = true;
            }
            if ((EdifactPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(port.getPortType())) || (EdifactPortType.PORT_OF_LOADING.getAttribute().equalsIgnoreCase(port.getPortType()))) {
                departurePortFlag = true;
            }
            if (arrivalPortFlag && departurePortFlag) {
                return true;
            }
        }
        return false;
    }
}
