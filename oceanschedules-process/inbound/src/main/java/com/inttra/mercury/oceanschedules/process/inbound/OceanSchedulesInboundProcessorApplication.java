package com.inttra.mercury.oceanschedules.process.inbound;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.listener.support.ListenerManager;
import com.inttra.mercury.util.CollectionSupport;
import io.dropwizard.Application;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

import javax.ws.rs.ForbiddenException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.List;

public class OceanSchedulesInboundProcessorApplication {

    public static InttraServer<OceanSchedulesInboundProcessorConfiguration> newServer() {
        return InttraServer.<OceanSchedulesInboundProcessorConfiguration>builder()
                .moduleGenerator(OceanSchedulesInboundProcessInjector::generator)
                //.command(new CreateTables())
                // .tasks() // Custom Tasks.
                // .bundle(Assets) // Include Asset Bundle
                //.exceptionMappers() // Custom Exception Mappers
                .configurationClass(OceanSchedulesInboundProcessorConfiguration.class) // App Config
                //.resources(CollectionSupport.list()) // Jersey Resources
                .build();
    }

    private static void startListener(OceanSchedulesInboundProcessorConfiguration config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = new ListenerManager(injector.getInstance(Listener.class));
        env.lifecycle().manage(listenerManager);

        listenerManager.start();

    }

    public static void main(final String[] args) throws Exception {
        InttraServer<OceanSchedulesInboundProcessorConfiguration> server = newServer();
        server.run(args);

     //   startListener(server.getConfiguration(), server.getEnvironment(), server.getInjector());

        Injector injector = server.getInjector();
        JsonMapper jsonMapper = injector.getInstance(JsonMapper.class);
        jsonMapper.getCanonicalObject("");
    }

}
