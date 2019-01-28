package com.inttra.mercury.rates.api.application;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.api.v1.RateBasis;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.model.Percentage;

import java.util.List;
import java.util.Optional;

@Singleton
class OceanFreightEnricher {
    private static final int HUNDRED_PERCENT = 100;

    void updatePerOceanFreightCharges(List<CanonicalCharge> charges) {
        Optional<CanonicalCharge> freightChargeOptional = charges.stream()
                .filter(charge -> ChargeCodes.OF.getChargeCode().equals(charge.getCode()))
                .findFirst();

        if (freightChargeOptional.isPresent()) {
            CanonicalCharge freightCharge = freightChargeOptional.get();
            charges.stream()
                    .filter(charge -> RateBasis.PER_OCEAN_FREIGHT.name().equals(charge.getRateBasis()))
                    .forEach(charge -> calculatePercentage(freightCharge, charge));
        }
    }

    private void calculatePercentage(CanonicalCharge freightCharge, CanonicalCharge charge) {
        Percentage percentage = charge.getPercentage();
        if (percentage != null && freightCharge.getCost() != null) {
            charge.setCost(Money.builder()
                    .currency(freightCharge.getCost().getCurrency())
                    .amount(percentage.getPercentage() / HUNDRED_PERCENT * freightCharge.getCost().getAmount())
                    .build());
        }
    }
}
