package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.IOException;

class AliasConfigReader {

    AliasConfig readConfig(String path) throws IOException {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());

        AliasConfig config = mapper.readValue(getClass().getClassLoader().getResource(path), AliasConfig.class);

        return config;
    }
}
