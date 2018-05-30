package com.inttra.mercury.oceanschedules.process.loader;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.loader.model.ElasticSearchOSRecord;
import com.inttra.mercury.oceanschedules.process.loader.model.ServicesTransshipmentPort;
import mockit.Deencapsulation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ModelHelper {
    public final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
            .findAndRegisterModules();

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
