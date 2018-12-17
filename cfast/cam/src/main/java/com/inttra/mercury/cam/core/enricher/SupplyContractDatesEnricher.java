package com.inttra.mercury.cam.core.enricher;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;

import java.time.LocalDate;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Singleton
public class SupplyContractDatesEnricher implements Enricher<Supply> {
    @Override
    public void enrich(Supply supply) {
        final SupplyDetails details = supply.getDetails();
        final String contractId = details.getContractId();
        if (isNotBlank(contractId)) {
            Optional<LocalDate> effectiveFrom = Contract.getEffectiveFrom(contractId);
            Optional<LocalDate> effectiveUntil = Contract.getEffectiveUntil(contractId);
            effectiveFrom.ifPresent(details::setContractFrom);
            effectiveUntil.ifPresent(details::setContractUntil);
        }
    }
}
