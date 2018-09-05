package com.inttra.mercury.oceanschedules.process.loader;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.inttra.mercury.oceanschedules.process.loader.model.ElasticSearchOSRecord;
import com.inttra.mercury.oceanschedules.process.loader.model.ServicesTransshipmentPort;
import java.util.List;
import java.util.Map;
import mockit.Deencapsulation;

public class ModelHelper {

    public final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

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

    public static ElasticSearchOSRecord createElasticSearchOSRecord(String stringValue, List< Map<String, Object>> legs) {
        ElasticSearchOSRecord elasticSearchOSRecord = new ElasticSearchOSRecord();
        elasticSearchOSRecord.setSCHEDULE_ID(stringValue);
        elasticSearchOSRecord.setCARRIER_ID(stringValue);
        elasticSearchOSRecord.setCOMPANY_NAME(stringValue);
        elasticSearchOSRecord.setVESSEL_NAME(stringValue);
        elasticSearchOSRecord.setVOYAGE_NUMBER(stringValue);
        elasticSearchOSRecord.setLLOYDS_NUMBER(stringValue);
        elasticSearchOSRecord.setLOAD_PORT_ID(stringValue);
        elasticSearchOSRecord.setLOAD_PORT_DESCRIPTION(stringValue);
        elasticSearchOSRecord.setLOAD_PORT_UN_CODE(stringValue);
        elasticSearchOSRecord.setLOAD_DEPARTURE_DATE(stringValue);
        elasticSearchOSRecord.setDESTINATION_PORT_ID(stringValue);
        elasticSearchOSRecord.setDESTINATION_PORT_DESCRIPTION(stringValue);
        elasticSearchOSRecord.setDESTINATION_PORT_UN_CODE(stringValue);
        elasticSearchOSRecord.setDESTINATION_ARRIVAL_DATE(stringValue);
        elasticSearchOSRecord.setSERVICE_NAME(stringValue);
        elasticSearchOSRecord.setLEGS(legs);
        return elasticSearchOSRecord;
    }

    public static Object get(Object testObject, String fieldName, Object expectedValue) {
        Deencapsulation.setField(testObject, fieldName, expectedValue);
        String getMethod = "get" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
        return Deencapsulation.invoke(testObject, getMethod);
    }

    public static Object set(Object testObject, String fieldName, Object expectedValue) {
        String setMethod = "set" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
        Deencapsulation.invoke(testObject, setMethod, expectedValue);
        return Deencapsulation.getField(testObject, fieldName);
    }

}
