package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Money;

@Singleton
public class RateOutboundEnricher {
    private final MoneyCalculator moneyCalculator;
    private final OceanFreightEnricher oceanFreightEnricher;
    private final ContainerTypeCodeRemover containerTypeCodeRemover;

    @Inject
    public RateOutboundEnricher(MoneyCalculator moneyCalculator, OceanFreightEnricher oceanFreightEnricher,
                                ContainerTypeCodeRemover containerTypeCodeRemover) {
        this.moneyCalculator = moneyCalculator;
        this.oceanFreightEnricher = oceanFreightEnricher;
        this.containerTypeCodeRemover = containerTypeCodeRemover;
    }

    public void enrich(CanonicalRate canonicalRate) {
        oceanFreightEnricher.updatePerOceanFreightCharges(canonicalRate.getCharges());
        containerTypeCodeRemover.remove(canonicalRate);
        Money totalRate = moneyCalculator.calculateTotal(canonicalRate.getCharges());
        canonicalRate.setTotalRate(totalRate);
    }
}
