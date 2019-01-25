package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Money;

@Singleton
public class RateOutboundEnricher {
    private final MoneyCalculator moneyCalculator;
    private final OceanFreightEnricher oceanFreightEnricher;

    @Inject
    public RateOutboundEnricher(MoneyCalculator moneyCalculator, OceanFreightEnricher oceanFreightEnricher) {
        this.moneyCalculator = moneyCalculator;
        this.oceanFreightEnricher = oceanFreightEnricher;
    }

    public void enrich(CanonicalRate canonicalRate) {
        oceanFreightEnricher.updatePerOceanFreightCharges(canonicalRate.getCharges());
        Money totalRate = moneyCalculator.moneyFromCharges(canonicalRate.getCharges());
        canonicalRate.setTotalRate(totalRate);
    }
}
