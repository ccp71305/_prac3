package com.inttra.mercury.oceanschedules.process.inbound;

import io.dropwizard.Application;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

public class OceanSchedulesInboundProcessorApplication extends Application<OceanSchedulesInboundProcessorConfiguration> {

    public static void main(final String[] args) throws Exception {
        new OceanSchedulesInboundProcessorApplication().run(args);
    }

    @Override
    public String getName() {
        return "OSIBProcess";
    }

    @Override
    public void initialize(final Bootstrap<OceanSchedulesInboundProcessorConfiguration> bootstrap) {
        // TODO: application initialization
    }

    @Override
    public void run(final OceanSchedulesInboundProcessorConfiguration configuration,
                    final Environment environment) {
        // TODO: implement application
    }

}
