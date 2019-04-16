package com.inttra.atlantida.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.JacksonXmlModule;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.jaxb.JaxbAnnotationModule;
import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import com.google.inject.Guice;
import io.dropwizard.jackson.Jackson;
import lombok.SneakyThrows;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class TestUtil {

    private final static ObjectMapper JSON_MAPPER = Jackson.newObjectMapper();

    private final static ObjectMapper XML_MAPPER;

    static {
        JSON_MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        JSON_MAPPER.enable(SerializationFeature.INDENT_OUTPUT);
        JSON_MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        JacksonXmlModule jacksonXmlModule = new JacksonXmlModule();
        jacksonXmlModule.setDefaultUseWrapper(false);
        XML_MAPPER = new XmlMapper(jacksonXmlModule);
        XML_MAPPER.enable(SerializationFeature.INDENT_OUTPUT);
        XML_MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        XML_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        XML_MAPPER.registerModule(new Jdk8Module());
        XML_MAPPER.registerModule(new JaxbAnnotationModule());
        XML_MAPPER.registerModule(new JavaTimeModule());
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
    public static String readFileAsIs(String fileName, Class clz) {
        return Resources.toString(clz.getResource(fileName), Charsets.UTF_8);
    }

    @SneakyThrows(IOException.class)
    public static String readFile(String fileName, Class clz) {
        return prettify(Resources.toString(clz.getResource(fileName), Charsets.UTF_8));
    }

    @SneakyThrows(IOException.class)
    public static String readFile(File file) {
        return prettify(Resources.toString(file.toURI().toURL(), Charsets.UTF_8));
    }

    public static JsonNode createNode(String value) {
        return JSON_MAPPER.valueToTree(value);
    }

    @SneakyThrows(IOException.class)
    public static String readFile(String pathToFile) {
        return Resources.toString(Resources.getResource(pathToFile), Charsets.UTF_8);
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
    public static <T> T fromXml(String xml, Class<T> classOfT) {
        return XML_MAPPER.readValue(xml, classOfT);
    }

    @SneakyThrows(IOException.class)
    public static String toXml(Object o) {
        return XML_MAPPER.writeValueAsString(o);
    }
}
