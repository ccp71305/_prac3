package com.inttra.mercury.oceanschedulesloader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.oceanschedulesloader.config.GuiceModule;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;
import lombok.extern.slf4j.Slf4j;

/**
 *
 */
@Slf4j
public class Bootstrap {

    public static void main(String[] args) {
/*
        Properties props = System.getProperties();
        props.setProperty("aws.accessKeyId", "AKIAIAJKGWHZSRGFKZ7A");
        props.setProperty("aws.secretKey", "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");
*/

        try {
            Injector injector = Guice.createInjector(new GuiceModule(loadConfig(args[0])));
            loadOceanSchedulesData(injector);
        } catch (IOException e) {
            log.error("Failed to load Config File " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void loadOceanSchedulesData(Injector injector) {
        final OceanSchedulesLoader oceanSchedulesLoader = injector.getInstance(OceanSchedulesLoader.class);
        oceanSchedulesLoader.loadOceanSchedulesData();
    }

    private static OceanSchedulesLoaderConfig loadConfig(String configPath) throws IOException {
        final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        return mapper.readValue(new FileReader(configPath), OceanSchedulesLoaderConfig.class);
    }

}
