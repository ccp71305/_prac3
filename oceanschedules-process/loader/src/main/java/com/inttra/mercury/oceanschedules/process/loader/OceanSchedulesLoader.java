package com.inttra.mercury.oceanschedules.process.loader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Strings;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.module.OceanSchedulesLoaderModule;
import com.inttra.mercury.oceanschedules.process.loader.tasks.StagedPortPairProcessor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * This application will perform the following tasks:
 * 1. Copy current port pairs to previous port pairs
 * 2. Process staged port pairs to current port pairs
 * 3. Calculate changes between current data previous day
 * 4. Generate transshipments
 * 5. Upload final results to ElasticSearch
 */
@Slf4j
public class OceanSchedulesLoader {

    private static OceanSchedulesLoaderConfig loadConfigFile(String configPath) throws IOException {
        if (Files.exists(Paths.get(configPath))) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(new File(configPath), OceanSchedulesLoaderConfig.class);
        } else {
            throw new FileNotFoundException("Could not find file :" + configPath);
        }
    }

    public static void main(final String[] args) throws Exception{
        try {
            if (args == null || args.length == 0 || Strings.isNullOrEmpty(args[0])) {
                throw new IllegalArgumentException("Missing input. Must provide configuration file");
            }
            if (args.length > 1) {
                throw new IllegalArgumentException("Expected only one input, for configuration file");
            }

            OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig = loadConfigFile(args[0]);
            final Injector injector = Guice.createInjector(new OceanSchedulesLoaderModule(oceanSchedulesLoaderConfig));
            startStageProcessor(injector);

            log.info("PROCESS COMPLETED SUCCESSFULLY");

        } catch (Exception e) {
            log.error("PROCESS FAILED", e);
            throw e;
        }
    }

    private static void startStageProcessor(final Injector injector) throws Exception {
        StagedPortPairProcessor processor = injector.getInstance(StagedPortPairProcessor.class);
        processor.start();
    }

}
