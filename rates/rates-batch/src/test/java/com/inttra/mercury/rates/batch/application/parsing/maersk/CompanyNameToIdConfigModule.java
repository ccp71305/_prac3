package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.google.common.collect.ImmutableMap;
import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.aliases.CompanyNameToIdConfig;

public class CompanyNameToIdConfigModule extends AbstractModule {
    @Override
    protected void configure() {
        CompanyNameToIdConfig config = CompanyNameToIdConfig.builder()
                .companyNameToId(ImmutableMap.of("INTTRA", 1000))
                .build();

        bind(CompanyNameToIdConfig.class)
                .annotatedWith(CarrierBindings.MaerskSpecific.class)
                .toInstance(config);
    }
}
