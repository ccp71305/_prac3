package com.inttra.mercury.rates.spot.module;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.rates.config.ExternalServiceDefinition;
import com.inttra.mercury.rates.config.RatesConfig;
import io.dropwizard.setup.Environment;


public class SpotRatesModule extends AbstractModule {
    private final RatesConfig ratesConfig;
    private final Environment environment;

    public SpotRatesModule(RatesConfig ratesConfig, Environment environment) {
        this.ratesConfig = ratesConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        if (this.ratesConfig.getSpotRateConfig() != null &&
                this.ratesConfig.getSpotRateConfig().getServices() != null) {
            this.ratesConfig.getSpotRateConfig().getServices().
                    forEach(serviceDefinition ->{
                        bind(ExternalServiceDefinition.class)
                                .annotatedWith(Names.named(serviceDefinition.getName()))
                                .toInstance(serviceDefinition);
                    });
        }
    }
}

