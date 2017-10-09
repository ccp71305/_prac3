package com.inttra.mercury.cam;

import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.util.List;
import java.util.Map;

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
}
