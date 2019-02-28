package com.inttra.mercury.rates.commons.application.aliasing;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.application.aliasing.config.ChargeCodeDescriptionConfig;
import com.inttra.mercury.rates.commons.application.aliasing.config.CompanyNameToIdConfig;
import com.inttra.mercury.rates.commons.application.aliasing.config.ContainerCodeToInttraConfig;
import com.inttra.mercury.rates.commons.application.aliasing.config.MoveTypeToInttraConfig;
import com.inttra.mercury.rates.commons.application.aliasing.config.RateBasisToInttraConfig;
import com.inttra.mercury.rates.commons.application.aliasing.config.TradeLaneDescriptionConfig;
import com.inttra.mercury.rates.commons.application.aliasing.config.UnlocCodeToAliasConfig;
import com.inttra.mercury.rates.commons.application.aliasing.configlookup.ConfigChargeCodeToDescriptionLookup;
import com.inttra.mercury.rates.commons.application.aliasing.configlookup.ConfigCompanyToIdLookup;
import com.inttra.mercury.rates.commons.application.aliasing.configlookup.ConfigContainerCodeToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.configlookup.ConfigMoveTypeToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.configlookup.ConfigRateBasisToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.configlookup.ConfigTradeLaneToDescriptionLookup;
import com.inttra.mercury.rates.commons.application.aliasing.configlookup.ConfigUnlocCodeToAliasLookup;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;

import java.io.IOException;

public class AliasModule extends AbstractModule {
    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    @CarrierBindings.EvergreenSpecific
    TradeLaneToDescriptionLookup getEvergreenTradeLaneDescriptionLookup(YamlConfigReader configReader) throws IOException {
        TradeLaneDescriptionConfig config = configReader.readConfig("aliases/EvergreenTradeLaneDescription.yaml",
                TradeLaneDescriptionConfig.class);
        return new ConfigTradeLaneToDescriptionLookup(config);
    }

    @Provides
    @Singleton
    @CarrierBindings.MaerskSpecific
    TradeLaneToDescriptionLookup getMaerskTradeLaneDescriptionLookup(YamlConfigReader configReader) throws IOException {
        TradeLaneDescriptionConfig config =  configReader.readConfig("aliases/MaerskTradeLaneDescription.yaml",
                TradeLaneDescriptionConfig.class);
        return new ConfigTradeLaneToDescriptionLookup(config);
    }

    @Provides
    @Singleton
    @CarrierBindings.EvergreenSpecific
    CompanyToIdLookup getEvergreenCompanyToIdLookup(@CarrierBindings.EvergreenSpecific
                                                            CompanyNameToIdConfig evergreenCompanyNameToIdConfig) {
        return new ConfigCompanyToIdLookup(evergreenCompanyNameToIdConfig.getCompanyNameToId());
    }

    @Provides
    @Singleton
    @CarrierBindings.MaerskSpecific
    CompanyToIdLookup getMaerskCompanyToIdLookup(@CarrierBindings.MaerskSpecific CompanyNameToIdConfig companyNameToIdConfig) {
        return new ConfigCompanyToIdLookup(companyNameToIdConfig.getCompanyNameToId());
    }

    @Provides
    @Singleton
    @CarrierBindings.MaerskSpecific
    ChargeCodeToDescriptionLookup getMaerskChargeCodeToDescriptionLookup(YamlConfigReader configReader) throws IOException {
        ChargeCodeDescriptionConfig config = configReader.readConfig("aliases/MaerskChargeCodeDescription.yaml",
                ChargeCodeDescriptionConfig.class);
        return new ConfigChargeCodeToDescriptionLookup(config);
    }

    @Provides
    @Singleton
    @CarrierBindings.MaerskSpecific
    ContainerCodeToInttraLookup getMaerskContainerCodeToInttraLookup(YamlConfigReader configReader) throws IOException {
        ContainerCodeToInttraConfig config = configReader.readConfig("aliases/MaerskContainerCodeToInttra.yaml",
                ContainerCodeToInttraConfig.class);
        return new ConfigContainerCodeToInttraLookup(config);
    }

    @Provides
    @Singleton
    @CarrierBindings.MaerskSpecific
    MoveTypeToInttraLookup getMaerskMoveTypeToInttraLookup(YamlConfigReader configReader) throws IOException {
        MoveTypeToInttraConfig config = configReader.readConfig("aliases/MaerskMoveTypeToInttra.yaml", MoveTypeToInttraConfig.class);
        return new ConfigMoveTypeToInttraLookup(config);
    }

    @Provides
    @Singleton
    @CarrierBindings.MaerskSpecific
    RateBasisToInttraLookup getMaerskRateBasisToInttraLookup(YamlConfigReader configReader) throws IOException {
        RateBasisToInttraConfig config = configReader.readConfig("aliases/MaerskRateBasisToInttra.yaml", RateBasisToInttraConfig.class);
        return new ConfigRateBasisToInttraLookup(config);
    }

    @Provides
    @Singleton
    @CarrierBindings.MaerskSpecific
    UnlocCodeToAliasLookup getMaerskUnlocCodeToAliasLookup(YamlConfigReader configReader) throws IOException {
        UnlocCodeToAliasConfig config = configReader.readConfig("aliases/MaerskUnlocCodeToAlias.yaml", UnlocCodeToAliasConfig.class);
        return new ConfigUnlocCodeToAliasLookup(config);
    }
}
