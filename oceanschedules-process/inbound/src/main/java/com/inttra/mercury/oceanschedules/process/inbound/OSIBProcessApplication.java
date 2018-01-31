package com.inttra.mercury.oceanschedules.process.inbound;

import io.dropwizard.Application;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

public class OSIBProcessApplication extends Application<OSIBProcessConfiguration> {

    public static void main(final String[] args) throws Exception {
        new OSIBProcessApplication().run(args);
    }

    @Override
    public String getName() {
        return "OSIBProcess";
    }

    @Override
    public void initialize(final Bootstrap<OSIBProcessConfiguration> bootstrap) {
        // TODO: application initialization
    }

    @Override
    public void run(final OSIBProcessConfiguration configuration,
                    final Environment environment) {
        // TODO: implement application
    }

}
