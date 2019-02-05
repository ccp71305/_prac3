package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import com.inttra.mercury.rates.commons.domain.model.Money;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

@Singleton
public class FxCostChargeEnricher {
    private final FxRatesProvider fxRatesProvider;

    @Inject
    public FxCostChargeEnricher(FxRatesProvider fxRatesProvider) {
        this.fxRatesProvider = fxRatesProvider;
    }

    void enrich(CanonicalCharge canonicalCharge) {
        FxRatesConfig fxRatesConfig = fxRatesProvider.getFxRatesConfig()
                .orElseThrow(() -> new RuntimeException("No fx rates found."));
        Money cost = canonicalCharge.getCost();

        Optional<Double> fxRate;
        if (cost == null || StringUtils.isBlank(cost.getCurrency())) {
            fxRate = Optional.empty();
            canonicalCharge.setCost(fxRatesConfig.getZeroCost());
            canonicalCharge.setBaseCurrencyCost(fxRatesConfig.getZeroCost());
        } else {
            fxRate = fxRatesConfig.getFxRate(Currency.valueOf(cost.getCurrency()));
        }
        if (fxRate.isPresent()) {
            double amount = cost.getAmount();
            canonicalCharge.setFxRate(fxRate.get());
            double baseCurrencyAmount = fxRate.get() * amount;
            canonicalCharge.setBaseCurrencyCost(Money.builder()
                    .amount(baseCurrencyAmount)
                    .currency(fxRatesConfig.getBaseCurrency().name())
                    .build());
        } else {
            canonicalCharge.setBaseCurrencyCost(fxRatesConfig.getZeroCost());
        }
    }

}
