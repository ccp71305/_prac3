package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.ChargeRateBasis;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import com.inttra.mercury.rates.commons.domain.model.Money;

import java.util.List;
import java.util.Optional;

@Singleton
public class RateOutboundEnricher {
    private final FxRatesProvider fxRatesProvider;

    @Inject
    public RateOutboundEnricher(FxRatesProvider fxRatesProvider) {
        this.fxRatesProvider = fxRatesProvider;
    }

    public void enrich(CanonicalRate canonicalRate) {
        Money totalRate = calculateTotalRate(canonicalRate.getCharges());
        canonicalRate.setTotalRate(totalRate);
    }

    private Money calculateTotalRate(List<CanonicalCharge> canonicalCharges) {
        FxRatesConfig fxRatesConfig = fxRatesConfig();
        if (canonicalCharges != null) {
            double totalBaseCurrencyAmount = 0;
            for (CanonicalCharge canonicalCharge : canonicalCharges) {
                double amount = canonicalCharge.getCost().getAmount();
                Optional<Double> fxRate = fxRatesConfig.getFxRate(Currency.valueOf(canonicalCharge.getCost().getCurrency()));
                if (fxRate.isPresent()) {
                    canonicalCharge.setFxRate(fxRate.get());
                    double baseCurrencyAmount = fxRate.get() * amount;
                    canonicalCharge.setBaseCurrencyCost(Money.builder()
                            .amount(baseCurrencyAmount)
                            .currency(fxRatesConfig.getBaseCurrency().name())
                            .build());
                    if (includeInTotalPrice(canonicalCharge)) {
                        totalBaseCurrencyAmount += baseCurrencyAmount;
                    }
                }
            }
            return Money.builder()
                    .amount(totalBaseCurrencyAmount)
                    .currency(fxRatesConfig.getBaseCurrency().name())
                    .build();
        }
        return Money.builder()
                .amount(0)
                .currency(fxRatesConfig.getBaseCurrency().name())
                .build();
    }

    private FxRatesConfig fxRatesConfig() {
        return fxRatesProvider.getFxRatesConfig()
                .orElseThrow(() -> new RuntimeException("No fx rates found."));
    }

    private boolean includeInTotalPrice(CanonicalCharge canonicalCharge) {
        return ChargeRateBasis.PER_CONTAINER.name().equalsIgnoreCase(canonicalCharge.getRateBasis())
                && (notIncludedIntoBaseRate(canonicalCharge)
                || ChargeCodes.BAS.name().equals(canonicalCharge.getCode()));
    }

    private boolean notIncludedIntoBaseRate(CanonicalCharge canonicalCharge) {
        return canonicalCharge.isApplicable() && !canonicalCharge.isIncluded();
    }
}
