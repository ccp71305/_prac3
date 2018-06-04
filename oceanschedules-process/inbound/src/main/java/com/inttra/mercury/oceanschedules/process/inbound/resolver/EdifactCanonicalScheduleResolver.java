package com.inttra.mercury.oceanschedules.process.inbound.resolver;

import com.google.common.base.Strings;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactVoyage;
import com.inttra.mercury.oceanschedules.process.inbound.util.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Resolves Json from Contivo into fields needed for Canonical Schedule Object
 */
@Singleton
public class EdifactCanonicalScheduleResolver {

    public BiConsumer<EdifactSchedule, CanonicalSchedule> resolveEdifactCanonicalSchedule() {
        return (edifactSchedule, canonicalSchedule) -> {
            resolveVoyageNumber().accept(edifactSchedule, canonicalSchedule);
            resolveDocumentDate().accept(edifactSchedule, canonicalSchedule);
            resolvePortsObject().accept(edifactSchedule, canonicalSchedule);
            resolveActionType().accept(edifactSchedule, canonicalSchedule);
            resolveServiceName().accept(edifactSchedule, canonicalSchedule);
        };
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> resolveVoyageNumber() {
        return (edifactSchedule, canonicalSchedule) -> {
            if (edifactSchedule.getVoyageNumbers() != null) {
                List<EdifactVoyage> voyageNumbers = edifactSchedule.getVoyageNumbers();
                for (EdifactVoyage voyageNumber : voyageNumbers) {
                    if (edifact.EdifactVoyageType.VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(voyageNumber.getVoyageType())) {
                        canonicalSchedule.setVoyageNumber(voyageNumber.getVoyageValue());
                    } else if (edifact.EdifactVoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(voyageNumber.getVoyageType())) {
                        canonicalSchedule.setAlternateVoyageNumber(voyageNumber.getVoyageValue());
                    }
                }
            }
        };
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> resolveDocumentDate() {
        return (edifactSchedule, canonicalSchedule) -> {
            if (edifactSchedule.getDocumentDate() != null) {
                EdifactDate edifactDate = edifactSchedule.getDocumentDate();
                canonicalSchedule.setDocumentTimestamp(resolveDate(edifactDate.getDateValue()));
            }
        };
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> resolvePortsObject() {
        return (edifactSchedule, canonicalSchedule) -> {
            if (edifactSchedule.getPorts() != null) {
                List<EdifactPort> edifactPorts = edifactSchedule.getPorts();
                List<Port> canonicalPorts = canonicalSchedule.getPorts();
                for (int i = 0; i < edifactPorts.size(); i++) {
                    resolvePorts().accept(edifactPorts.get(i), canonicalPorts.get(i));
                }
            }
        };
    }

    private BiConsumer<EdifactPort, Port> resolvePorts() {
        return (edifactPort, canonicalPort) -> {
            if ((edifact.EdifactPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
                canonicalPort.setPortType(CanonicalPortType.PLACE_OF_RECEIPT.getAttribute());
            } else if ((edifact.EdifactPortType.PORT_OF_LOADING.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
                canonicalPort.setPortType(CanonicalPortType.PORT_OF_LOAD.getAttribute());
            } else if ((edifact.EdifactPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
                canonicalPort.setPortType(CanonicalPortType.PLACE_OF_DELIVERY.getAttribute());
            } else if ((edifact.EdifactPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
                canonicalPort.setPortType(CanonicalPortType.PORT_OF_DISCHARGE.getAttribute());
            }
            if (edifactPort.getDates() != null) {
                List<EdifactDate> dates = edifactPort.getDates();
                for (EdifactDate date : dates) {
                    if (edifact.EdifactDateType.ESTIMATED_ARRIVAL_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                        if (canonicalPort.getActualArrivalIndicator() == null || !canonicalPort.getActualArrivalIndicator()) {
                            canonicalPort.setArrivalDate(resolveDate(date.getDateValue()));
                            canonicalPort.setActualArrivalIndicator(false);
                        }
                    } else if (edifact.EdifactDateType.ACTUAL_ARRIVAL_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                        canonicalPort.setArrivalDate(resolveDate(date.getDateValue()));
                        canonicalPort.setActualArrivalIndicator(true);
                    } else if (edifact.EdifactDateType.ESTIMATED_DEPARTURE_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                        if (canonicalPort.getActualDepartureIndicator() == null || !canonicalPort.getActualDepartureIndicator()) {
                            canonicalPort.setDepartureDate(resolveDate(date.getDateValue()));
                            canonicalPort.setActualDepartureIndicator(false);
                        }
                    } else if (edifact.EdifactDateType.ACTUAL_DEPARTURE_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                        canonicalPort.setDepartureDate(resolveDate(date.getDateValue()));
                        canonicalPort.setActualDepartureIndicator(true);
                    }
                }
            }
        };
    }

    private LocalDateTime resolveDate(String input) {
        if (input.length() >= Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute())) {
            String date = input.substring(0, Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute()));
            return LocalDateTime.parse(date, DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute()));
        } else if (input.length() == Integer.parseInt(DateResolver.DATE_LENGTH_LOWER_LIMIT.getAttribute())) {
            String date = input.concat(DateResolver.APPEND_TIME.getAttribute());
            return LocalDateTime.parse(date, DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute()));
        } else {
            //TODO Log Error
        }
        return null;
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> resolveActionType() {
        return (edifactSchedule, canonicalSchedule) -> {
            if (edifact.EdifactActionType.CANCELLATION.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(CanonicalActionType.CANCELLATION.getAttribute());
            } else if (edifact.EdifactActionType.REPLACE.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(CanonicalActionType.REPLACE.getAttribute());
            } else if (edifact.EdifactActionType.ORIGINAL.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(CanonicalActionType.ORIGINAL.getAttribute());
            } else if (edifact.EdifactActionType.REISSUE.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(CanonicalActionType.REISSUE.getAttribute());
            }
        };
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> resolveServiceName() {
        return (edifactSchedule, canonicalSchedule) -> {
            if (edifactSchedule.getServiceName() != null) {
                List<String> serviceNames = edifactSchedule.getServiceName();
                for (String serviceName : serviceNames) {
                    if (!Strings.isNullOrEmpty(serviceName)) {
                        canonicalSchedule.setServiceName(serviceName);
                        break;
                    }
                }
            }
        };
    }
}
