package com.inttra.mercury.oceanschedules.process.inbound.resolver;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactVoyage;
import com.inttra.mercury.oceanschedules.process.inbound.util.*;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactDateFormat;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactDateType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactPortType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactVoyageType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.BiConsumer;

import lombok.extern.slf4j.Slf4j;

/**
 * Resolves Json from Contivo into fields needed for Canonical Schedule Object
 */
@Slf4j
@Singleton
public class EdifactCanonicalScheduleResolver {

    private final InformationLogger informationLogger;
    private final static String INVALID_VOYAGE_REFERENCE_TYPE = "Unknown voyage reference type was received: %s";
    private final static String INVALID_DATE_FORMAT = "Invalid Date Format received";
    private final static String INVALID_PORT_TYPE = "Invalid port type was received: %s";
    private final static String INVALID_PORT_DATE_FORMAT_TYPE = "Invalid date format type %s was received for port %s";
    private final static String INVALID_PORT_DATE_TYPE = "Invalid date type %s was received for port %s";
    private final static String INVALID_ACTION_TYPE = "Invalid action type was provided: %s";
    private final static String STRING_TO_DATE_CONVERSION_ERROR = "Could not transform date/time value %s using format %s";
    private final static String NO_SERVICE_NAME = "No Service Name found";
    private final static String NO_DOCUMENT_DATE = "No Document Date found";
    private final static String NO_VOYAGE_NUMBER = "No Voyage Number found";
    private final static String DATE_TIME_PATTERN = DateResolver.DATE_TIME_PATTERN.getAttribute();
    private final static Integer DATE_LENGTH_UPPER_LIMIT = Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute());
    private final static Integer DATE_LENGTH_LOWER_LIMIT = Integer.parseInt(DateResolver.DATE_LENGTH_LOWER_LIMIT.getAttribute());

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
                    } else {
                        informationLogger.addWarnLog(String.format(INVALID_VOYAGE_REFERENCE_TYPE, voyageNumber.getVoyageType()));
                    }
                }
            } else {
                informationLogger.addWarnLog(NO_VOYAGE_NUMBER);
            }
        };
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> resolveDocumentDate() {
        return (edifactSchedule, canonicalSchedule) -> {
            if (edifactSchedule.getDocumentDate() != null) {
                EdifactDate edifactDate = edifactSchedule.getDocumentDate();
                canonicalSchedule.setDocumentTimestamp(resolveDate(edifactDate.getDateValue()));
            } else {
                informationLogger.addWarnLog(NO_DOCUMENT_DATE);
            }
        };
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> resolvePortsObject() {
        return (edifactSchedule, canonicalSchedule) -> {
            if (edifactSchedule.getPorts() != null) {
                List<EdifactPort> edifactPorts = edifactSchedule.getPorts();
                List<CanonicalPort> canonicalPorts = canonicalSchedule.getPorts();
                for (int i = 0; i < edifactPorts.size(); i++) {
                    resolvePorts().accept(edifactPorts.get(i), canonicalPorts.get(i));
                }
            }
        };
    }

    private BiConsumer<EdifactPort, CanonicalPort> resolvePorts() {
        return (edifactPort, canonicalPort) -> {
            setPortType(edifactPort, canonicalPort);
            setPortDates(edifactPort, canonicalPort);
        };
    }

    private void setPortType(EdifactPort edifactPort, CanonicalPort canonicalPort) {
        if ((EdifactPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
            canonicalPort.setPortType(CanonicalPortType.PLACE_OF_RECEIPT.getAttribute());
        } else if ((EdifactPortType.PORT_OF_LOADING.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
            canonicalPort.setPortType(CanonicalPortType.PORT_OF_LOAD.getAttribute());
        } else if ((EdifactPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
            canonicalPort.setPortType(CanonicalPortType.PLACE_OF_DELIVERY.getAttribute());
        } else if ((EdifactPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(edifactPort.getPortType()))) {
            canonicalPort.setPortType(CanonicalPortType.PORT_OF_DISCHARGE.getAttribute());
        } else {
            informationLogger.addWarnLog(String.format(INVALID_PORT_TYPE, edifactPort.getPortType()));
        }
    }

    private void setPortDates(EdifactPort edifactPort, CanonicalPort canonicalPort) {
        if (edifactPort.getDates() != null) {
            List<EdifactDate> dates = edifactPort.getDates();
            if (dates.size() > 2) {
                dates.subList(2, dates.size()).clear();
            }
            for (EdifactDate date : dates) {
                if (!EdifactDateFormat.CCYYMMDD.getAttribute().equalsIgnoreCase(date.getDateFormatId()) &&
                        !EdifactDateFormat.CCYYMMDDHHMM.getAttribute().equalsIgnoreCase(date.getDateFormatId())) {
                    informationLogger.addWarnLog(String.format(INVALID_PORT_DATE_FORMAT_TYPE, date.getDateFormatId(), edifactPort.getUnLocCode()));
                    continue;
                }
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
                } else {
                    informationLogger.addWarnLog(String.format(INVALID_PORT_DATE_TYPE, date.getDateType(), edifactPort.getUnLocCode()));
                }
            }
        }
    }

    private LocalDateTime resolveDate(String input) {
        try {
            if (input.length() >= DATE_LENGTH_UPPER_LIMIT) {
                String date = input.substring(0, DATE_LENGTH_UPPER_LIMIT);
                return LocalDateTime.parse(date, DateTimeFormatter.ofPattern(DATE_TIME_PATTERN));
            } else if (input.length() == DATE_LENGTH_LOWER_LIMIT) {
                String date = input.concat(DateResolver.APPEND_TIME.getAttribute());
                return LocalDateTime.parse(date, DateTimeFormatter.ofPattern(DATE_TIME_PATTERN));
            } else {
                informationLogger.addWarnLog(INVALID_DATE_FORMAT);
            }
        } catch (DateTimeParseException e) {
            informationLogger.addWarnLog(String.format(STRING_TO_DATE_CONVERSION_ERROR, input, DATE_TIME_PATTERN));
        }
        return null;
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> resolveActionType() {
        return (edifactSchedule, canonicalSchedule) -> {
            if (EdifactActionType.CANCELLATION.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(CanonicalActionType.CANCELLATION.getAttribute());
            } else if (EdifactActionType.REPLACE.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(CanonicalActionType.REPLACE.getAttribute());
            } else if (EdifactActionType.ORIGINAL.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(CanonicalActionType.ORIGINAL.getAttribute());
            } else if (EdifactActionType.REISSUE.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType())) {
                canonicalSchedule.setActionType(CanonicalActionType.REISSUE.getAttribute());
            } else {
                informationLogger.addWarnLog(String.format(INVALID_ACTION_TYPE, edifactSchedule.getActionType()));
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
                informationLogger.addWarnLog(NO_SERVICE_NAME);
            }
        };
    }
}
