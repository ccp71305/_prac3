package com.inttra.mercury.oceanschedules.util;

public class SharedUtil {
    public static final String SLASH = "/";

    public static String joinWithSlash(String source, String appendedValue) {
        if (!source.endsWith("/")) {
            source = source + "/";
        }
        return source + appendedValue;
    }
}
