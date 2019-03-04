package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import com.inttra.mercury.rates.commons.domain.model.RateOwnerSpecific;

import java.util.Objects;
import java.util.function.Predicate;

public interface RateOwnerContext extends Predicate<RateOwnerSpecific> {

    int getGlobalRateOwnerId();

    int getUserId();

    default boolean test(RateOwnerSpecific rateOwnerSpecific) {
        RateOwner rateOwner = rateOwnerSpecific.getRateOwner();
        if (rateOwner != null) {
            return Objects.equals(getGlobalRateOwnerId(), rateOwner.getGlobalParentId());
        }
        return false;
    }
}
