package com.inttra.mercury.oceanschedules.process.inbound.Predicates;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.util.EdifactActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.EdifactPortType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * This class builds all the predicates required on a
 * canonical schedule object as per the IG for
 * oceanschedules inbound EDI
 */
public class EdifactCanonicalPredicates {

    public static Predicate<CanonicalSchedule> buildCanonicalScheduleValidator() {
        List<Predicate<CanonicalSchedule>> predicateList = new ArrayList<>();
        predicateList.add(isInterchangeDatePresent());
        predicateList.add(isActionTypePresent());
        predicateList.add(isActionTypeValid());
        predicateList.add(isScacCodePresent());
        predicateList.add(isNetworkParticipantIdPresent());
        predicateList.add(isCarrierIdPresent());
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
        return p -> !Strings.isNullOrEmpty(p.getActionType());
    }

    private static Predicate<CanonicalSchedule> isActionTypeValid() {
        return p -> testActionValid(p);
    }

    private static Predicate<CanonicalSchedule> isScacCodePresent() {
        return p -> !Strings.isNullOrEmpty(p.getScacCode());
    }

    private static Predicate<CanonicalSchedule> isNetworkParticipantIdPresent() {
        return p -> p.getNetworkParticipantId() != null;
    }

    private static Predicate<CanonicalSchedule> isCarrierIdPresent() {
        return p -> p.getCarrierId() != null;
    }

    private static Predicate<CanonicalSchedule> isConveyanceReferenceNumberPresent() {
        return p -> !Strings.isNullOrEmpty(p.getConveyanceReferenceNumber());
    }

    private static Predicate<CanonicalSchedule> isVoyageNumberPresent() {
        return p -> !Strings.isNullOrEmpty(p.getVoyageNumber()) || !Strings.isNullOrEmpty(p.getAlternateVoyageNumber());
    }

    private static Predicate<CanonicalSchedule> isServiceNamePresent() {
        return p -> !Strings.isNullOrEmpty(p.getServiceName());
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

    private static Boolean testActionValid(CanonicalSchedule canonicalSchedule) {
        return EdifactActionType.CANCELLATION.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType()) ||
                EdifactActionType.REPLACE.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType()) ||
                EdifactActionType.ORIGINAL.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType()) ||
                EdifactActionType.REISSUE.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType());
    }
}
