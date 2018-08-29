package com.inttra.mercury.rates.api.infrastructure.fxrates;

import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.commons.domain.model.Currency;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Optional;

@Singleton
public class StaticFxRatesProvider implements FxRatesProvider {
    private final FxRatesConfig fxRatesConfig;

    @Inject
    StaticFxRatesProvider(FxRatesConfig fxRatesConfig) {
        this.fxRatesConfig = fxRatesConfig;
    }

    @Override
    public Optional<Double> getFxRate(Currency currencyCode) {
        if (currencyCode == null) {
            return Optional.empty();
        }
        return fxRatesConfig.getFxRateList().stream()
                .filter(rate -> rate.getCurrencyCode().equalsIgnoreCase(currencyCode.name()))
                .findFirst().map(FxRate::getUsdPerUnit);
    }

    @Override
    public Currency getBaseCurrency() {
        return Currency.USD;
    }
}
