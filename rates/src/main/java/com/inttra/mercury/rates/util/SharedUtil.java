package com.inttra.mercury.rates.util;

public class SharedUtil {
    public static final String SLASH = "/";
    public static final String EMPTY_RESULT = "";

    public static String joinWithSlash(String source, String appendedValue) {
        if (!source.endsWith(SLASH)) {
            source = source + SLASH;
        }
        return source + appendedValue;
    }
}
