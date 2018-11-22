package com.inttra.mercury.cam.core.enricher;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;

import java.time.LocalDate;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Singleton
public class AllocationPreferenceContractDatesEnricher implements Enricher<AllocationPreference> {
    @Override
    public void enrich(AllocationPreference allocationPreference) {
        final String contractId = allocationPreference.getContractId();
        if (isNotBlank(contractId)) {
            Optional<LocalDate> effectiveFrom = Contract.getEffectiveFrom(contractId);
            Optional<LocalDate> effectiveUntil = Contract.getEffectiveUntil(contractId);
            effectiveFrom.ifPresent(allocationPreference::setContractFrom);
            effectiveUntil.ifPresent(allocationPreference::setContractUntil);
        }
    }
}
