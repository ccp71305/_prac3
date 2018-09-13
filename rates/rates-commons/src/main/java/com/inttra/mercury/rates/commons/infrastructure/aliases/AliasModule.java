package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.MaerskAliasService;

import java.io.IOException;

public class AliasModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(MaerskAliasService.class).to(MaerskYamlConfigAliasService.class);
    }

    @Provides
    @Singleton
    AliasConfig getAliasConfig(AliasConfigReader aliasConfigProvider) throws IOException {
        return aliasConfigProvider.readConfig("aliases/MaerskAliases.yaml");
    }
}
