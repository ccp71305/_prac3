package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.Money;

@Singleton
public class AddonOutboundEnricher {
    private final MoneyCalculator moneyCalculator;

    @Inject
    public AddonOutboundEnricher(MoneyCalculator moneyCalculator) {
        this.moneyCalculator = moneyCalculator;
    }

    public void enrich(CanonicalAddon canonicalAddon) {
        Money totalRate = moneyCalculator.moneyFromCharges(canonicalAddon.getCharges());
        canonicalAddon.setTotalRate(totalRate);
    }
}
