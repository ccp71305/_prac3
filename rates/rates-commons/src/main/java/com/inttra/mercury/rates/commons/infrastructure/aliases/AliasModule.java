package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.CompanyToIdLookup;
import com.inttra.mercury.rates.commons.infrastructure.MaerskAliasService;

import java.io.IOException;

public class AliasModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(MaerskAliasService.class).to(MaerskYamlConfigAliasService.class);
    }

    @Provides
    @Singleton
    @CarrierBindings.MaerskSpecific
    AliasConfig getAliasConfig(YamlConfigReader configReader) throws IOException {
        return configReader.readConfig("aliases/MaerskAliases.yaml", AliasConfig.class);
    }

    @Provides
    @Singleton
    @CarrierBindings.MaerskSpecific
    CompanyToIdLookup getMaerskConfig(YamlConfigReader configReader) throws IOException {
        CompanyNameToIdConfig companyNameToIdConfig = configReader.readConfig("aliases/MaerskCompanyLookup.yaml",
                CompanyNameToIdConfig.class);
        return new InclusionCompanyLookup(companyNameToIdConfig);
    }

    @Provides
    @Singleton
    @CarrierBindings.EvergreenSpecific
    CompanyToIdLookup getEvergreenConfig(YamlConfigReader configReader) throws IOException {
        CompanyNameToIdConfig companyNameToIdConfig = configReader.readConfig("aliases/EvergreenCompanyLookup.yaml",
                CompanyNameToIdConfig.class);
        return new InclusionCompanyLookup(companyNameToIdConfig);
    }
}
