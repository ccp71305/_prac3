package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.Money;

@Singleton
public class AddonOutboundEnricher {
    private final MoneyCalculator moneyCalculator;
    private final TradeLaneDescriptionEnricher tradeLaneDescriptionEnricher;

    @Inject
    public AddonOutboundEnricher(MoneyCalculator moneyCalculator, TradeLaneDescriptionEnricher tradeLaneDescriptionEnricher) {
        this.moneyCalculator = moneyCalculator;
        this.tradeLaneDescriptionEnricher = tradeLaneDescriptionEnricher;
    }

    public void enrich(CanonicalAddon canonicalAddon) {
        Money totalRate = moneyCalculator.calculateTotal(canonicalAddon.getCharges());
        canonicalAddon.setTotalRate(totalRate);
        tradeLaneDescriptionEnricher.enrichWithTradeLaneDesription(canonicalAddon);
    }
}
