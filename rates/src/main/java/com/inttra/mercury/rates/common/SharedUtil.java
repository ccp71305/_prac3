package com.inttra.mercury.rates.common;

import java.io.IOException;
import java.io.InputStream;
import java.util.Scanner;

public class SharedUtil {
    public static final String SLASH = "/";
    public static final String EMPTY_RESULT = "";
    private SharedUtil(){
          throw new IllegalStateException("Utility class");
    }
    public static String joinWithSlash(String source, String appendedValue) {
        if (!source.endsWith(SLASH)) {
            source = source + SLASH;
        }
        return source + appendedValue;
    }

    public static String getResourceAsString(ClassLoader classLoader, String resource) {
        try (InputStream inputStream = classLoader.getResourceAsStream(resource);
             Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        } catch (IOException e) {
            throw new IllegalArgumentException(String.format("Could not access resource %s", resource), e);
        }
    }

}
