package com.inttra.mercury.oceanschedules.process.loader;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.inttra.mercury.oceanschedules.process.loader.model.ElasticSearchOSRecord;
import com.inttra.mercury.oceanschedules.process.loader.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.loader.model.ServicesTransshipmentPort;
import com.inttra.mercury.oceanschedules.process.loader.model.SparkPortPairSchedule;
import mockit.Deencapsulation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ModelHelper {
    public final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
            .findAndRegisterModules();
    public final static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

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

    public static SparkPortPairSchedule createSparkPortPairSchedule(String stringValue,
                                                               Integer intValue,
                                                               String dateValueAsString,
                                                               Boolean boolValue) {
        SparkPortPairSchedule sparkPortPairSchedule = new SparkPortPairSchedule();
        sparkPortPairSchedule.setActionType(stringValue);
        sparkPortPairSchedule.setAlternateVoyageNumber(stringValue);
        sparkPortPairSchedule.setCarrierId(intValue);
        sparkPortPairSchedule.setConveyanceReferenceNumber(stringValue);
        sparkPortPairSchedule.setDestinationPortActualArrivalIndicator(boolValue);
        sparkPortPairSchedule.setDestinationPortActualDepartureIndicator(boolValue);
        sparkPortPairSchedule.setDestinationPortArrivalDate(dateValueAsString);
        sparkPortPairSchedule.setDestinationPortDepartureDate(dateValueAsString);
        sparkPortPairSchedule.setDestinationPortLocationId(intValue);
        sparkPortPairSchedule.setDestinationPortName(stringValue);
        sparkPortPairSchedule.setDestinationPortType(stringValue);
        sparkPortPairSchedule.setDestinationPortUnLocCode(stringValue);
        sparkPortPairSchedule.setDocumentTimestamp(dateValueAsString);
        sparkPortPairSchedule.setInterchangeTimestamp(dateValueAsString);
        sparkPortPairSchedule.setLloydsNumber(stringValue);
        sparkPortPairSchedule.setLoadPortActualArrivalIndicator(boolValue);
        sparkPortPairSchedule.setLoadPortActualDepartureIndicator(boolValue);
        sparkPortPairSchedule.setLoadPortArrivalDate(dateValueAsString);
        sparkPortPairSchedule.setLoadPortDepartureDate(dateValueAsString);
        sparkPortPairSchedule.setLoadPortLocationId(intValue);
        sparkPortPairSchedule.setLoadPortName(stringValue);
        sparkPortPairSchedule.setLoadPortType(stringValue);
        sparkPortPairSchedule.setLoadPortUnLocCode(stringValue);
        sparkPortPairSchedule.setNetworkParticipantId(intValue);
        sparkPortPairSchedule.setScacCode(stringValue);
        sparkPortPairSchedule.setScheduleId(intValue);
        sparkPortPairSchedule.setServiceName(stringValue);
        sparkPortPairSchedule.setShortenedScheduleId(intValue);
        sparkPortPairSchedule.setVesselName(stringValue);
        sparkPortPairSchedule.setVesselOwner(stringValue);
        sparkPortPairSchedule.setVoyageNumber(stringValue);
        return sparkPortPairSchedule;
    }

    public static ServicesTransshipmentPort createServicesTransshipmentPort(String carrierId,
                                                                            String leg1Service,
                                                                            String leg2Service,
                                                                            String unLocCode) {
        ServicesTransshipmentPort servicesTransshipmentPort = new ServicesTransshipmentPort();
        servicesTransshipmentPort.setCarrierId(carrierId);
        servicesTransshipmentPort.setLeg1ServiceName(leg1Service);
        servicesTransshipmentPort.setLeg2ServiceName(leg2Service);
        servicesTransshipmentPort.setTransshipmentPortUncode(unLocCode);
        return servicesTransshipmentPort;
    }

    public static ElasticSearchOSRecord createElasticSearchOSRecord(String stringValue, List< Map<String,Object>> legs) {
        ElasticSearchOSRecord elasticSearchOSRecord = new ElasticSearchOSRecord();
        elasticSearchOSRecord.setSchedule_id(stringValue);
        elasticSearchOSRecord.setCarrier_id(stringValue);
        elasticSearchOSRecord.setCompany_name(stringValue);
        elasticSearchOSRecord.setVessel_name(stringValue);
        elasticSearchOSRecord.setVoyage_number(stringValue);
        elasticSearchOSRecord.setLloyds_number(stringValue);
        elasticSearchOSRecord.setLoad_port_id(stringValue);
        elasticSearchOSRecord.setLoad_port_description(stringValue);
        elasticSearchOSRecord.setLoad_port_un_code(stringValue);
        elasticSearchOSRecord.setLoad_departure_date(stringValue);
        elasticSearchOSRecord.setDestination_port_id(stringValue);
        elasticSearchOSRecord.setDestination_port_description(stringValue);
        elasticSearchOSRecord.setDestination_port_un_code(stringValue);
        elasticSearchOSRecord.setDestination_arrival_date(stringValue);
        elasticSearchOSRecord.setService_name(stringValue);
        elasticSearchOSRecord.setLegs(legs);
        return elasticSearchOSRecord;
    }

    public static Object get(Object testObject, String fieldName, Object expectedValue) {
        Deencapsulation.setField(testObject, fieldName, expectedValue);
        String getMethod = "get" + fieldName.substring(0,1).toUpperCase() + fieldName.substring(1);
        return Deencapsulation.invoke(testObject, getMethod);
    }

    public static Object set(Object testObject, String fieldName, Object expectedValue) {
        String setMethod = "set" + fieldName.substring(0,1).toUpperCase() + fieldName.substring(1);
        Deencapsulation.invoke(testObject, setMethod, expectedValue);
        return Deencapsulation.getField(testObject, fieldName);
    }

}
