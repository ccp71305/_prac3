package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalDateType;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import com.inttra.mercury.oceanschedules.process.inbound.util.ansi.AnsiActionType;

import com.inttra.mercury.oceanschedules.process.inbound.util.ansi.AnsiDateTypeId;
import com.inttra.mercury.oceanschedules.process.inbound.util.ansi.AnsiPortTypeId;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;

/*
 * This class will be responsible for mapping JSON content into
 * ANSI Schedules and ANSI schedules into Canonical schedules
 */
@Slf4j
@Singleton
public class AnsiMapper extends InboundToCanonicalMapper {

    private final Map<String, String> ansiActionTypeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final Map<String, String> ansiPortTypeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final Map<String, String> ansiDateTypeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    @Inject
    public AnsiMapper(NetworkParticipantServiceImpl networkParticipantServiceImpl,
                      GeographyService geographyService) {
        super(networkParticipantServiceImpl, geographyService);

        ansiActionTypeMap.put(AnsiActionType.CANCELLATION.getAttribute(), CanonicalActionType.CANCELLATION.getAttribute());
        ansiActionTypeMap.put(AnsiActionType.REPLACE.getAttribute(), CanonicalActionType.REPLACE.getAttribute());
        ansiActionTypeMap.put(AnsiActionType.ORIGINAL.getAttribute(), CanonicalActionType.ORIGINAL.getAttribute());
        ansiActionTypeMap.put(AnsiActionType.REISSUE.getAttribute(), CanonicalActionType.REISSUE.getAttribute());

        ansiPortTypeMap.put(AnsiPortTypeId.PLACE_OF_RECEIPT.getAttribute(), CanonicalPortType.PLACE_OF_RECEIPT.getAttribute());
        ansiPortTypeMap.put(AnsiPortTypeId.PORT_OF_LOAD.getAttribute(), CanonicalPortType.PORT_OF_LOAD.getAttribute());
        ansiPortTypeMap.put(AnsiPortTypeId.PLACE_OF_DELIVERY.getAttribute(), CanonicalPortType.PLACE_OF_DELIVERY.getAttribute());
        ansiPortTypeMap.put(AnsiPortTypeId.PORT_OF_DISCHARGE.getAttribute(), CanonicalPortType.PORT_OF_DISCHARGE.getAttribute());

        ansiDateTypeMap.put(AnsiDateTypeId.ESTIMATED_ARRIVAL.getAttribute(), CanonicalDateType.ESTIMATED_ARRIVAL_DATE.name());
        ansiDateTypeMap.put(AnsiDateTypeId.ACTUAL_ARRIVAL.getAttribute(), CanonicalDateType.ACTUAL_ARRIVAL_DATE.name());
        ansiDateTypeMap.put(AnsiDateTypeId.ESTIMATED_DEPARTURE.getAttribute(), CanonicalDateType.ESTIMATED_DEPARTURE_DATE.name());
        ansiDateTypeMap.put(AnsiDateTypeId.ACTUAL_DEPARTURE.getAttribute(), CanonicalDateType.ACTUAL_DEPARTURE_DATE.name());
    }


    /**
     * Maps string content, which contains a list of inbound Ansi schedules in JSON format.
     * To a list of Canonical Schedules, applying all business validations and default values
     * Mapping/validation errors will be added to CanonicalSchedule.errors element
     *
     * Each Ansi schedule will create a Canonical Schedule, unless an exception is thrown
     *
     * @param content - String in JSON format representing a map of a list of Ansi Schedules
     * @param interchangeId - Interchange ID of inbound file
     * @return - List of mapped Canonical Schedules
     */
    @Override
    public List<CanonicalSchedule> mapStringToCanonical(String content, String interchangeId) throws IOException {
        List<AnsiSchedule> inboundSchedules = stringToInboundSchedules(content, AnsiSchedule.class);

        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        for (AnsiSchedule ansiSchedule : inboundSchedules) {
            CanonicalSchedule canonicalSchedule = new CanonicalSchedule();
            canonicalSchedule.setInterchangeId(interchangeId);
            mapInterchangeTimestamp(ansiSchedule.getInterchangeTimestamp(), canonicalSchedule);
            mapActionType(ansiSchedule.getActionType(), canonicalSchedule, ansiActionTypeMap);
            mapConveyanceReferenceNumber(ansiSchedule.getConveyanceReferenceNumber(), canonicalSchedule);
            mapCarrier(ansiSchedule.getScacCode(), canonicalSchedule);
            canonicalSchedule.setAllowsRORO(ansiSchedule.getAllowsRORO());
            canonicalSchedule.setAllowsBreakbulk(ansiSchedule.getAllowsBreakbulk());

            if (!CanonicalActionType.CANCELLATION.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType())) {
                canonicalSchedule.setDocumentTimestamp(canonicalSchedule.getInterchangeTimestamp());
                mapVesselOwner(ansiSchedule.getVesselOwner(), canonicalSchedule);
                mapLloydsNumber(ansiSchedule.getLloydsNumber(), canonicalSchedule);
                mapVesselName(ansiSchedule.getVesselName(), canonicalSchedule);
                mapVoyageNumber(ansiSchedule.getVoyageNumber(), canonicalSchedule);
                mapAlternateVoyageNumber(ansiSchedule.getAlternateVoyageNumber(), canonicalSchedule);
                mapServiceName(ansiSchedule.getServiceName(), canonicalSchedule);
                mapAnsiPorts(ansiSchedule.getPorts(), canonicalSchedule);
                checkCanonicalPorts(canonicalSchedule);
            }
            canonicalSchedules.add(canonicalSchedule);
        }
        return canonicalSchedules;
    }

    private void mapAnsiPorts(List<AnsiPort> ansiPorts, CanonicalSchedule canonicalSchedule) {
        if (ansiPorts == null) {
            canonicalSchedule.addError(PORTS_MISSING);
            return;
        }
        List<CanonicalPort> canonicalPorts = new ArrayList<>();
        for(AnsiPort ansiPort: ansiPorts) {
            if (ansiPort == null) {
                canonicalSchedule.addError(PORT_MISSING);
                continue;
            }
            CanonicalPort port = new CanonicalPort();
            mapPortType(ansiPort.getPortTypeId(), port, ansiPortTypeMap);
            mapPortUnCode(ansiPort.getUnLocCode(), port);
            mapAnsiPortDates(ansiPort.getDates(), port);
            canonicalPorts.add(port);
        }
        canonicalSchedule.setPorts(canonicalPorts);
    }

    private void mapAnsiPortDates(List<AnsiDate> ansiPortDates, CanonicalPort canonicalPort) {
        if (ansiPortDates == null) {
            canonicalPort.addError(String.format(PORT_DATES_MISSING, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
            return;
        }
        if (ansiPortDates.size() > 2) {
            ansiPortDates.subList(2, ansiPortDates.size()).clear();
        }
        for(AnsiDate ansiPortDate: ansiPortDates) {
            if (ansiPortDate == null) {
                canonicalPort.addError(String.format(PORT_DATE_MISSING, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
                continue;
            } else if (emptyDate(ansiPortDate.getDateValue(), canonicalPort)) {
                continue;
            }
            mapPortDate(canonicalPort, ansiPortDate.getDateType(), ansiPortDate.getDateValue(), ansiDateTypeMap);
        }
    }

}
