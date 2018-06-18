package com.inttra.mercury.cam;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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

    static {
        JSON_MAPPER.registerModule(new JavaTimeModule());
        JSON_MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        JSON_MAPPER.enable(SerializationFeature.INDENT_OUTPUT);
        JSON_MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    @SneakyThrows(IOException.class)
    public static String readFile(String fileName, Class clz) {
        return prettify(Resources.toString(clz.getResource(fileName), Charsets.UTF_8));
    }

    @SneakyThrows(IOException.class)
    public static String readFile(File file) {
        return prettify(Resources.toString(file.toURI().toURL(), Charsets.UTF_8));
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

    public static HttpResponse executeRequest(Supplier<Response> supplier) throws Exception {
        HttpResponse httpResponse;

        try {
            Response response = supplier.get();
            httpResponse = new HttpResponse(prettify(response.readEntity(String.class)), response.getStatus());
        } catch (WebApplicationException e) {
            Response response = e.getResponse();
            InputStreamReader inputStreamReader = new InputStreamReader(((ByteArrayInputStream) response.getEntity()));
            String responseBody = IOUtils.readLines(inputStreamReader).stream().collect(Collectors.joining("\n"));
            httpResponse = new HttpResponse(responseBody, response.getStatus());
        }

        System.out.println("Received: \n" + httpResponse);

        return httpResponse;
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
}
