package com.inttra.mercury.oceanschedules.process.outbound;

import io.dropwizard.Application;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

public class OSOBProcessApplication extends Application<OSOBProcessConfiguration> {

    public static void main(final String[] args) throws Exception {
        new OSOBProcessApplication().run(args);
    }

    @Override
    public String getName() {
        return "OSOBProcess";
    }

    @Override
    public void initialize(final Bootstrap<OSOBProcessConfiguration> bootstrap) {
        // TODO: application initialization
    }

    @Override
    public void run(final OSOBProcessConfiguration configuration,
                    final Environment environment) {
        // TODO: implement application
    }

}
