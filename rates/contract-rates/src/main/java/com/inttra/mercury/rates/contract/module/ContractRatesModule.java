package com.inttra.mercury.rates.contract.module;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.contract.config.ContractRatesConfig;
import io.dropwizard.setup.Environment;


public class ContractRatesModule extends AbstractModule {
    private final ContractRatesConfig contractRatesConfig;
    private final Environment environment;

    public ContractRatesModule(ContractRatesConfig contractRatesConfig, Environment environment) {
        this.contractRatesConfig = contractRatesConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(ContractRatesConfig.class).toInstance(contractRatesConfig);
    }
}

