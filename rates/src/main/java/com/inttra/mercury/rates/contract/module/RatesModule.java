package com.inttra.mercury.rates.contract.module;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.contract.config.RatesConfig;
import io.dropwizard.setup.Environment;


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
    }
}

