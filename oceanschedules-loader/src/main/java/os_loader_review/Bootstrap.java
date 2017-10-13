package os_loader_review;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.inject.Guice;
import com.google.inject.Injector;
import lombok.extern.slf4j.Slf4j;
import os_loader_review.config.GuiceModule;
import os_loader_review.config.OceanSchedulesLoaderConfig;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Main class for loading OS data into Elastic Search
 */
@Slf4j
public class Bootstrap {
    private static Injector injector;

    /**
     * Starts the process for loading of OS data into Elastic Search
     * @param args - Expects 1 input which is the configuration file for this process
     */
    public static void main(String[] args) {
        if (args == null || args.length != 1 || args[0].isEmpty()) {
            log.error("Missing input. Must provide configuration file");
            System.exit(-1);
        }

        // Start process if config file can be loaded, otherwise exit with error
        OceanSchedulesLoaderConfig osLoaderConfig;
        if ( (osLoaderConfig = loadConfig(args[0])) != null) {
            injector = Guice.createInjector(new GuiceModule(osLoaderConfig));
            loadOceanSchedulesData();
        } else {
            log.error("Could not load configuration file");
            System.exit(-1);
        }
    }

    private static void loadOceanSchedulesData() {
        final OceanSchedulesLoader oceanSchedulesLoader = injector.getInstance(OceanSchedulesLoader.class);
        oceanSchedulesLoader.loadOceanSchedulesData();
    }

    private static OceanSchedulesLoaderConfig loadConfig(String configPath) {
        try {
            if (Files.exists(Paths.get(configPath))) {
                final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
                return mapper.readValue(new File(configPath), OceanSchedulesLoaderConfig.class);
            } else {
                log.error("Could not find file {}", configPath);
            }
        } catch(IOException e) {
            log.error("Error while reading file {}", configPath, e);
        }
        return null;
    }

}
