package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import com.inttra.mercury.oceanschedules.process.inbound.util.ansi.AnsiDateTypeId;
import com.inttra.mercury.oceanschedules.process.inbound.util.ansi.AnsiPortTypeId;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/*
 * This class will be responsible for mapping JSON content into
 * ANSI Schedules and ANSI schedules into Canonical schedules
 */
@Slf4j
public class AnsiMapper extends BaseScheduleMapper {
    /**
     * Convenience method for generating Canonical Schedules from a string
     * @param content - String content containing ANSI formatted schedules
     * @return - List<CanonicalSchedule> or null if unable to convert
     */
    public List<CanonicalSchedule> getCanonicalSchedules(String content) {
        List<AnsiSchedule> ansiSchedules = mapStringToAnsiSchedules(content);
        if (ansiSchedules != null) {
            return mapAnsiToCanonical(ansiSchedules);
        }
        return null;
    }

    /**
     * This method will attempt to create list of ANSI Schedules
     * from the given content.
     * @param content - JSON string representing a list of ANSI Schedules
     * @return - List<AnsiSchedule> or null if unable to convert
     */
    public List<AnsiSchedule> mapStringToAnsiSchedules(String content) {
        if (Strings.isNullOrEmpty(content)) {
            addWarning("Content from ANSI to JSON Mapped file has no content");
            return null;
        }
        try {
            AnsiScheduleWrapper ansiScheduleWrapper = OBJECT_MAPPER.readValue(content, AnsiScheduleWrapper.class);
            if (ansiScheduleWrapper.getSchedules() != null) {
                return ansiScheduleWrapper.getSchedules();
            } else {
                addWarning("No schedules were found in ANSI to JSON Mapped file");
            }
        } catch (IOException e) {
            addWarning(String.format("Could not convert ANSI to JSON Mapped file to AnsiScheduleWrapper class\n%s",e.getMessage()));
        }
        return null;
    }

    /**
     * This method will convert ANSI schedules into Canonical Schedules
     *
     * @param ansiSchedules - List of ANSISchedule
     * @return List of CanonicalSchedule
     */
    public List<CanonicalSchedule> mapAnsiToCanonical(List<AnsiSchedule> ansiSchedules) {
        return ansiSchedules.parallelStream()
                .map(this::createCanonicalSchedule)
                .collect(Collectors.toList());
    }

    private CanonicalSchedule createCanonicalSchedule(AnsiSchedule ansiSchedule) {
        CanonicalSchedule canonicalSchedule = new CanonicalSchedule();
        canonicalSchedule.setInterchangeTimestamp(convertInterchangeTimestamp(ansiSchedule.getInterchangeTimestamp()));
        canonicalSchedule.setDocumentTimestamp(convertInterchangeTimestamp(ansiSchedule.getInterchangeTimestamp()));
        canonicalSchedule.setActionType(ansiSchedule.getActionType());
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
            addWarning("No ports found");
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
            for (AnsiDate ansiDate : ansiPort.getDates()) {
                String dateType = ansiDate.getDateType();
                if (AnsiDateTypeId.ESTIMATED_DEPARTURE.getAttribute().equalsIgnoreCase(dateType)) {
                    if (canonicalPort.getDepartureDate() != null) {
                        addWarning(String.format("Multiple departure dates were provided for one location %s.", ansiPort.getUnLocCode()));
                        if (canonicalPort.getActualDepartureIndicator()) {
                            continue;
                        }
                    }
                    canonicalPort.setActualDepartureIndicator(false);
                    canonicalPort.setDepartureDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ACTUAL_DEPARTURE.getAttribute().equalsIgnoreCase(dateType)) {
                    if (canonicalPort.getDepartureDate() != null) {
                        addWarning(String.format("Multiple departure dates were provided for one location %s.", ansiPort.getUnLocCode()));
                    }
                    canonicalPort.setActualDepartureIndicator(true);
                    canonicalPort.setDepartureDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ESTIMATED_ARRIVAL.getAttribute().equalsIgnoreCase(dateType)) {
                    if (canonicalPort.getArrivalDate() != null) {
                        addWarning(String.format("Multiple arrival dates were provided for one location %s.", ansiPort.getUnLocCode()));

                        if (canonicalPort.getActualArrivalIndicator()) {
                            continue;
                        }
                    }
                    canonicalPort.setActualArrivalIndicator(false);
                    canonicalPort.setArrivalDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ACTUAL_ARRIVAL.getAttribute().equalsIgnoreCase(dateType)) {
                    if (canonicalPort.getArrivalDate() != null) {
                        addWarning(String.format("Multiple arrival dates were provided for one location %s.", ansiPort.getUnLocCode()));
                    }
                    canonicalPort.setActualArrivalIndicator(true);
                    canonicalPort.setArrivalDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else {
                    addWarning(String.format("Invalid date type was received: %s", dateType ));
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
            addWarning(String.format("Invalid port type was received: %s", ansiPortType) );
            return null;
        }
    }

}
