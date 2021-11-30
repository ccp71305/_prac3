package com.inttra.mercury.visibility.lambda;

import java.util.function.Function;

public class HandlerSupport {
    public static final String ENVIRONMENT = "env";

    public static String getEnvironment() {
        return getenv(ENVIRONMENT, x -> x);
    }

    public static <T> T getenv(String key, Function<String, T> convert) {
        String value = System.getenv(key);
        if (value != null && value.trim().length() > 0) {
            try {
                return convert.apply(value);
            } catch (Exception e) {
                throw new IllegalArgumentException(String.format("Environment setting for '%s' could not be retrieved", key), e);
            }
        } else {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
        }
    }

}
