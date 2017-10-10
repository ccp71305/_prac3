package com.inttra.mercury.cam;

import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.extern.java.Log;
import org.apache.commons.io.IOUtils;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Log
public class TestUtil {

    public static String readFile(String fileName, Class clz) throws IOException {
        return Resources.toString(clz.getResource(fileName), Charsets.UTF_8);
    }

    public static String prettify(String jsonString) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        Object obj;
        if (jsonString.startsWith("[")) {
            obj = gson.fromJson(jsonString, List.class);
        } else {
            obj = gson.fromJson(jsonString, Map.class);
        }
        return gson.toJson(obj);
    }

    public static HttpResponse executeRequest(Supplier<Response> supplier) throws Exception {
        HttpResponse httpResponse;

        try {
            Response response = supplier.get();
            httpResponse = new HttpResponse(response.readEntity(String.class), response.getStatus());
        } catch (WebApplicationException e) {
            Response response = e.getResponse();
            InputStreamReader inputStreamReader = new InputStreamReader(((ByteArrayInputStream) response.getEntity()));
            String responseBody = IOUtils.readLines(inputStreamReader).stream().collect(Collectors.joining("\n"));
            httpResponse = new HttpResponse(responseBody, response.getStatus());
        }

        System.out.println("Received: \n" + httpResponse);

        return httpResponse;
    }
}
