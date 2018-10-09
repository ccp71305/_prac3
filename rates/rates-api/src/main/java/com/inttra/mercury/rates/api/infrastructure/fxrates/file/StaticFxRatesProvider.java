package com.inttra.mercury.rates.api.infrastructure.fxrates.file;

import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;

import java.util.Optional;

class StaticFxRatesProvider implements FxRatesProvider {
    private final FxRatesConfig fxRatesConfig;

    StaticFxRatesProvider(FxRatesConfig fxRatesConfig) {
        this.fxRatesConfig = fxRatesConfig;
    }

    @Override
    public Optional<FxRatesConfig> getFxRatesConfig() {
        return Optional.of(fxRatesConfig);
    }
}
