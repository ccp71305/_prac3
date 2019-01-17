package com.inttra.mercury.auth.lambda;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.joda.JodaModule;

import java.util.Date;

public class JsonHelper {

    /**
     * Create an ObjectMapper that deals with some of the idiosyncracies of AWS JSON
     * (e.g. mixed lower and upper camel case, dates as floats and longs, etc.)
     */
    public static ObjectMapper newObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Date.class, new LongDateDeserializer());
        objectMapper.registerModule(module);
        JodaModule jodaModule = new JodaModule();
        objectMapper.registerModule(jodaModule);
        return objectMapper;
    }

    public static final String toJson(ObjectMapper om, Object o) {
        try {
            return om.writeValueAsString(o);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
