package com.inttra.mercury.oceanschedules.util;

import java.util.Map;

public class SharedUtil {
    public static final String SLASH = "/";

    public static String joinWithSlash(String source, String appendedValue) {
        if (!source.endsWith("/")) {
            source = source + "/";
        }
        return source + appendedValue;
    }

    public static <T> T getValueFromMap(String key, Map<String, Object> map) {
        return (T) map.get(key);
    }
}
