package com.inttra.mercury.rates.api.infrastructure.fxrates;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.currencylayer.CurrencyLayerClient;
import com.inttra.mercury.rates.api.infrastructure.fxrates.file.StaticFxRatesProviderFactory;

public class FxRateModule extends AbstractModule {
    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    FxRatesProvider fxRatesProvider(
            CurrencyLayerClient currencyLayerClient,
            StaticFxRatesProviderFactory staticFxRatesProviderFactory) {
        return new FxRatesStaticFileDecorator(
                new FxRatesCacheDecorator(currencyLayerClient),
                staticFxRatesProviderFactory.get()
        );
    }
}
