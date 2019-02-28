package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.google.common.collect.ImmutableMap;
import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.commons.application.aliasing.config.CompanyNameToIdConfig;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;

public class CompanyNameToIdConfigModule extends AbstractModule {
    @Override
    protected void configure() {
        CompanyNameToIdConfig maerskConfig = CompanyNameToIdConfig.builder()
                .companyNameToId(ImmutableMap.of("INTTRA", 1000))
                .build();
        CompanyNameToIdConfig evergreenConfig = CompanyNameToIdConfig.builder()
                .companyNameToId(ImmutableMap.of("INTTRA", 1000))
                .build();

        bind(CompanyNameToIdConfig.class)
                .annotatedWith(CarrierBindings.MaerskSpecific.class)
                .toInstance(maerskConfig);
        bind(CompanyNameToIdConfig.class)
                .annotatedWith(CarrierBindings.EvergreenSpecific.class)
                .toInstance(evergreenConfig);
    }
}
