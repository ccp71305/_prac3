package com.inttra.mercury.rates.api.infrastructure;

import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;

import java.util.Optional;

public interface FxRatesProvider {
    Optional<FxRatesConfig> getFxRatesConfig();
}
