package com.inttra.mercury.vas.common;

public class SharedUtil {
    public static final String SLASH = "/";

    public static String joinWithSlash(String source, String appendedValue) {
        if (source == null) {
            throw new IllegalArgumentException("Source cannot be null");
        }
        if (appendedValue == null) {
            throw new IllegalArgumentException("AppendedValue cannot be null");
        }
        if (!source.endsWith(SLASH)) {
            source = source + SLASH;
        }
        return source + appendedValue;
    }

}
