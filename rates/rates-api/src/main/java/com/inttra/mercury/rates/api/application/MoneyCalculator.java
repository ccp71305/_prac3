package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.ChargeRateBasis;
import com.inttra.mercury.rates.commons.domain.model.Money;

import java.util.List;

@Singleton
public class MoneyCalculator {
    private final FxCostChargeEnricher fxCostChargeEnricher;
    private final FxRatesProvider fxRatesProvider;

    @Inject
    public MoneyCalculator(FxCostChargeEnricher fxCostChargeEnricher, FxRatesProvider fxRatesProvider) {
        this.fxCostChargeEnricher = fxCostChargeEnricher;
        this.fxRatesProvider = fxRatesProvider;
    }

    public Money calculateTotal(List<CanonicalCharge> charges) {
        FxRatesConfig fxRatesConfig = fxRatesProvider.getFxRatesConfig()
                .orElseThrow(() -> new RuntimeException("No fx rates found."));
        if (charges == null) {
            return fxRatesConfig.getZeroCost();
        }
        double totalBaseCurrencyAmount = 0;
        for (CanonicalCharge canonicalCharge : charges) {
            fxCostChargeEnricher.enrich(canonicalCharge);
            if (includeInTotalPrice(canonicalCharge)) {
                totalBaseCurrencyAmount += canonicalCharge.getBaseCurrencyCost().getAmount();
            }
        }
        return Money.builder()
                .amount(totalBaseCurrencyAmount)
                .currency(fxRatesConfig.getBaseCurrency().name())
                .build();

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
