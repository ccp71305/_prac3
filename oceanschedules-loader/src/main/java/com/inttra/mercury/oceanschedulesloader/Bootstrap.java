package com.inttra.mercury.oceanschedulesloader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.inject.Guice;
import com.google.inject.Injector;
import lombok.extern.slf4j.Slf4j;
import com.inttra.mercury.oceanschedulesloader.config.GuiceModule;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Main class for loading OS data into Elastic Search
 */
@Slf4j
public class Bootstrap {
    private static OceanSchedulesLoaderConfig osLoaderConfig;

    /**
     * Starts the process for loading of OS data into Elastic Search
     * @param args - Expects 1 input which is the configuration file for this process
     */
    public static void main(String[] args)  {
        if (args == null || args.length != 1 || args[0].isEmpty()) {
            log.error("Missing input. Must provide configuration file");
            System.exit(-1);
        }

        try {
            osLoaderConfig = loadConfig(args[0]);
            OceanSchedulesLoader oceanSchedulesLoader = createOSLoader();
            oceanSchedulesLoader.checkForRequiredConfigurations();
            oceanSchedulesLoader.initializeTasks();

            // Execute process
            oceanSchedulesLoader.loadOceanSchedulesData();
        } catch (Exception e) {
            log.error("Error occurred while processing OS data file", e);
            System.exit(-1);
        }
        log.info("Process passed");
    }

    private static OceanSchedulesLoader createOSLoader() {
        // Create OS Loader Processor
        final Injector injector = Guice.createInjector(new GuiceModule(osLoaderConfig));
        return injector.getInstance(OceanSchedulesLoader.class);
    }


    private static OceanSchedulesLoaderConfig loadConfig(String configPath) throws IOException {
        log.info("Mapping YAML to Config Object");
        if (Files.exists(Paths.get(configPath))) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(new File(configPath), OceanSchedulesLoaderConfig.class);
        } else {
            throw new FileNotFoundException("Could not find file " + configPath);
        }
    }

}
