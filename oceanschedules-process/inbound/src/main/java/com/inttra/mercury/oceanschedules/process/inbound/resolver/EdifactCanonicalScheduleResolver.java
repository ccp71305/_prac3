package com.inttra.mercury.oceanschedules.process.inbound.resolver;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactVoyage;
import com.inttra.mercury.oceanschedules.process.inbound.util.*;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactDateType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactPortType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactVoyageType;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Resolves Json from Contivo into fields needed for Canonical Schedule Object
 */
@Slf4j
@Singleton
public class EdifactCanonicalScheduleResolver {

    private final InformationLogger informationLogger;

    @Inject
    public EdifactCanonicalScheduleResolver(InformationLogger informationLogger) {
        this.informationLogger = informationLogger;
    }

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
                    if (EdifactVoyageType.VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(voyageNumber.getVoyageType())) {
                        canonicalSchedule.setVoyageNumber(voyageNumber.getVoyageValue());
                    } else if (EdifactVoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(voyageNumber.getVoyageType())) {
                        canonicalSchedule.setAlternateVoyageNumber(voyageNumber.getVoyageValue());
                    }
                }
            } else {
                informationLogger.addMessage("No Voyage Number found");
                log.info("No Voyage Number found");
            }
        };
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> resolveDocumentDate() {
        return (edifactSchedule, canonicalSchedule) -> {
            if (edifactSchedule.getDocumentDate() != null) {
                EdifactDate edifactDate = edifactSchedule.getDocumentDate();
                canonicalSchedule.setDocumentTimestamp(resolveDate(edifactDate.getDateValue()));
            } else {
                informationLogger.addMessage("No Document Date found");
                log.info("No Document Date found");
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
            if ((EdifactPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
                canonicalPort.setPortType(CanonicalPortType.PLACE_OF_RECEIPT.getAttribute());
            } else if ((EdifactPortType.PORT_OF_LOADING.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
                canonicalPort.setPortType(CanonicalPortType.PORT_OF_LOAD.getAttribute());
            } else if ((EdifactPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
                canonicalPort.setPortType(CanonicalPortType.PLACE_OF_DELIVERY.getAttribute());
            } else if ((EdifactPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
                canonicalPort.setPortType(CanonicalPortType.PORT_OF_DISCHARGE.getAttribute());
            } else {
                informationLogger.addMessage(String.format("Invalid Port Type received: %s", edifactPort.getPortType()));
                log.info(String.format("Invalid Port Type received: %s", edifactPort.getPortType()));
            }
            if (edifactPort.getDates() != null) {
                List<EdifactDate> dates = edifactPort.getDates();
                for (EdifactDate date : dates) {
                    if (EdifactDateType.ESTIMATED_ARRIVAL_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                        if (canonicalPort.getActualArrivalIndicator() == null || !canonicalPort.getActualArrivalIndicator()) {
                            canonicalPort.setArrivalDate(resolveDate(date.getDateValue()));
                            canonicalPort.setActualArrivalIndicator(false);
                        }
                    } else if (EdifactDateType.ACTUAL_ARRIVAL_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                        canonicalPort.setArrivalDate(resolveDate(date.getDateValue()));
                        canonicalPort.setActualArrivalIndicator(true);
                    } else if (EdifactDateType.ESTIMATED_DEPARTURE_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                        if (canonicalPort.getActualDepartureIndicator() == null || !canonicalPort.getActualDepartureIndicator()) {
                            canonicalPort.setDepartureDate(resolveDate(date.getDateValue()));
                            canonicalPort.setActualDepartureIndicator(false);
                        }
                    } else if (EdifactDateType.ACTUAL_DEPARTURE_DATE.getAttribute().equalsIgnoreCase(date.getDateType())) {
                        canonicalPort.setDepartureDate(resolveDate(date.getDateValue()));
                        canonicalPort.setActualDepartureIndicator(true);
                    }
                }
            }
        };
    }

    private LocalDateTime resolveDate(String input) {
        try {
            if (input.length() >= Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute())) {
                String date = input.substring(0, Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute()));
                return LocalDateTime.parse(date, DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute()));
            } else if (input.length() == Integer.parseInt(DateResolver.DATE_LENGTH_LOWER_LIMIT.getAttribute())) {
                String date = input.concat(DateResolver.APPEND_TIME.getAttribute());
                return LocalDateTime.parse(date, DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute()));
            } else {
                informationLogger.addMessage("Invalid Date Format received");
                log.info("Invalid Date Format received");
            }
        } catch (DateTimeParseException e) {
            informationLogger.addMessage(String.format("Could not transform date/time value %s using format %s", input, DateResolver.DATE_TIME_PATTERN.getAttribute()));
            log.info(String.format("Could not transform date/time value %s using format %s", input, DateResolver.DATE_TIME_PATTERN.getAttribute()));
        }
        return null;
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> resolveActionType() {
        return (edifactSchedule, canonicalSchedule) -> {
            if (EdifactActionType.CANCELLATION.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(ActionType.CANCELLATION.getAttribute());
            } else if (EdifactActionType.REPLACE.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(ActionType.REPLACE.getAttribute());
            } else if (EdifactActionType.ORIGINAL.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(ActionType.ORIGINAL.getAttribute());
            } else if (EdifactActionType.REISSUE.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(ActionType.REISSUE.getAttribute());
            } else {
                informationLogger.addMessage(String.format("Invalid Action Type received: %s", edifactSchedule.getActionType()));
                log.info(String.format("Invalid Action Type received: %s", edifactSchedule.getActionType()));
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
            } else {
                informationLogger.addMessage("No Service Name found");
                log.info("No Service Name found");
            }
        };
    }
}
