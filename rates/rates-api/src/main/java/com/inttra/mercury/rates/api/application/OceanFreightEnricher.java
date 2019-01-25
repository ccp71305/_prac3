package com.inttra.mercury.rates.api.application;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.api.v1.RateBasis;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.Money;

import java.util.List;
import java.util.Optional;

@Singleton
public class OceanFreightEnricher {
    private static final String OCEAN_FREIGHT_CODE = "O.F.";
    private static final double OCEAN_FREIGHT_PERCENTAGE = 0.1;

    public void updatePerOceanFreightCharges(List<CanonicalCharge> charges) {
        Optional<CanonicalCharge> freightCharge = charges.stream()
                .filter(charge -> OCEAN_FREIGHT_CODE.equals(charge.getCode()))
                .findFirst();

        if (freightCharge.isPresent()) {
            Money cost = freightCharge.get().getCost();

            charges.stream()
                    .filter(charge -> RateBasis.PER_OCEAN_FREIGHT.name().equals(charge.getRateBasis()))
                    .forEach(charge -> charge.setCost(Money.builder()
                            .currency(cost.getCurrency())
                            .amount(cost.getAmount() * OCEAN_FREIGHT_PERCENTAGE)
                            .build())
                    );
        }
    }
}
