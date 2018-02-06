package com.inttra.mercury.oceanschedules.process.inbound;

import com.google.inject.AbstractModule;
import io.dropwizard.setup.Environment;

/**
 *
 */
public class OceanSchedulesInboundProcessInjector extends AbstractModule {

    private final OceanSchedulesInboundProcessorConfiguration configuration;
    private final Environment environment;

    public OceanSchedulesInboundProcessInjector(OceanSchedulesInboundProcessorConfiguration config,
                                                Environment environment) {
        this.configuration = config;
        this.environment = environment;
    }

    public static OceanSchedulesInboundProcessInjector generator(OceanSchedulesInboundProcessorConfiguration config,
                                                                 Environment environment) {
        return new OceanSchedulesInboundProcessInjector(config, environment);
    }


    @Override
    protected void configure() {

    }
}
