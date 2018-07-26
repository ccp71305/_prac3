package com.inttra.mercury.rates.bb.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.jaxrs.xml.JacksonXMLProvider;
import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class TestUtil {

    private final static ObjectMapper JSON_MAPPER = new ObjectMapper();
    private final static XmlMapper xmlMapper = new XmlMapper();

    static {
        JSON_MAPPER.registerModule(new JavaTimeModule());
        xmlMapper.findAndRegisterModules();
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
        return xmlMapper.readValue(xml, classOfT);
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
}
