package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.util.AnsiDateTypeId;
import com.inttra.mercury.oceanschedules.process.inbound.util.AnsiPortTypeId;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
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
            //TODO: log error event
            return null;
        }
        try {
            AnsiScheduleWrapper ansiScheduleWrapper = OBJECT_MAPPER.readValue(content, AnsiScheduleWrapper.class);
            if (ansiScheduleWrapper.getSchedules() != null) {
                return ansiScheduleWrapper.getSchedules();
            } else {
                //TODO: Log no schedules found in content
            }
        } catch (IOException e) {
            //TODO: log error event
            log.error("Could not convert: {}",content,e );

        }

        //TODO: log error event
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
                if (AnsiDateTypeId.ESTIMATED_DEPARTURE.getAttribute().equalsIgnoreCase(ansiDate.getDateType())) {
                    if (canonicalPort.getDepartureDate() != null) {
                        //TODO: log warning about two dates of the same type were provided

                        if (canonicalPort.getActualDepartureIndicator()) {
                            continue;
                        }
                    }
                    canonicalPort.setActualDepartureIndicator(false);
                    canonicalPort.setDepartureDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ACTUAL_DEPARTURE.getAttribute().equalsIgnoreCase(ansiDate.getDateType())) {
                    if (canonicalPort.getDepartureDate() != null) {
                        //TODO: log warning about two dates of the same type were provided
                    }
                    canonicalPort.setActualDepartureIndicator(true);
                    canonicalPort.setDepartureDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ESTIMATED_ARRIVAL.getAttribute().equalsIgnoreCase(ansiDate.getDateType())) {
                    if (canonicalPort.getArrivalDate() != null) {
                        //TODO: log warning about two dates of the same type were provided

                        if (canonicalPort.getActualArrivalIndicator()) {
                            continue;
                        }
                    }
                    canonicalPort.setActualArrivalIndicator(false);
                    canonicalPort.setArrivalDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ACTUAL_ARRIVAL.getAttribute().equalsIgnoreCase(ansiDate.getDateType())) {
                    if (canonicalPort.getArrivalDate() != null) {
                        //TODO: log wanrning, but overwrite anyway
                    }
                    canonicalPort.setActualArrivalIndicator(true);
                    canonicalPort.setArrivalDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else {
                    // TODO: log warning
                }
            }
        }
        return canonicalPort;
    }

    private String getCanonicalPortType(String ansiPortType) {
        if (AnsiPortTypeId.PORT_OF_LOAD.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PORT_OF_LOAD.name();
        } else if (AnsiPortTypeId.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PLACE_OF_RECEIPT.name();
        } else if (AnsiPortTypeId.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PORT_OF_DISCHARGE.name();
        } else if (AnsiPortTypeId.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PLACE_OF_DELIVERY.name();
        } else {
            // TODO: log warning
            return null;
        }
    }

}
