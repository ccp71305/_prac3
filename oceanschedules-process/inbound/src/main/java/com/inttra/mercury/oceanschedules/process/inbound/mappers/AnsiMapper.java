package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.DeleteSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.ActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import com.inttra.mercury.oceanschedules.process.inbound.util.ansi.AnsiActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.ansi.AnsiDateTypeId;
import com.inttra.mercury.oceanschedules.process.inbound.util.ansi.AnsiPortTypeId;

import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactActionType;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/*
 * This class will be responsible for mapping JSON content into
 * ANSI Schedules and ANSI schedules into Canonical schedules
 */
@Slf4j
@Singleton
public class AnsiMapper extends BaseScheduleMapper implements InboundToCanonicalScheduleMapper {

    private final InformationLogger informationLogger;
    private final static String NO_CONTENT = "Content from ANSI to JSON Mapped file has no content";
    private final static String NO_SCHEDULES = "No schedules were found in ANSI to JSON Mapped file";
    private final static String NO_PORTS = "No ports found";
    private final static String MULTIPLE_DEPARTURE_DATES = "Multiple departure dates were provided for one location %s.";
    private final static String MULTIPLE_ARRIVAL_DATES = "Multiple arrival dates were provided for one location %s.";
    private final static String INVALID_DATE_TYPE = "Invalid date type was received: %s";
    private final static String INVALID_PORT_TYPE = "Invalid port type was received: %s";
    private final static String INVALID_ACTION_TYPE = "Invalid action type was provided: %s";
    private final DeleteSchedule deleteSchedule;

    @Inject
    public AnsiMapper(InformationLogger informationLogger,
                      DeleteSchedule deleteSchedule) {
        super(informationLogger);
        this.informationLogger = informationLogger;
        this.deleteSchedule = deleteSchedule;
    }

    /**
     * Convenience method for generating Canonical Schedules from a string
     *
     * @param content - String content containing ANSI formatted schedules
     * @return - List of CanonicalSchedule (list may be empty)
     */
    @Override
    public List<CanonicalSchedule> getCanonicalSchedules(String content) throws IOException {
        List<AnsiSchedule> ansiSchedules = getInboundSchedulesFromString(content);
        return mapAnsiToCanonical(ansiSchedules);
    }

    /**
     * This method will create list of inbound ANSI Schedules
     * from the given content.
     *
     * @param content - JSON string representing a list of ANSI Schedules
     * @return - List of AnsiSchedule (list may be empty)
     */
    private List<AnsiSchedule> getInboundSchedulesFromString(String content) throws IOException {
        if (Strings.isNullOrEmpty(content)) {
            informationLogger.addWarnLog(NO_CONTENT);
            content = ObjectMapperUtil.EMPTY_OBJ;
        }
        AnsiScheduleWrapper ansiScheduleWrapper = OBJECT_MAPPER.readValue(content, AnsiScheduleWrapper.class);
        if (ansiScheduleWrapper.getSchedules() != null) {
            return ansiScheduleWrapper.getSchedules();
        } else {
            informationLogger.addWarnLog(NO_SCHEDULES);
            return new ArrayList<>();
        }
    }

    /**
     * This method will convert ANSI schedules into Canonical Schedules
     *
     * @param ansiSchedules - List of ANSISchedule
     * @return List of CanonicalSchedule
     */
    private List<CanonicalSchedule> mapAnsiToCanonical(List<AnsiSchedule> ansiSchedules) {
        List<AnsiSchedule> schedulesMarkedForDelete = new ArrayList<>();
        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        for (AnsiSchedule ansiSchedule : ansiSchedules) {
            informationLogger.addInfoLog(String.format("Processing Conveyance Reference Number %s", ansiSchedule.getConveyanceReferenceNumber()));
            if (ansiSchedule.getActionType() != null &&
                    AnsiActionType.CANCELLATION.getAttribute().equalsIgnoreCase(ansiSchedule.getActionType())) {
                schedulesMarkedForDelete.add(ansiSchedule);
                continue;
            }
            canonicalSchedules.add(createCanonicalSchedule(ansiSchedule));
        }
        if (schedulesMarkedForDelete.size() > 0) {
            deleteSchedule.deleteAnsiSchedule(schedulesMarkedForDelete);
        }
        return canonicalSchedules;
    }

    private CanonicalSchedule createCanonicalSchedule(AnsiSchedule ansiSchedule) {
        CanonicalSchedule canonicalSchedule = new CanonicalSchedule();
        canonicalSchedule.setInterchangeTimestamp(convertInterchangeTimestamp(ansiSchedule.getInterchangeTimestamp()));
        canonicalSchedule.setDocumentTimestamp(canonicalSchedule.getInterchangeTimestamp());
        canonicalSchedule.setActionType(getActionType(ansiSchedule.getActionType()));
        canonicalSchedule.setScacCode(ansiSchedule.getScacCode());
        canonicalSchedule.setConveyanceReferenceNumber(ansiSchedule.getConveyanceReferenceNumber());
        canonicalSchedule.setVesselOwner(ansiSchedule.getVesselOwner());
        canonicalSchedule.setLloydsNumber(ansiSchedule.getLloydsNumber());
        canonicalSchedule.setVesselName(ansiSchedule.getVesselName());
        canonicalSchedule.setVoyageNumber(ansiSchedule.getVoyageNumber());
        canonicalSchedule.setAlternateVoyageNumber(ansiSchedule.getAlternateVoyageNumber());
        canonicalSchedule.setServiceName(ansiSchedule.getServiceName());
        canonicalSchedule.setPorts(mapAnsiPorts(ansiSchedule.getPorts()));

        return canonicalSchedule;
    }

    private List<Port> mapAnsiPorts(List<AnsiPort> ports) {
        if (ports == null) {
            informationLogger.addWarnLog(NO_PORTS);
            return null;
        }
        return ports.stream()
                .map(this::createPort)
                .collect(Collectors.toList());
    }

    private Port createPort(AnsiPort ansiPort) {
        Port canonicalPort = new Port();
        canonicalPort.setName(ansiPort.getName());
        canonicalPort.setUnLocCode(ansiPort.getUnLocCode());
        canonicalPort.setPortType(getCanonicalPortType(ansiPort.getPortTypeId()));
        if (ansiPort.getDates() != null) {
            List<AnsiDate> dates = ansiPort.getDates();
            if (dates.size() > 2) {
                dates.subList(2, dates.size()).clear();
            }
            for (AnsiDate ansiDate : dates) {
                String dateType = ansiDate.getDateType();
                if (AnsiDateTypeId.ESTIMATED_DEPARTURE.getAttribute().equalsIgnoreCase(dateType)) {
                    if (canonicalPort.getDepartureDate() != null) {
                        informationLogger.addWarnLog(String.format(MULTIPLE_DEPARTURE_DATES, ansiPort.getUnLocCode()));
                        if (canonicalPort.getActualDepartureIndicator()) {
                            continue;
                        }
                    }
                    canonicalPort.setActualDepartureIndicator(false);
                    canonicalPort.setDepartureDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ACTUAL_DEPARTURE.getAttribute().equalsIgnoreCase(dateType)) {
                    if (canonicalPort.getDepartureDate() != null) {
                        informationLogger.addWarnLog(String.format(MULTIPLE_DEPARTURE_DATES, ansiPort.getUnLocCode()));
                    }
                    canonicalPort.setActualDepartureIndicator(true);
                    canonicalPort.setDepartureDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ESTIMATED_ARRIVAL.getAttribute().equalsIgnoreCase(dateType)) {
                    if (canonicalPort.getArrivalDate() != null) {
                        informationLogger.addWarnLog(String.format(MULTIPLE_ARRIVAL_DATES, ansiPort.getUnLocCode()));

                        if (canonicalPort.getActualArrivalIndicator()) {
                            continue;
                        }
                    }
                    canonicalPort.setActualArrivalIndicator(false);
                    canonicalPort.setArrivalDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ACTUAL_ARRIVAL.getAttribute().equalsIgnoreCase(dateType)) {
                    if (canonicalPort.getArrivalDate() != null) {
                        informationLogger.addWarnLog(String.format(MULTIPLE_ARRIVAL_DATES, ansiPort.getUnLocCode()));
                    }
                    canonicalPort.setActualArrivalIndicator(true);
                    canonicalPort.setArrivalDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else {
                    informationLogger.addWarnLog(String.format(INVALID_DATE_TYPE, dateType));
                }
            }
        }
        return canonicalPort;
    }

    private String getCanonicalPortType(String ansiPortType) {
        if (AnsiPortTypeId.PORT_OF_LOAD.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PORT_OF_LOAD.getAttribute();
        } else if (AnsiPortTypeId.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PLACE_OF_RECEIPT.getAttribute();
        } else if (AnsiPortTypeId.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PORT_OF_DISCHARGE.getAttribute();
        } else if (AnsiPortTypeId.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PLACE_OF_DELIVERY.getAttribute();
        } else {
            informationLogger.addWarnLog(String.format(INVALID_PORT_TYPE, ansiPortType));
            return null;
        }
    }

    private String getActionType(String inboundActionType) {
        if (AnsiActionType.CANCELLATION.getAttribute().equalsIgnoreCase(inboundActionType)) {
            return ActionType.CANCELLATION.getAttribute();
        } else if (AnsiActionType.REPLACE.getAttribute().equalsIgnoreCase(inboundActionType)) {
            return ActionType.REPLACE.getAttribute();
        } else if (AnsiActionType.ORIGINAL.getAttribute().equalsIgnoreCase(inboundActionType)) {
            return ActionType.ORIGINAL.getAttribute();
        } else if (AnsiActionType.REISSUE.getAttribute().equalsIgnoreCase(inboundActionType)) {
            return ActionType.REISSUE.getAttribute();
        } else {
            informationLogger.addWarnLog(String.format(INVALID_ACTION_TYPE, inboundActionType));
            return null;
        }
    }

}
