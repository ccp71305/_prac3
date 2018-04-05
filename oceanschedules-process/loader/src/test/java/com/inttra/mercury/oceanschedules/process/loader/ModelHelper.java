package com.inttra.mercury.oceanschedules.process.loader;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.inttra.mercury.oceanschedules.process.loader.model.PortPairSchedule;

import java.time.LocalDateTime;

public class ModelHelper {
    public final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
            .findAndRegisterModules();

    public static PortPairSchedule createPortPairSchedule(String stringValue,
                                                          Integer intValue,
                                                          LocalDateTime dateTimeValue,
                                                          Boolean bolValue) {
        PortPairSchedule pps = new PortPairSchedule();
        pps.setActionType(stringValue);
        pps.setAlternateVoyageNumber(stringValue);
        pps.setCarrierId(intValue);
        pps.setConveyanceReferenceNumber(stringValue);
        pps.setDestinationPortActualArrivalIndicator(bolValue);
        pps.setDestinationPortActualDepartureIndicator(bolValue);
        pps.setDestinationPortArrivalDate(dateTimeValue);
        pps.setDestinationPortDepartureDate(dateTimeValue);
        pps.setDestinationPortLocationId(intValue);
        pps.setDestinationPortName(stringValue);
        pps.setDestinationPortType(stringValue);
        pps.setDestinationPortUnLocCode(stringValue);
        pps.setDocumentTimestamp(dateTimeValue);
        pps.setInterchangeTimestamp(dateTimeValue);
        pps.setLloydsNumber(stringValue);
        pps.setLoadPortActualArrivalIndicator(bolValue);
        pps.setLoadPortActualDepartureIndicator(bolValue);
        pps.setLoadPortArrivalDate(dateTimeValue);
        pps.setLoadPortDepartureDate(dateTimeValue);
        pps.setLoadPortLocationId(intValue);
        pps.setLoadPortName(stringValue);
        pps.setLoadPortType(stringValue);
        pps.setLoadPortUnLocCode(stringValue);
        pps.setNetworkParticipantId(intValue);
        pps.setScacCode(stringValue);
        pps.setScheduleId(intValue);
        pps.setServiceName(stringValue);
        pps.setShortenedScheduleId(intValue);
        pps.setVesselName(stringValue);
        pps.setVesselOwner(stringValue);
        pps.setVoyageNumber(stringValue);
        return pps;
    }
}
