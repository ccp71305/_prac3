package com.inttra.mercury.cfast.dashboards.carrier.predicate;

import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;

import java.util.function.Predicate;

public class ContractsWithDatesPredicate implements Predicate<LightContract> {

    @Override
    public boolean test(LightContract contract) {
        return contract.getEffectiveFrom() != null
                && contract.getEffectiveUntil() != null;
    }
}
