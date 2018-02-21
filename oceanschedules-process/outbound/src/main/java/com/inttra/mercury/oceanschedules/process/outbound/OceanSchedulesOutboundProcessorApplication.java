package com.inttra.mercury.oceanschedules.process.outbound;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.support.ListenerManager;
import io.dropwizard.setup.Environment;

public class OceanSchedulesOutboundProcessorApplication {

    public static InttraServer<OceanSchedulesOutboundProcessorConfiguration> newServer() {
        return InttraServer.<OceanSchedulesOutboundProcessorConfiguration>builder()
                .moduleGenerator(OceanSchedulesOutboundProcessInjector::generator)
                //.command(new CreateTables())
                // .tasks() // Custom Tasks.
                // .bundle(Assets) // Include Asset Bundle
                //.exceptionMappers() // Custom Exception Mappers
                .configurationClass(OceanSchedulesOutboundProcessorConfiguration.class) // App Config
                //.resources(CollectionSupport.list()) // Jersey Resources
                .build();
    }

    private static void startListener(OceanSchedulesOutboundProcessorConfiguration config,
            Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = new ListenerManager(injector.getInstance(
                Listener.class));
        env.lifecycle().manage(listenerManager);

        listenerManager.start();

    }

    public static void main(final String[] args) throws Exception {
        InttraServer<OceanSchedulesOutboundProcessorConfiguration> server = newServer();
        server.run(args);
        startListener(server.getConfiguration(), server.getEnvironment(), server.getInjector());
    }

}
