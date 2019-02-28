package com.inttra.mercury.rates.commons.application.aliasing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.inject.Singleton;

import java.io.IOException;

@Singleton
public class YamlConfigReader {
    private final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());

    public <T> T readConfig(String path, Class<T> classType) throws IOException {
        return mapper.readValue(getClass().getClassLoader().getResource(path), classType);
    }
}
