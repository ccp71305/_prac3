package com.inttra.mercury.cam;

import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import org.apache.commons.io.IOUtils;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.Response;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class TestUtil {

    private final static Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .create();

    public static String readFile(String fileName, Class clz) throws IOException {
        return prettify(Resources.toString(clz.getResource(fileName), Charsets.UTF_8));
    }

    public static String prettify(String jsonString) {
        Object obj;
        if (jsonString.startsWith("[")) {
            obj = GSON.fromJson(jsonString, List.class);
        } else {
            obj = GSON.fromJson(jsonString, Map.class);
        }
        return GSON.toJson(obj);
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

    public static <T> T fromJson(String json, Class<T> classOfT) {
        return GSON.fromJson(json, classOfT);
    }

    public static <T> T fromJson(String json, GenericType<T> genericType) {
        return GSON.fromJson(json, genericType.getType());
    }

    public static String toJson(Object o) {
        return GSON.toJson(o);
    }

    static class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {

        public JsonElement serialize(LocalDate date, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(date.format(DateTimeFormatter.ISO_LOCAL_DATE));
        }

        @Override
        public LocalDate deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return LocalDate.parse(jsonElement.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE);
        }
    }
}
