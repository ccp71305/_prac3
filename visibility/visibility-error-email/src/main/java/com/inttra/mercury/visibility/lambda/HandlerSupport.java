package com.inttra.mercury.visibility.lambda;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.inttra.mercury.visibility.common.config.VisibilityApplicationConfig;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;

import java.io.InputStream;
import java.util.function.Function;

public class HandlerSupport {
    public static final String ENVIRONMENT = "env";

    public static String getEnvironment() {
        return getenv(ENVIRONMENT, x -> x);
    }

    public static VisibilityApplicationConfig loadConfig(String env) throws ProcessingException {
        String path = "conf" + env + "config.yaml";
        final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        try (InputStream inputStream = HandlerSupport.class.getClassLoader().getResourceAsStream(path)) {
            return mapper.readValue(inputStream, VisibilityApplicationConfig.class);
        } catch (Exception e) {
            throw new ProcessingException(e);
        }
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
