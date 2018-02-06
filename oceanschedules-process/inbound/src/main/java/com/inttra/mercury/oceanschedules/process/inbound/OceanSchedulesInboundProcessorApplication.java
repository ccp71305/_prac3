package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.inttra.mercury.InttraServer;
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

    public static void main(final String[] args) throws Exception {
        newServer().run(args);
    }

}
