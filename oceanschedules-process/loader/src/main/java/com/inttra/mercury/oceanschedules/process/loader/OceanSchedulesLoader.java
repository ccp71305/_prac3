package com.inttra.mercury.oceanschedules.process.loader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Strings;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.support.ListenerManager;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.module.OceanSchedulesLoaderModule;
import com.inttra.mercury.oceanschedules.process.loader.tasks.StagedPortPairProcessor;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * This application will listen to an SQS listener for inbound messages
 * A message represents a carrier to be processed.
 * When a message is read off of the SQS the following tasks will be performed
 * 1. Process staged port-pairs
 * 2. Save current port pair
 * 3. Create and save delta port pairs
 * 4. Generate transshipments
 * 5. Update port pairs with transshipments to Elaticsearch
 */
@Slf4j
public class OceanSchedulesLoader {

    private static OceanSchedulesLoaderConfig loadConfig(String configPath) throws IOException {
        log.info("Mapping YAML to Config Object");
        if (Files.exists(Paths.get(configPath))) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(new File(configPath), OceanSchedulesLoaderConfig.class);
        } else {
            throw new FileNotFoundException("Could not find file :" + configPath);
        }
    }

    public static void main(final String[] args) throws Exception {
        if (args == null || args.length != 1 || Strings.isNullOrEmpty(args[0])) {
            throw new IllegalArgumentException("Must provide at most one configuration file");
        }
        OceanSchedulesLoaderConfig osLoaderConfig = loadConfig(args[0]);
        Listener sqsListener = null;
        try {
            final Injector injector = Guice.createInjector(new OceanSchedulesLoaderModule(osLoaderConfig));
            sqsListener  = injector.getInstance(Listener.class);
            sqsListener.startup();
        } finally {
            if (sqsListener != null ) {
                sqsListener.shutdown();
            }
        }

    }

}
