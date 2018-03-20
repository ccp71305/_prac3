package com.inttra.mercury.cam.forecast.validator;

import com.google.inject.Inject;
import com.inttra.mercury.cam.contract.model.Contract;

import java.time.Clock;
import java.time.LocalDate;

public class ContractValidator {
    private final Clock clock;

    @Inject
    public ContractValidator(Clock clock) {
        this.clock = clock;
    }

    public boolean isActive(Contract contract) {
        LocalDate now = getCurrentDate();
        return (contract.getEffectiveFrom() == null && contract.getEffectiveUntil() == null)
                || !(now.isBefore(contract.getEffectiveFrom()) || now.isAfter(contract.getEffectiveUntil()));
    }

    public boolean hasExpired(Contract contract) {
        LocalDate now = getCurrentDate();
        return contract.getEffectiveFrom() != null && contract.getEffectiveUntil() != null
                && now.isAfter(contract.getEffectiveUntil());
    }

    private LocalDate getCurrentDate() {
        return LocalDate.now(clock);
    }
}
