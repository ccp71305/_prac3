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
                                                          Boolean boolValue) {
        PortPairSchedule portPairSchedule = new PortPairSchedule();
        portPairSchedule.setActionType(stringValue);
        portPairSchedule.setAlternateVoyageNumber(stringValue);
        portPairSchedule.setCarrierId(intValue);
        portPairSchedule.setConveyanceReferenceNumber(stringValue);
        portPairSchedule.setDestinationPortActualArrivalIndicator(boolValue);
        portPairSchedule.setDestinationPortActualDepartureIndicator(boolValue);
        portPairSchedule.setDestinationPortArrivalDate(dateTimeValue);
        portPairSchedule.setDestinationPortDepartureDate(dateTimeValue);
        portPairSchedule.setDestinationPortLocationId(intValue);
        portPairSchedule.setDestinationPortName(stringValue);
        portPairSchedule.setDestinationPortType(stringValue);
        portPairSchedule.setDestinationPortUnLocCode(stringValue);
        portPairSchedule.setDocumentTimestamp(dateTimeValue);
        portPairSchedule.setInterchangeTimestamp(dateTimeValue);
        portPairSchedule.setLloydsNumber(stringValue);
        portPairSchedule.setLoadPortActualArrivalIndicator(boolValue);
        portPairSchedule.setLoadPortActualDepartureIndicator(boolValue);
        portPairSchedule.setLoadPortArrivalDate(dateTimeValue);
        portPairSchedule.setLoadPortDepartureDate(dateTimeValue);
        portPairSchedule.setLoadPortLocationId(intValue);
        portPairSchedule.setLoadPortName(stringValue);
        portPairSchedule.setLoadPortType(stringValue);
        portPairSchedule.setLoadPortUnLocCode(stringValue);
        portPairSchedule.setNetworkParticipantId(intValue);
        portPairSchedule.setScacCode(stringValue);
        portPairSchedule.setScheduleId(intValue);
        portPairSchedule.setServiceName(stringValue);
        portPairSchedule.setShortenedScheduleId(intValue);
        portPairSchedule.setVesselName(stringValue);
        portPairSchedule.setVesselOwner(stringValue);
        portPairSchedule.setVoyageNumber(stringValue);
        return portPairSchedule;
    }
}
