package com.inttra.mercury.rates.api.infrastructure.fxrates.file;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;

import java.io.IOException;

@Singleton
public class StaticFxRatesProviderFactory implements Provider<FxRatesProvider> {
    private final CsvCurrencyReader csvCurrencyReader;

    @Inject
    public StaticFxRatesProviderFactory(CsvCurrencyReader csvCurrencyReader) {
        this.csvCurrencyReader = csvCurrencyReader;
    }

    @Override
    public FxRatesProvider get() {
        try {
            FxRatesConfig fxRatesConfig = csvCurrencyReader.readFxRatesConfig("fxrates/data.csv");
            return new StaticFxRatesProvider(fxRatesConfig);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }
}
