package com.inttra.mercury.shippinginstruction.config;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.module.JestModule;
import io.dropwizard.jdbi.DBIFactory;
import io.dropwizard.setup.Environment;
import org.skife.jdbi.v2.DBI;

import java.time.Clock;

public class SIApplicationInjector extends AbstractModule {

    private SIApplicationConfig siPIApplicationConfig;

    private Environment environment;

    SIApplicationInjector(SIApplicationConfig siPIApplicationConfig, Environment environment) {
        this.siPIApplicationConfig = siPIApplicationConfig;
        this.environment = environment;
    }

    public static SIApplicationInjector generator(SIApplicationConfig bc, Environment environment) {
        return new SIApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        final DBIFactory factory = new DBIFactory();
        try {
            DBI jdbi = factory.build(environment, siPIApplicationConfig.getDataSourceFactory(), "oracle");
            bind(DBI.class).toInstance(jdbi);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

        if (siPIApplicationConfig.getServiceDefinitions() != null) {
            siPIApplicationConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
        bind(Clock.class).toInstance(Clock.systemUTC());
        install(new JestModule(siPIApplicationConfig.getSiElasticSearch()));
    }
}
