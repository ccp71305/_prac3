package com.inttra.mercury.rates.api.infrastructure.fxrates;

import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
class FxRatesStaticFileDecorator implements FxRatesProvider {
    private final FxRatesProvider fxRatesProvider;
    private final FxRatesProvider staticFxRatesProvider;

    FxRatesStaticFileDecorator(
            FxRatesProvider fxRatesProvider,
            FxRatesProvider staticFxRatesProvider) {
        this.fxRatesProvider = fxRatesProvider;
        this.staticFxRatesProvider = staticFxRatesProvider;
    }

    @Override
    public Optional<FxRatesConfig> getFxRatesConfig() {
        Optional<FxRatesConfig> fxRatesConfig = fxRatesProvider.getFxRatesConfig();
        if (fxRatesConfig.isPresent()) {
            return fxRatesConfig;
        }

        log.warn("Could not retrieve the fx rates from Currency Layer. Using static fx rates.");
        return staticFxRatesProvider.getFxRatesConfig();
    }
}
