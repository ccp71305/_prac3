package com.inttra.mercury.oceanschedules.process.inbound.predicates;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * This class builds all the predicates required on a
 * canonical schedule object as per the IG for
 * oceanschedules inbound EDI
 */
public class CanonicalPredicates {

    private static final String INTERCHANGE_DATE_MISSING = "Interchange Date missing";
    private static final String ACTION_TYPE_MISSING = "Action Type missing";
    private static final String INVALID_ACTION_TYPE = "Invalid Action Type: %s";
    private static final String SCAC_CODE_MISSING = "Scac Code missing";
    private static final String NETWORK_PARTICIPANT_ID_MISSING = "Network Participant Id missing";
    private static final String CARRIER_ID_MISSING = "Carrier Id missing";
    private static final String CONVEYANCE_REFERENCE_NUMBER_MISSING = "Conveyance Reference Number missing";
    private static final String VOYAGE_NUMBER_MISSING = "Voyage Number missing";
    private static final String ORIGIN_OR_DESTINATION_PORT_MISSING = "Origin or Destination Port missing";


    public static Predicate<CanonicalSchedule> buildCanonicalScheduleValidator(InformationLogger informationLogger) {
        List<Predicate<CanonicalSchedule>> predicateList = new ArrayList<>();
        predicateList.add(isInterchangeDatePresent(informationLogger));
        predicateList.add(isActionTypePresent(informationLogger));
        predicateList.add(isActionTypeValid(informationLogger));
        predicateList.add(isScacCodePresent(informationLogger));
        predicateList.add(isNetworkParticipantIdPresent(informationLogger));
        predicateList.add(isCarrierIdPresent(informationLogger));
        predicateList.add(isConveyanceReferenceNumberPresent(informationLogger));
        predicateList.add(isVoyageNumberPresent(informationLogger));
        predicateList.add(isOriginDestinationPortPresent(informationLogger));
        return predicateList.stream().reduce(Predicate::and).orElse(p -> false);
    }

    private static Predicate<CanonicalSchedule> isInterchangeDatePresent(InformationLogger informationLogger) {
        return p -> {
            if (p.getInterchangeTimestamp() != null) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), INTERCHANGE_DATE_MISSING));
                return false;
            }
        };
    }

    private static Predicate<CanonicalSchedule> isActionTypePresent(InformationLogger informationLogger) {
        return p -> {
            if (!Strings.isNullOrEmpty(p.getActionType())) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), ACTION_TYPE_MISSING));
                return false;
            }
        };
    }

    private static Predicate<CanonicalSchedule> isActionTypeValid(InformationLogger informationLogger) {
        return p -> {
            if (testActionValid(p)) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), String.format(INVALID_ACTION_TYPE, p.getActionType())));
                return false;
            }
        };
    }

    private static Predicate<CanonicalSchedule> isScacCodePresent(InformationLogger informationLogger) {
        return p -> {
            if (!Strings.isNullOrEmpty(p.getScacCode())) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), SCAC_CODE_MISSING));
                return false;
            }
        };
    }

    private static Predicate<CanonicalSchedule> isNetworkParticipantIdPresent(InformationLogger informationLogger) {
        return p -> {
            if (p.getNetworkParticipantId() != null) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), NETWORK_PARTICIPANT_ID_MISSING));
                return false;
            }
        };
    }

    private static Predicate<CanonicalSchedule> isCarrierIdPresent(InformationLogger informationLogger) {
        return p -> {
            if (p.getCarrierId() != null) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), CARRIER_ID_MISSING));
                return false;
            }
        };
    }

    private static Predicate<CanonicalSchedule> isConveyanceReferenceNumberPresent(InformationLogger informationLogger) {
        return p -> {
            if (!Strings.isNullOrEmpty(p.getConveyanceReferenceNumber())) {
                return true;
            } else {
                informationLogger.addErrorLog(CONVEYANCE_REFERENCE_NUMBER_MISSING);
                return false;
            }
        };
    }

    private static Predicate<CanonicalSchedule> isVoyageNumberPresent(InformationLogger informationLogger) {
        return p -> {
            if (!Strings.isNullOrEmpty(p.getVoyageNumber())) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), VOYAGE_NUMBER_MISSING));
                return false;
            }
        };
    }

    private static Predicate<CanonicalSchedule> isOriginDestinationPortPresent(InformationLogger informationLogger) {
        return p -> {
            if (isOriginDestinationPort(p)) {
                return true;
            } else {
                informationLogger.addErrorLog(String.format("%s: %s", p.getConveyanceReferenceNumber(), ORIGIN_OR_DESTINATION_PORT_MISSING));
                return false;
            }
        };
    }

    private static Boolean isOriginDestinationPort(CanonicalSchedule canonicalSchedule) {
        List<CanonicalPort> ports = canonicalSchedule.getPorts();
        boolean departurePortFlag = false;
        boolean arrivalPortFlag = false;
        if (ports != null) {
            for (CanonicalPort port : ports) {
                if (port.getPortType() != null) {
                    if (CanonicalPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(port.getPortType()) ||
                            (CanonicalPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(port.getPortType()))) {
                        arrivalPortFlag = true;
                    }
                    if (CanonicalPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(port.getPortType()) ||
                            (CanonicalPortType.PORT_OF_LOAD.getAttribute().equalsIgnoreCase(port.getPortType()))) {
                        departurePortFlag = true;
                    }
                    if (arrivalPortFlag && departurePortFlag) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static Boolean testActionValid(CanonicalSchedule canonicalSchedule) {
        return CanonicalActionType.CANCELLATION.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType()) ||
                CanonicalActionType.REPLACE.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType()) ||
                CanonicalActionType.ORIGINAL.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType()) ||
                CanonicalActionType.REISSUE.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType());
    }
}
