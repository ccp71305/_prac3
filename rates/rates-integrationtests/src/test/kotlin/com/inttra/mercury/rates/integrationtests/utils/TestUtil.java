package com.inttra.mercury.rates.integrationtests.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import com.google.inject.Guice;
import com.inttra.mercury.rates.commons.infrastructure.xml.XmlMapperModule;
import io.dropwizard.jackson.Jackson;
import lombok.SneakyThrows;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class TestUtil {

    private final static ObjectMapper JSON_MAPPER = Jackson.newObjectMapper();
    private final static XmlMapper XML_MAPPER = Guice.createInjector(new XmlMapperModule()).getInstance(XmlMapper.class);

    static {
        JSON_MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        JSON_MAPPER.enable(SerializationFeature.INDENT_OUTPUT);
        JSON_MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    @SneakyThrows(IOException.class)
    public static String prettify(String jsonString) {
        if (jsonString == null || jsonString.isEmpty()) {
            return "<EMPTY RESPONSE>";
        }

        Object obj;
        if (jsonString.startsWith("[")) {
            obj = JSON_MAPPER.readValue(jsonString, List.class);
        } else {
            obj = JSON_MAPPER.readValue(jsonString, Map.class);
        }
        return JSON_MAPPER.writeValueAsString(obj);
    }

    @SneakyThrows(IOException.class)
    public static JsonNode toTree(String json) {
        return JSON_MAPPER.readTree(json);
    }

    @SneakyThrows(IOException.class)
    public static <T> T fromJson(String json, Class<T> classOfT) {
        return JSON_MAPPER.readValue(json, classOfT);
    }

    @SneakyThrows(IOException.class)
    public static <T> T fromXml(String xml, Class<T> classOfT) {
        return XML_MAPPER.readValue(xml, classOfT);
    }

    @SneakyThrows(IOException.class)
    public static String toXml(Object o) {
        return XML_MAPPER.writeValueAsString(o);
    }

    @SneakyThrows(IOException.class)
    public static <T> T fromJson(String json, TypeReference<T> type) {
        return JSON_MAPPER.readValue(json, type);
    }

    @SneakyThrows(IOException.class)
    public static String toJson(Object o) {
        return JSON_MAPPER.writeValueAsString(o);
    }

    @SneakyThrows(IOException.class)
    public static <T> T fromJson(File file, Class<T> classOfT) {
        return JSON_MAPPER.readValue(file, classOfT);
    }

    @SneakyThrows(IOException.class)
    public static String readFile(String pathToFile) {
        return Resources.toString(Resources.getResource(pathToFile), Charsets.UTF_8);
    }
}
