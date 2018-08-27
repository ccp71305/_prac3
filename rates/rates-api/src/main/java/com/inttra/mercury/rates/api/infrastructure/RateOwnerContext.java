package com.inttra.mercury.rates.api.infrastructure;

import com.inttra.mercury.rates.api.domain.model.RateOwner;
import com.inttra.mercury.rates.api.domain.model.RateOwnerSpecific;

import java.util.Objects;
import java.util.function.Predicate;

public interface RateOwnerContext extends Predicate<RateOwnerSpecific> {

    int getGlobalRateOwnerId();

    default boolean test(RateOwnerSpecific rateOwnerSpecific) {
        RateOwner rateOwner = rateOwnerSpecific.getRateOwner();
        if (rateOwner != null) {
            return Objects.equals(getGlobalRateOwnerId(), rateOwner.getGlobalParentId());
        }
        return false;
    }
}
