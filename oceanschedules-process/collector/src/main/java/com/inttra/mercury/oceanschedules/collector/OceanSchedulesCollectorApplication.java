package com.inttra.mercury.oceanschedules.collector;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorModule;
import com.inttra.mercury.oceanschedules.process.common.listener.SqsThreadPoolListener;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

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
                .build();

        server.run(args);
        startListeners(server);
        System.exit(0);
    }

    private static void startListeners(InttraServer<OceanSchedulesCollectorConfig> server) throws Exception {
        Injector injector = server.getInjector();
        List<SqsThreadPoolListener> listeners = List.of(
                injector.getInstance(Key.get(SqsThreadPoolListener.class, Names.named("scheduleCollectorHandler")))
        );
        ListenerExecutor listenerExecutor = new ListenerExecutor(listeners);
        listenerExecutor.startListening();
        listenerExecutor.waitForCompletion();
    }

}
