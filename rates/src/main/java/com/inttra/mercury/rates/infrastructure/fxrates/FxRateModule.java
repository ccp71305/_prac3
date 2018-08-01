package com.inttra.mercury.rates.infrastructure.fxrates;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.inttra.mercury.rates.infrastructure.FxRatesProvider;

import java.io.IOException;

public class FxRateModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(FxRatesProvider.class).to(StaticFxRatesProvider.class);
    }

    @Provides
    FxRatesConfig getFxRateConfig(CsvCurrencyReader csvCurrencyReader) throws IOException {
        return csvCurrencyReader.readFxRatesConfig("fxrates/data.csv");
    }
}
