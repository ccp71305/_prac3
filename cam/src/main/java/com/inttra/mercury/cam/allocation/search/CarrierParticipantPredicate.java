package com.inttra.mercury.cam.allocation.search;

import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.supply.model.Supply;

import java.util.function.Predicate;

public class CarrierParticipantPredicate implements Predicate<RichAllocation> {
    private final Integer carrierParticipantId;
    private final boolean matchIfNull;

    public CarrierParticipantPredicate(Integer carrierParticipantId, boolean matchIfNull) {
        this.carrierParticipantId = carrierParticipantId;
        this.matchIfNull = matchIfNull;
    }

    @Override
    public boolean test(RichAllocation richAllocation) {
        if (carrierParticipantId == null) {
            return matchIfNull;
        }
        final Supply supply = richAllocation.getSupply();
        return carrierParticipantId.equals(supply.getDetails().getCarrierParticipantId());
    }
}
