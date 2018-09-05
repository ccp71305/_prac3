package com.inttra.mercury.cfast.dashboards.carrier.predicate;

import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;

import java.util.function.Predicate;

public class CompleteSupplyPredicate implements Predicate<LightSupply> {
    @Override
    public boolean test(LightSupply supply) {
        return supply.getGlobalParticipantId() != 0
                && supply.getContractId() != null
                && supply.getTradeLane() != null
                && supply.getCarrierParticipantId() != 0;
    }
}
