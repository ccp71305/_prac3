package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.ChargeRateBasis;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import com.inttra.mercury.rates.commons.domain.model.Money;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;

@Singleton
public class MoneyCalculator {
    private final FxRatesProvider fxRatesProvider;

    @Inject
    public MoneyCalculator(FxRatesProvider fxRatesProvider) {
        this.fxRatesProvider = fxRatesProvider;
    }

    public Money calculateTotal(List<CanonicalCharge> charges) {
        FxRatesConfig fxRatesConfig = fxRatesConfig();
        if (charges != null) {
            double totalBaseCurrencyAmount = 0;
            for (CanonicalCharge canonicalCharge : charges) {
                Money cost = canonicalCharge.getCost();
                Optional<Double> fxRate;
                if (cost == null || StringUtils.isBlank(cost.getCurrency())) {
                    fxRate = Optional.empty();
                    canonicalCharge.setCost(Money.builder()
                            .amount(0)
                            .currency(fxRatesConfig.getBaseCurrency().name())
                            .build());
                    canonicalCharge.setBaseCurrencyCost(Money.builder()
                            .amount(0)
                            .currency(fxRatesConfig.getBaseCurrency().name())
                            .build());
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
        return (ChargeRateBasis.PER_CONTAINER.name().equalsIgnoreCase(canonicalCharge.getRateBasis())
                || ChargeRateBasis.PER_OCEAN_FREIGHT.name().equalsIgnoreCase(canonicalCharge.getRateBasis()))
                && (notIncludedIntoBaseRate(canonicalCharge) || ChargeCodes.isBaseCharge(canonicalCharge.getCode()));
    }

    private boolean notIncludedIntoBaseRate(CanonicalCharge canonicalCharge) {
        return canonicalCharge.isApplicable() && !canonicalCharge.isIncluded();
    }
}
