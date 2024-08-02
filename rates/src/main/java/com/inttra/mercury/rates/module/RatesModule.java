package com.inttra.mercury.rates.module;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.config.RatesConfig;
import io.dropwizard.core.setup.Environment;


public class RatesModule extends AbstractModule {
    private final RatesConfig ratesConfig;
    private final Environment environment;

    public RatesModule(RatesConfig ratesConfig, Environment environment) {
        this.ratesConfig = ratesConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(RatesConfig.class).toInstance(ratesConfig);
        this.ratesConfig.getServiceDefinitions().
                forEach(serviceDefinition ->{
                    bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(serviceDefinition.getName()))
                            .toInstance(serviceDefinition);
                });
    }
}

