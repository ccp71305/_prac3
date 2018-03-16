package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

/*
 * This class will be responsible for mapping JSON content into
 * ANSI Schedules and ANSI schedules into Canonical schedules
 */
public class AnsiMapper {
    private final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);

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
            if (ansiScheduleWrapper != null && ansiScheduleWrapper.getSchedules() != null) {
                return ansiScheduleWrapper.getSchedules();
            }
        } catch (IOException e) {
            //TODO: log error event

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

    private LocalDateTime convertInterchangeTimestamp(String datetimeString) {
        if (Strings.isNullOrEmpty(datetimeString)) {
            // TODO log warning
        } else {
            try {
                return LocalDateTime.parse(datetimeString, DateTimeFormatter.ofPattern(DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute()));
            } catch (DateTimeParseException e) {
                // TODO log warning
            }
        }
        return null;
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
                    canonicalPort.setActualDepartureIndicator(false);
                    canonicalPort.setDepartureDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ACTUAL_DEPARTURE.getAttribute().equalsIgnoreCase(ansiDate.getDateType())) {
                    canonicalPort.setActualDepartureIndicator(true);
                    canonicalPort.setDepartureDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ESTIMATED_ARRIVAL.getAttribute().equalsIgnoreCase(ansiDate.getDateType())) {
                    canonicalPort.setActualArrivalIndicator(false);
                    canonicalPort.setArrivalDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else if (AnsiDateTypeId.ACTUAL_ARRIVAL.getAttribute().equalsIgnoreCase(ansiDate.getDateType())) {
                    canonicalPort.setActualArrivalIndicator(false);
                    canonicalPort.setArrivalDate(convertLocationDatetime(ansiDate.getDateValue()));
                } else {
                    // TODO: log warning
                }
            }
        }
        return canonicalPort;
    }

    private String getCanonicalPortType(String ansiPortType) {
        if (AnsiPortTypeId.POL.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PORT_OF_LOAD.name();
        } else if (AnsiPortTypeId.PLOR.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PLACE_OF_RECEIPT.name();
        } else if (AnsiPortTypeId.POD.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PORT_OF_DISCHARGE.name();
        } else if (AnsiPortTypeId.PLOD.getAttribute().equalsIgnoreCase(ansiPortType)) {
            return CanonicalPortType.PLACE_OF_DELIVERY.name();
        } else {
            // TODO: log warning
            return null;
        }
    }

    private LocalDateTime convertLocationDatetime(String datetimeString) {
        if (Strings.isNullOrEmpty(datetimeString)) {
            //TODO Log Warning
            return null;
        }

        int upperLimit = Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute());
        int lowerLimit = Integer.parseInt(DateResolver.DATE_LENGTH_LOWER_LIMIT.getAttribute());
        String fixedDatetimeString;
        if (datetimeString.length() >= upperLimit) {
            fixedDatetimeString = datetimeString.substring(0, upperLimit);
        } else if (datetimeString.length() == lowerLimit) {
            fixedDatetimeString = datetimeString.concat(DateResolver.APPEND_TIME.getAttribute());
        } else {
            //TODO Log Warning
            return null;
        }

        try {
            return LocalDateTime.parse(fixedDatetimeString, DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute()));
        } catch (DateTimeParseException e) {
            //TODO Log Warning
        }

        return null;
    }

}
