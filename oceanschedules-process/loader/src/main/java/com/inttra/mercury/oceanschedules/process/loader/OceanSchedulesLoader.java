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
 * This application will listen to an SQS listener for inbond messages
 * A message represents a carrier to be processes.
 * When a message is read off of the SQS the following tasks will be performed
 * 1. Process staged port-pairs
 * 2. Save current port pair
 * 3. Create and save delta port pairs
 * 4. Generate transshipments
 * 5. Update port pairs with transshipments to Elaticsearch
 */
@Slf4j
public class OceanSchedulesLoader {

    private static InttraServer<OceanSchedulesLoaderConfig> newServer() {
        return InttraServer.<OceanSchedulesLoaderConfig>builder()
                .moduleGenerator(OceanSchedulesLoaderModule::new)
                .configurationClass(OceanSchedulesLoaderConfig.class) // App Config
                .build();
    }

    private static void startListener(OceanSchedulesLoaderConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = new ListenerManager(injector.getInstance(Listener.class));
        env.lifecycle().manage(listenerManager);

        listenerManager.start();

    }

    public static void main(final String[] args) throws Exception {
        InttraServer<OceanSchedulesLoaderConfig> server = newServer();
        server.run(args);

        startListener(server.getConfiguration(), server.getEnvironment(), server.getInjector());
    }

}
