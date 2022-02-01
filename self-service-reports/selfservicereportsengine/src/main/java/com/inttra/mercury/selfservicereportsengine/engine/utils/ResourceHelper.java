package com.inttra.mercury.selfservicereportsengine.engine.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Scanner;

public class ResourceHelper {
    public static String getResourceAsString(String resource) throws IOException {
        try (InputStream inputStream = ResourceHelper.class.getClassLoader().getResourceAsStream(resource);
             Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
    }

    public static final InputStream getResource(String resource) {
        return ResourceHelper.class.getClassLoader().getResourceAsStream(resource);
    }
}
