package com.inttra.mercury.oceanschedules.process.outbound;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.support.ListenerManager;
import io.dropwizard.setup.Environment;

public class OceanSchedulesOutboundProcessorApplication {

    public static void main(final String[] args) throws Exception {
        InttraServer<OceanSchedulesOutboundProcessorConfiguration> server =
                getConfiguredInttraServer();
        server.run(args);
        startListener(server.getEnvironment(), server.getInjector());
    }

    private static InttraServer<OceanSchedulesOutboundProcessorConfiguration> getConfiguredInttraServer() {
        return InttraServer.<OceanSchedulesOutboundProcessorConfiguration>builder()
                .moduleGenerator(OceanSchedulesOutboundProcessInjector::new)
                .configurationClass(OceanSchedulesOutboundProcessorConfiguration.class)
                .build();
    }

    private static void startListener(Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = new ListenerManager(injector.getInstance(
                Listener.class));
        env.lifecycle().manage(listenerManager);

        listenerManager.start();

    }

}
