package com.inttra.mercury.oceanschedules.process.staging;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import mockit.Deencapsulation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ModelHelper {
    public final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
            .findAndRegisterModules();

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
