package com.inttra.mercury.rates.api.infrastructure.aliases;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.inttra.mercury.rates.api.infrastructure.AliasService;

import java.io.IOException;

public class AliasModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(AliasService.class).to(MaerskAliasService.class);
    }

    @Provides
    AliasConfig getFxRateConfig(AliasConfigReader aliasConfigProvider) throws IOException {
        return aliasConfigProvider.readConfig("aliases/MaerskAliases.yaml");
    }
}
