package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.google.common.collect.ImmutableMap;
import com.google.inject.AbstractModule;

public class CompanyNameToIdConfigModule extends AbstractModule {
    @Override
    protected void configure() {
        CompanyNameToIdConfig config = CompanyNameToIdConfig.builder()
                .maerskCompanyNameToId(ImmutableMap.of("INTTRA", 1000))
                .evergreenCompanyNameToId(ImmutableMap.of("INTTRA", 1000))
                .build();

        bind(CompanyNameToIdConfig.class).toInstance(config);
    }
}
