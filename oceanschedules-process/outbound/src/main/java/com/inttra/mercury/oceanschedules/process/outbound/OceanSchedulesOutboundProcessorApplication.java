package com.inttra.mercury.oceanschedules.process.outbound;

import io.dropwizard.Application;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

public class OceanSchedulesOutboundProcessorApplication extends Application<OceanSchedulesOutboundProcessorConfiguration> {

    public static void main(final String[] args) throws Exception {
        new OceanSchedulesOutboundProcessorApplication().run(args);
    }

    @Override
    public String getName() {
        return "OSOBProcess";
    }

    @Override
    public void initialize(final Bootstrap<OceanSchedulesOutboundProcessorConfiguration> bootstrap) {
        // TODO: application initialization
    }

    @Override
    public void run(final OceanSchedulesOutboundProcessorConfiguration configuration,
                    final Environment environment) {
        // TODO: implement application
    }

}
