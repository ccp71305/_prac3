package com.inttra.mercury.oceanschedules.collector;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorModule;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

/**
 * Represents a DropWizard web service that operates on {@link OceanSchedulesCollectorApplication} resources.
 */
@Slf4j
public class OceanSchedulesCollectorApplication {
    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {
        log.info("Starting OS Collector application ...");

        InttraServer<OceanSchedulesCollectorConfig> server = InttraServer.<OceanSchedulesCollectorConfig>builder()
                .configurationClass(OceanSchedulesCollectorConfig.class)
                .moduleGenerator(OceanSchedulesCollectorModule::new)
                .postSetupHook(OceanSchedulesCollectorApplication::startListeners)
                .build();
        server.run(args);
    }

    //TODO: Add implementation
    private static void startListeners(OceanSchedulesCollectorConfig config, Environment env, Injector injector)
            throws Exception {
        log.debug("Post Hook");
    }

}
