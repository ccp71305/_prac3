package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Money;

@Singleton
public class RateOutboundEnricher {
    private final MoneyCalculator moneyCalculator;

    @Inject
    public RateOutboundEnricher(MoneyCalculator moneyCalculator) {
        this.moneyCalculator = moneyCalculator;
    }

    public void enrich(CanonicalRate canonicalRate) {
        Money totalRate = moneyCalculator.moneyFromCharges(canonicalRate.getCharges());
        canonicalRate.setTotalRate(totalRate);
    }
}
